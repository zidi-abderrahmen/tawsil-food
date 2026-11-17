package com.ia.tawsilfood.ui.cart

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.ia.tawsilfood.auth.brandHeroBrush
import com.ia.tawsilfood.auth.brandHeroContentColor
import java.util.Locale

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
        CartHeader(
            itemCount = cart.itemCount,
            onBack = onBack,
        )

        if (cart.items.isEmpty()) {
            EmptyCart(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 16.dp,
                    bottom = 20.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                cart.items
                    .groupBy(CartItem::restaurantId)
                    .forEach { (restaurantId, restaurantItems) ->
                        item(key = "restaurant-$restaurantId") {
                            RestaurantCartGroup(
                                items = restaurantItems,
                                onUpdateQuantity = onUpdateQuantity,
                                onRemove = onRemove,
                            )
                        }
                    }
            }
        }

        CartFooter(
            cart = cart,
            onOrder = onOrder,
        )
    }
}

@Composable
private fun CartHeader(
    itemCount: Int,
    onBack: () -> Unit,
) {
    val heroContent = brandHeroContentColor()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(brandHeroBrush())
            .statusBarsPadding()
            .height(72.dp)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            onClick = onBack,
            shape = CircleShape,
            color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.18f),
            contentColor = heroContent,
            modifier = Modifier.size(44.dp),
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text("←", style = MaterialTheme.typography.titleLarge)
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                "Mon panier",
                style = MaterialTheme.typography.titleLarge,
                color = heroContent,
            )
            if (itemCount > 0) {
                Text(
                    if (itemCount == 1) "1 article" else "$itemCount articles",
                    style = MaterialTheme.typography.bodySmall,
                    color = heroContent.copy(alpha = 0.82f),
                )
            }
        }
        if (itemCount > 0) {
            Surface(
                shape = CircleShape,
                color = androidx.compose.ui.graphics.Color(0xFF2EB872),
                contentColor = androidx.compose.ui.graphics.Color.White,
                modifier = Modifier.size(38.dp),
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        if (itemCount > 99) "99+" else itemCount.toString(),
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
        }
    }
}

@Composable
private fun RestaurantCartGroup(
    items: List<CartItem>,
    onUpdateQuantity: (String, String, Int) -> Unit,
    onRemove: (String, String) -> Unit,
) {
    val firstItem = items.first()
    val subtotal = items.sumOf { it.unitPrice * it.quantity }
    val deliveryFee = firstItem.restaurantDeliveryFee ?: 0.0

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 2.dp,
        shadowElevation = 3.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(36.dp),
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            firstItem.restaurantName.trim().take(1).uppercase(),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    firstItem.restaurantName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(10.dp))

            items.forEachIndexed { index, item ->
                CartItemRow(
                    item = item,
                    onUpdateQuantity = onUpdateQuantity,
                    onRemove = onRemove,
                )
                if (index != items.lastIndex) {
                    Spacer(Modifier.height(10.dp))
                    androidx.compose.material3.HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                    Spacer(Modifier.height(10.dp))
                }
            }

            SummaryLine("Sous-total", subtotal)
            SummaryLine("Frais de livraison", deliveryFee)
            SummaryLine("Total", subtotal + deliveryFee, emphasize = true)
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
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier
                .size(58.dp)
                .clip(MaterialTheme.shapes.medium),
        ) {
            if (item.imageUrl.isNullOrBlank()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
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
            Spacer(Modifier.height(2.dp))
            Text(
                formatPrice(item.unitPrice * item.quantity),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        onUpdateQuantity(
                            item.restaurantId,
                            item.dishId,
                            item.quantity - 1,
                        )
                    },
                    enabled = item.quantity > 1,
                    modifier = Modifier.size(36.dp),
                ) {
                    Text("−", style = MaterialTheme.typography.titleMedium)
                }
                Text(
                    item.quantity.toString(),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.width(28.dp),
                    textAlign = TextAlign.Center,
                )
                IconButton(
                    onClick = {
                        onUpdateQuantity(
                            item.restaurantId,
                            item.dishId,
                            item.quantity + 1,
                        )
                    },
                    modifier = Modifier.size(36.dp),
                ) {
                    Text("+", style = MaterialTheme.typography.titleMedium)
                }
                TextButton(
                    onClick = { onRemove(item.restaurantId, item.dishId) },
                ) {
                    Text("Supprimer")
                }
            }
        }
    }
}

@Composable
private fun SummaryLine(
    label: String,
    amount: Double,
    emphasize: Boolean = false,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
    ) {
        Text(
            label,
            style = if (emphasize) {
                MaterialTheme.typography.titleSmall
            } else {
                MaterialTheme.typography.bodySmall
            },
            color = if (emphasize) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.weight(1f),
        )
        Text(
            formatPrice(amount),
            style = if (emphasize) {
                MaterialTheme.typography.titleSmall
            } else {
                MaterialTheme.typography.bodySmall
            },
            color = if (emphasize) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurface
            },
        )
    }
}

@Composable
private fun CartFooter(
    cart: ClientCart,
    onOrder: () -> Unit,
) {
    Surface(
        tonalElevation = 3.dp,
        shadowElevation = 12.dp,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            SummaryLine("Total", cart.grandTotal, emphasize = true)
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = onOrder,
                enabled = cart.items.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                Text("Commander")
            }
        }
    }
}

@Composable
private fun EmptyCart(modifier: Modifier) {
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
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "🛒",
                    style = MaterialTheme.typography.headlineMedium,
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
            "Ajoutez des plats depuis les restaurants.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

private fun formatPrice(value: Double): String =
    String.format(Locale.FRANCE, "%.3f DT", value)
