package com.ia.tawsilfood.ui.cart

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.ia.tawsilfood.auth.brandHeroBrush
import com.ia.tawsilfood.auth.brandHeroContentColor
import java.util.Locale

/**
 * Cart — "Review & Go".
 *
 * A conversion-focused redesign built around three ideas instead of a flat
 * item list + summary + button:
 *
 *  1. A persistent checkout dock (total + "Commander") that never scrolls away.
 *  2. An expandable order overview that keeps the price breakdown on demand
 *     ("Détail du prix") rather than repeating a total under every restaurant.
 *  3. Collapsible per-restaurant review: each restaurant is an accordion that
 *     shows its item count and subtotal when collapsed, so a multi-restaurant
 *     cart stays scannable and the shopper edits one restaurant at a time.
 *
 * Only real data is shown (items, quantities, per-restaurant delivery fee,
 * subtotal, total). No coupons, taxes, discounts, ETA or recommendations are
 * invented because the platform does not model them.
 */
@Composable
fun CartScreen(
    cart: ClientCart,
    onBack: () -> Unit,
    onUpdateQuantity: (String, String, Int) -> Unit,
    onRemove: (String, String) -> Unit,
    onOrder: () -> Unit,
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        CartTopBar(itemCount = cart.itemCount, onBack = onBack)

        if (cart.items.isEmpty()) {
            EmptyCart(modifier = Modifier.weight(1f), onBrowse = onBack)
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 12.dp,
                    bottom = 24.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "overview") {
                    OrderOverview(cart = cart)
                }

                cart.restaurants.forEachIndexed { index, group ->
                    item(key = "restaurant-${group.restaurantId}") {
                        RestaurantAccordion(
                            group = group,
                            defaultExpanded = index == 0,
                            onUpdateQuantity = onUpdateQuantity,
                            onRemove = onRemove,
                        )
                    }
                }
            }

            CheckoutDock(cart = cart, onOrder = onOrder)
        }
    }
}

// ============================================================================
// TOP BAR
// ============================================================================
@Composable
private fun CartTopBar(itemCount: Int, onBack: () -> Unit) {
    val heroContent = brandHeroContentColor()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(brandHeroBrush())
            .statusBarsPadding()
            .height(64.dp)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            onClick = onBack,
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.18f),
            contentColor = heroContent,
            modifier = Modifier.size(44.dp),
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                "Mon panier",
                style = MaterialTheme.typography.titleLarge,
                color = heroContent,
                fontWeight = FontWeight.Bold,
            )
            if (itemCount > 0) {
                Text(
                    if (itemCount == 1) "1 article" else "$itemCount articles",
                    style = MaterialTheme.typography.bodySmall,
                    color = heroContent.copy(alpha = 0.82f),
                )
            }
        }
    }
}

// ============================================================================
// ORDER OVERVIEW (expandable price details)
// ============================================================================
@Composable
private fun OrderOverview(cart: ClientCart) {
    var detailsExpanded by rememberSaveable { mutableStateOf(false) }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            Surface(
                onClick = { detailsExpanded = !detailsExpanded },
                color = Color.Transparent,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OverviewStat(
                        icon = Icons.Outlined.ShoppingBag,
                        value = cart.itemCount.toString(),
                        label = if (cart.itemCount == 1) "article" else "articles",
                        modifier = Modifier.weight(1f),
                    )
                    OverviewStat(
                        icon = Icons.Outlined.Restaurant,
                        value = cart.restaurantCount.toString(),
                        label = if (cart.restaurantCount == 1) "restaurant" else "restaurants",
                        modifier = Modifier.weight(1f),
                    )
                    OverviewStat(
                        icon = Icons.Outlined.LocalFireDepartment,
                        value = formatPrice(cart.grandTotal),
                        label = "total",
                        modifier = Modifier.weight(1.4f),
                    )
                    Icon(
                        imageVector = if (detailsExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        contentDescription = if (detailsExpanded) "Masquer le détail" else "Afficher le détail",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            AnimatedVisibility(
                visible = detailsExpanded,
                enter = expandVertically(animationSpec = tween(240)) + fadeIn(),
                exit = shrinkVertically(animationSpec = tween(180)) + fadeOut(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(Modifier.height(4.dp))
                    cart.restaurants.forEach { group ->
                        PriceLine(
                            label = group.restaurantName,
                            amount = group.subtotal,
                        )
                        if (group.deliveryFee > 0.0) {
                            PriceLine(
                                label = "  Livraison",
                                amount = group.deliveryFee,
                                subtle = true,
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(Modifier.height(4.dp))
                    PriceLine(
                        label = "Total",
                        amount = cart.grandTotal,
                        emphasize = true,
                    )
                }
            }
        }
    }
}

@Composable
private fun OverviewStat(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
        )
        Text(
            value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun PriceLine(
    label: String,
    amount: Double,
    emphasize: Boolean = false,
    subtle: Boolean = false,
) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Text(
            label,
            style = if (emphasize) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodySmall,
            color = when {
                emphasize -> MaterialTheme.colorScheme.onSurface
                subtle -> MaterialTheme.colorScheme.onSurfaceVariant
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            },
            fontWeight = if (emphasize) FontWeight.Bold else null,
            modifier = Modifier.weight(1f),
        )
        Text(
            formatPrice(amount),
            style = if (emphasize) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodySmall,
            color = if (emphasize) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            fontWeight = if (emphasize) FontWeight.Bold else null,
        )
    }
}

// ============================================================================
// RESTAURANT ACCORDION
// ============================================================================
@Composable
private fun RestaurantAccordion(
    group: CartRestaurantGroup,
    defaultExpanded: Boolean,
    onUpdateQuantity: (String, String, Int) -> Unit,
    onRemove: (String, String) -> Unit,
) {
    var expanded by remember(group.restaurantId) { mutableStateOf(defaultExpanded) }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            Surface(
                onClick = { expanded = !expanded },
                color = Color.Transparent,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                group.restaurantName.trim().take(1).uppercase(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            group.restaurantName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            "${group.itemCount} article(s) • ${formatPrice(group.subtotal)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Icon(
                        imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        contentDescription = if (expanded) "Réduire" else "Développer",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(animationSpec = tween(240)) + fadeIn(),
                exit = shrinkVertically(animationSpec = tween(180)) + fadeOut(),
            ) {
                Column(modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 8.dp)) {
                    group.items.forEachIndexed { index, item ->
                        CartItemRow(
                            item = item,
                            onUpdateQuantity = onUpdateQuantity,
                            onRemove = onRemove,
                        )
                        if (index != group.items.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                    if (group.deliveryFee > 0.0) {
                        Spacer(Modifier.height(6.dp))
                        PriceLine(
                            label = "Frais de livraison",
                            amount = group.deliveryFee,
                            subtle = true,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CartItemRow(
    item: CartItem,
    onUpdateQuantity: (String, String, Int) -> Unit,
    onRemove: (String, String) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier
                .size(56.dp)
                .clip(MaterialTheme.shapes.medium),
        ) {
            if (item.imageUrl.isNullOrBlank()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        item.dishName.trim().take(1).uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            } else {
                AsyncImage(
                    model = item.imageUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                item.dishName,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                formatPrice(item.unitPrice * item.quantity),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
            )
        }

        QuantityStepper(
            quantity = item.quantity,
            onDecrease = { onUpdateQuantity(item.restaurantId, item.dishId, item.quantity - 1) },
            onIncrease = { onUpdateQuantity(item.restaurantId, item.dishId, item.quantity + 1) },
        )

        IconButton(
            onClick = { onRemove(item.restaurantId, item.dishId) },
            modifier = Modifier.size(40.dp),
        ) {
            Icon(
                Icons.Outlined.DeleteOutline,
                contentDescription = "Supprimer ${item.dishName}",
                tint = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun QuantityStepper(
    quantity: Int,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onDecrease,
                enabled = quantity > 1,
                modifier = Modifier.size(32.dp),
            ) {
                Icon(
                    Icons.Outlined.Remove,
                    contentDescription = "Diminuer",
                    modifier = Modifier.size(16.dp),
                )
            }
            Text(
                quantity.toString(),
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(24.dp),
            )
            IconButton(
                onClick = onIncrease,
                modifier = Modifier.size(32.dp),
            ) {
                Icon(
                    Icons.Outlined.Add,
                    contentDescription = "Augmenter",
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

// ============================================================================
// PERSISTENT CHECKOUT DOCK
// ============================================================================
@Composable
private fun CheckoutDock(cart: ClientCart, onOrder: () -> Unit) {
    Surface(
        tonalElevation = 3.dp,
        shadowElevation = 12.dp,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        "Total à payer",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        formatPrice(cart.grandTotal),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Text(
                    if (cart.itemCount == 1) "1 article" else "${cart.itemCount} articles",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = onOrder,
                enabled = cart.items.isNotEmpty(),
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            ) {
                Text("Commander", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

// ============================================================================
// EMPTY STATE
// ============================================================================
@Composable
private fun EmptyCart(modifier: Modifier, onBrowse: () -> Unit) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(88.dp),
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Outlined.ShoppingBag,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(40.dp),
                )
            }
        }
        Spacer(Modifier.height(18.dp))
        Text(
            "Votre panier est vide",
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Ajoutez des plats depuis les restaurants pour commencer.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onBrowse,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.height(50.dp),
        ) {
            Text("Parcourir les restaurants")
        }
    }
}

private fun formatPrice(value: Double): String =
    String.format(Locale.FRANCE, "%.3f DT", value)