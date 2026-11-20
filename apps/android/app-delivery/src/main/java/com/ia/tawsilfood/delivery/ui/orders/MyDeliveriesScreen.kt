package com.ia.tawsilfood.delivery.ui.orders

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ia.tawsilfood.auth.AssignedOrder
import java.time.Duration
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.absoluteValue

private val orderDateFormatter =
    DateTimeFormatter.ofPattern("dd MMM yyyy 'à' HH:mm", Locale.FRENCH)

private fun formatOrderDate(createdAt: String): String = try {
    OffsetDateTime.parse(createdAt)
        .atZoneSameInstant(ZoneId.systemDefault())
        .format(orderDateFormatter)
} catch (_: Exception) {
    createdAt
}

private fun formatRelativeTime(createdAt: String): String? = try {
    val minutes = Duration.between(
        OffsetDateTime.parse(createdAt),
        OffsetDateTime.now(),
    ).toMinutes().coerceAtLeast(0)
    when {
        minutes < 1 -> "À l'instant"
        minutes < 60 -> "Il y a $minutes min"
        minutes < 60 * 24 -> "Il y a ${minutes / 60} h"
        else -> null
    }
} catch (_: Exception) {
    null
}

private fun formatOrderTotal(value: Double): String =
    String.format(Locale.FRANCE, "%.3f DT", value)

private fun orderStatusLabel(status: String): String = when (status) {
    "CREATED" -> "En attente"
    "ACCEPTED" -> "Acceptée"
    "AVAILABLE_FOR_DELIVERY" -> "Prête"
    "ASSIGNED" -> "Assignée"          // was "Livreur assigné"
    "PICKED_UP" -> "En livraison"
    "DELIVERED" -> "Livrée"
    "REJECTED" -> "Refusée"
    "CANCELLED" -> "Annulée"
    else -> status
}

private data class StatusVisual(val color: Color, val icon: ImageVector)

@Composable
private fun statusVisual(status: String): StatusVisual = when (status) {
    "PICKED_UP" -> StatusVisual(Color(0xFF1E88E5), Icons.Default.LocalShipping)
    "DELIVERED" -> StatusVisual(Color(0xFF2E7D32), Icons.Default.CheckCircle)
    "ASSIGNED", "AVAILABLE_FOR_DELIVERY" ->
        StatusVisual(MaterialTheme.colorScheme.primary, Icons.Default.LocalShipping)
    "CANCELLED", "REJECTED" ->
        StatusVisual(MaterialTheme.colorScheme.error, Icons.Default.Warning)
    else -> StatusVisual(Color(0xFFF57C00), Icons.Default.HourglassEmpty)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyDeliveriesScreen(
    onBack: () -> Unit,
    onOrderClick: (AssignedOrder) -> Unit = {},
    viewModel: MyDeliveriesViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Mes livraisons",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "Historique & en cours",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Retour",
                        )
                    }
                },
                actions = {
                    IconButton(onClick = viewModel::refresh) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Actualiser",
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = viewModel::refresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            AnimatedContent(
                targetState = state,
                contentKey = { it::class },
                label = "my-deliveries-state",
            ) { current ->
                when (current) {
                    MyDeliveriesUiState.Loading -> LoadingSkeleton()

                    is MyDeliveriesUiState.Content ->
                        if (current.orders.isEmpty()) {
                            CenteredState(
                                icon = Icons.Default.ShoppingCart,
                                title = "Aucune livraison assignée",
                                description = "Vos livraisons apparaîtront ici dès " +
                                        "qu'une commande vous est assignée.",
                                actionLabel = "Actualiser",
                                onAction = viewModel::load,
                                isError = false,
                            )
                        } else {
                            DeliveryList(
                                orders = current.orders,
                                onOrderClick = onOrderClick,
                            )
                        }

                    is MyDeliveriesUiState.Error -> CenteredState(
                        icon = Icons.Default.Warning,
                        title = "Erreur de chargement",
                        description = current.message,
                        actionLabel = "Réessayer",
                        onAction = viewModel::load,
                        isError = true,
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Content
// ---------------------------------------------------------------------------

@Composable
private fun DeliveryList(
    orders: List<AssignedOrder>,
    onOrderClick: (AssignedOrder) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = "${orders.size} livraison${if (orders.size > 1) "s" else ""}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 4.dp),
            )
        }
        items(orders, key = { it.id }) { order ->
            AssignedOrderCard(order = order, onClick = { onOrderClick(order) })
        }
    }
}

@Composable
private fun AssignedOrderCard(order: AssignedOrder, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top,
        ) {
            RestaurantAvatar(name = order.restaurantName)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = order.restaurantName ?: "Restaurant indisponible",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = formatOrderDate(order.createdAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                formatRelativeTime(order.createdAt)?.let { relative ->
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = relative,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatusChip(status = order.status)
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = formatOrderTotal(order.totalPrice),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun RestaurantAvatar(name: String?) {
    val displayName = name?.trim().orEmpty()
    val initial = displayName.firstOrNull()?.uppercase() ?: "?"
    val palette = listOf(
        Color(0xFFE57373), Color(0xFF64B5F6), Color(0xFF81C784),
        Color(0xFFFFB74D), Color(0xFFBA68C8), Color(0xFF4DB6AC),
    )
    val color = palette[displayName.hashCode().absoluteValue % palette.size]
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(color.copy(alpha = 0.18f)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initial,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = color,
        )
    }
}

@Composable
private fun StatusChip(status: String) {
    val visual = statusVisual(status)
    Surface(
        shape = RoundedCornerShape(50),
        color = visual.color.copy(alpha = 0.14f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = visual.icon,
                contentDescription = null,
                modifier = Modifier.size(12.dp),
                tint = visual.color,
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = orderStatusLabel(status),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = visual.color,
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Feedback states
// ---------------------------------------------------------------------------

@Composable
private fun LoadingSkeleton() {
    val transition = rememberInfiniteTransition(label = "my-deliveries-skeleton")
    val alpha by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "my-deliveries-skeleton-alpha",
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        repeat(5) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            ) {
                Row(modifier = Modifier.padding(16.dp)) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                MaterialTheme.colorScheme.onSurfaceVariant
                                    .copy(alpha = alpha),
                            ),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        SkeletonBar(widthFraction = 0.55f, height = 16, alpha = alpha)
                        Spacer(Modifier.height(8.dp))
                        SkeletonBar(widthFraction = 0.4f, height = 12, alpha = alpha)
                        Spacer(Modifier.height(16.dp))
                        SkeletonBar(widthFraction = 0.85f, height = 14, alpha = alpha)
                    }
                }
            }
        }
    }
}

@Composable
private fun SkeletonBar(widthFraction: Float, height: Int, alpha: Float) {
    Box(
        modifier = Modifier
            .fillMaxWidth(widthFraction)
            .height(height.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha)),
    )
}

/**
 * Centered feedback state. Wrapped in a LazyColumn so the pull-to-refresh
 * gesture still works even when there is no list content to scroll.
 */
@Composable
private fun CenteredState(
    icon: ImageVector,
    title: String,
    description: String,
    actionLabel: String,
    onAction: () -> Unit,
    isError: Boolean,
) {
    val accent = if (isError) MaterialTheme.colorScheme.error
    else MaterialTheme.colorScheme.primary
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            Box(
                modifier = Modifier
                    .fillParentMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            modifier = Modifier.size(36.dp),
                            tint = accent,
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(20.dp))
                    Button(onClick = onAction) {
                        if (isError) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(actionLabel)
                    }
                }
            }
        }
    }
}