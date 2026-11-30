package com.ia.tawsilfood.delivery.ui.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.ia.tawsilfood.auth.AvailableOrder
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

private fun formatUpdatedAgo(lastUpdatedAt: Long?): String? {
    if (lastUpdatedAt == null) return null
    val minutes = Duration.ofMillis(System.currentTimeMillis() - lastUpdatedAt).toMinutes()
    return when {
        minutes < 1 -> "Actualisé à l'instant"
        minutes < 60 -> "Actualisé il y a $minutes min"
        minutes < 60 * 24 -> "Actualisé il y a ${minutes / 60} h"
        else -> "Actualisé"
    }
}

private fun formatOrderTotal(value: Double): String =
    String.format(Locale.FRANCE, "%.3f DT", value)

private fun isRecent(createdAt: String): Boolean = try {
    val minutes = Duration.between(
        OffsetDateTime.parse(createdAt),
        OffsetDateTime.now(),
    ).toMinutes()
    minutes in 0L..30L
} catch (_: Exception) {
    false
}

@Composable
fun DeliveryHomeScreen(
    onOrderClick: (AvailableOrder) -> Unit = {},
    viewModel: DeliveryHomeViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()

    Box(
        modifier = Modifier.fillMaxSize(),
    ) {
        AnimatedContent(
            targetState = state,
            contentKey = { it::class },
            label = "delivery-home-state",
        ) { current ->
            when (current) {
                DeliveryHomeUiState.Loading -> DispatchSkeleton()

                is DeliveryHomeUiState.Content ->
                    if (current.orders.isEmpty()) {
                        EmptyRadar(
                            lastUpdated = current.lastUpdatedAt,
                            onRefresh = viewModel::load,
                        )
                    } else {
                        PullToRefreshBox(
                            isRefreshing = isRefreshing,
                            onRefresh = viewModel::load,
                        ) {
                            DispatchBoard(
                                orders = current.orders,
                                newOrderIds = current.newOrderIds,
                                lastUpdatedAt = current.lastUpdatedAt,
                                isRefreshing = isRefreshing,
                                onOrderClick = onOrderClick,
                            )
                        }
                    }

                is DeliveryHomeUiState.Error ->
                    CenteredState(
                        icon = Icons.Default.Warning,
                        description = current.message,
                        onAction = viewModel::load
                    )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Dispatch board
// ---------------------------------------------------------------------------

@Composable
private fun DispatchBoard(
    orders: List<AvailableOrder>,
    newOrderIds: Set<String>,
    lastUpdatedAt: Long?,
    isRefreshing: Boolean,
    onOrderClick: (AvailableOrder) -> Unit,
) {
    var sortByValue by remember { mutableStateOf(false) }

    val spotlight = remember(orders) {
        orders.maxWithOrNull(compareBy({ it.totalPrice }, { it.createdAt }))
    }
    val ranked = remember(orders, sortByValue) {
        if (sortByValue) orders.sortedByDescending { it.totalPrice }
        else orders.sortedByDescending { it.createdAt }
    }
    val recentCount = remember(orders) { orders.count { isRecent(it.createdAt) } }
    val newCount = remember(newOrderIds) { newOrderIds.size }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            CommandHeader(
                orderCount = orders.size,
                recentCount = recentCount,
                newCount = newCount,
                lastUpdatedAt = lastUpdatedAt,
                isRefreshing = isRefreshing,
            )
        }

        if (spotlight != null) {
            item {
                SpotlightCard(
                    order = spotlight,
                    isNew = spotlight.id in newOrderIds,
                    onClick = { onOrderClick(spotlight) },
                )
            }
        }

        item {
            FeedHeader(
                sortByValue = sortByValue,
                onToggleSort = { sortByValue = !sortByValue },
            )
        }

        items(ranked, key = { it.id }) { order ->
            OpportunityRow(
                order = order,
                isNew = order.id in newOrderIds,
                onClick = { onOrderClick(order) },
            )
        }
    }
}

@Composable
private fun CommandHeader(
    orderCount: Int,
    recentCount: Int,
    newCount: Int,
    lastUpdatedAt: Long?,
    isRefreshing: Boolean,
) {
    val transition = rememberInfiniteTransition(label = "live-dot")
    val dotAlpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "live-dot-alpha",
    )
    val activityLabel = when {
        recentCount >= 5 -> "Forte activité"
        recentCount >= 2 -> "Activité modérée"
        else -> "Activité calme"
    }
    val activityColor = when {
        recentCount >= 5 -> Color(0xFFE53935)
        recentCount >= 2 -> Color(0xFFF57C00)
        else -> MaterialTheme.colorScheme.primary
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = dotAlpha)),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Connecté",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.weight(1f))
                if (isRefreshing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                    )
                } else {
                    formatUpdatedAgo(lastUpdatedAt)?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Surface(
                shape = RoundedCornerShape(50),
                color = activityColor.copy(alpha = 0.14f),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalShipping,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = activityColor,
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "$activityLabel · $orderCount commande${if (orderCount > 1) "s" else ""}" +
                            if (newCount > 0) " · $newCount nouvelle${if (newCount > 1) "s" else ""}" else "",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = activityColor,
                    )
                }
            }
        }
    }
}

@Composable
private fun SpotlightCard(
    order: AvailableOrder,
    isNew: Boolean,
    onClick: () -> Unit,
) {
    val relative = formatRelativeTime(order.createdAt)
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.12f),
                ) {
                    Text(
                        text = "Meilleure opportunité",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                if (isNew) {
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    ) {
                        Text(
                            text = "Nouveau",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                RestaurantAvatar(name = order.restaurantName)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = order.restaurantName ?: "Restaurant indisponible",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (relative != null) {
                        Text(
                            text = relative,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                        )
                    }
                }
                Text(
                    text = formatOrderTotal(order.totalPrice),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }

            Spacer(Modifier.height(14.dp))

            Button(
                onClick = onClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                Text("Voir la commande", fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun FeedHeader(
    sortByValue: Boolean,
    onToggleSort: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Toutes les opportunités",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f),
        )
        Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.surfaceVariant,
        ) {
            Row(
                modifier = Modifier.padding(2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SortPill(
                    label = "Récents",
                    selected = !sortByValue,
                    onClick = { if (sortByValue) onToggleSort() },
                )
                SortPill(
                    label = "Montant",
                    selected = sortByValue,
                    onClick = { if (!sortByValue) onToggleSort() },
                )
            }
        }
    }
}

@Composable
private fun SortPill(label: String, selected: Boolean, onClick: () -> Unit) {
    val bg = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
    val fg = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
    Surface(
        shape = RoundedCornerShape(50),
        color = bg,
        modifier = Modifier.clickable(onClick = onClick),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = fg,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun OpportunityRow(
    order: AvailableOrder,
    isNew: Boolean,
    onClick: () -> Unit,
) {
    val relative = formatRelativeTime(order.createdAt)
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RestaurantAvatar(name = order.restaurantName)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = order.restaurantName ?: "Restaurant indisponible",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (isNew) {
                        Spacer(Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primary,
                        ) {
                            Text(
                                text = "Nouveau",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = null,
                        modifier = Modifier.size(13.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = relative ?: formatOrderDate(order.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatOrderTotal(order.totalPrice),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Avatar
// ---------------------------------------------------------------------------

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
            .size(44.dp)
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

// ---------------------------------------------------------------------------
// Feedback states
// ---------------------------------------------------------------------------

@Composable
private fun DispatchSkeleton() {
    val transition = rememberInfiniteTransition(label = "dispatch-skeleton")
    val alpha by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "dispatch-skeleton-alpha",
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                SkeletonBar(widthFraction = 0.4f, height = 14, alpha = alpha)
                Spacer(Modifier.height(12.dp))
                SkeletonBar(widthFraction = 0.7f, height = 12, alpha = alpha)
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                SkeletonBar(widthFraction = 0.5f, height = 16, alpha = alpha)
                Spacer(Modifier.height(16.dp))
                SkeletonBar(widthFraction = 0.9f, height = 40, alpha = alpha)
            }
        }
        repeat(4) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Row(modifier = Modifier.padding(14.dp)) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha)),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        SkeletonBar(widthFraction = 0.55f, height = 14, alpha = alpha)
                        Spacer(Modifier.height(8.dp))
                        SkeletonBar(widthFraction = 0.35f, height = 12, alpha = alpha)
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyRadar(
    lastUpdated: Long?,
    onRefresh: () -> Unit,
) {
    val transition = rememberInfiniteTransition(label = "empty-radar")
    val pulse by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "empty-radar-pulse",
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(160.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.06f * pulse)),
            )
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f * pulse)),
            )
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.ShoppingCart,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp),
                )
            }
        }
        Spacer(Modifier.height(24.dp))
        Text(
            text = "En attente d’opportunités",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Aucune commande disponible pour le moment. " +
                "Restez connecté, de nouvelles opportunités apparaîtront ici.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        formatUpdatedAgo(lastUpdated)?.let {
            Spacer(Modifier.height(8.dp))
            Text(
                text = it,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(20.dp))
        Button(onClick = onRefresh) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text("Actualiser")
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

@Composable
private fun CenteredState(
    icon: ImageVector,
    description: String,
    onAction: () -> Unit,
) {
    val iconColor = MaterialTheme.colorScheme.error
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(iconColor.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(36.dp),
                tint = iconColor,
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Hors service",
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
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text("Réessayer")
        }
    }
}