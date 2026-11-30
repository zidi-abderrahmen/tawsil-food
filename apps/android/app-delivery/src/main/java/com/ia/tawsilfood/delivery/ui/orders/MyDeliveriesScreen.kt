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
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.ia.tawsilfood.auth.AssignedOrder
import java.time.Duration
import java.time.OffsetDateTime
import java.util.Locale
import kotlin.math.absoluteValue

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
    "ASSIGNED" -> "Assignée"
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

// ---------------------------------------------------------------------------
// Classification (pure, derived from the real status field)
// ---------------------------------------------------------------------------

private enum class DeliveryFilter(val label: String) {
    All("Toutes"),
    Active("Actives"),
    Completed("Terminées"),
    Cancelled("Annulées"),
}

private fun isActiveStatus(status: String): Boolean = status in setOf(
    "CREATED", "ACCEPTED", "AVAILABLE_FOR_DELIVERY", "ASSIGNED", "PICKED_UP",
)

private fun isCompletedStatus(status: String): Boolean = status == "DELIVERED"

private fun isCancelledStatus(status: String): Boolean =
    status == "CANCELLED" || status == "REJECTED"

private data class DeliverySection(val title: String?, val orders: List<AssignedOrder>)

private fun buildSections(orders: List<AssignedOrder>, filter: DeliveryFilter): List<DeliverySection> {
    val active = orders.filter { isActiveStatus(it.status) }
    val completed = orders.filter { isCompletedStatus(it.status) }
    val cancelled = orders.filter { isCancelledStatus(it.status) }
    val others = orders.filter {
        !isActiveStatus(it.status) && !isCompletedStatus(it.status) && !isCancelledStatus(it.status)
    }
    return when (filter) {
        DeliveryFilter.All -> listOf(
            DeliverySection("En cours", active),
            DeliverySection("Terminées", completed),
            DeliverySection("Annulées", cancelled),
            DeliverySection("Autres", others),
        ).filter { it.orders.isNotEmpty() }

        DeliveryFilter.Active -> listOf(DeliverySection(null, active))
        DeliveryFilter.Completed -> listOf(DeliverySection(null, completed))
        DeliveryFilter.Cancelled -> listOf(DeliverySection(null, cancelled))
    }
}

// ---------------------------------------------------------------------------
// Screen
// ---------------------------------------------------------------------------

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
                            text = "Tableau de bord",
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
                            ShiftBoard(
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
// Shift board
// ---------------------------------------------------------------------------

@Composable
private fun ShiftBoard(
    orders: List<AssignedOrder>,
    onOrderClick: (AssignedOrder) -> Unit,
) {
    var filter by rememberSaveable { mutableStateOf(DeliveryFilter.All) }

    val activeCount = remember(orders) { orders.count { isActiveStatus(it.status) } }
    val completedCount = remember(orders) { orders.count { isCompletedStatus(it.status) } }
    val volume = remember(orders) { orders.sumOf { it.totalPrice } }
    val sections = remember(orders, filter) { buildSections(orders, filter) }
    val visibleCount = remember(sections) { sections.sumOf { it.orders.size } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            ShiftSummary(
                activeCount = activeCount,
                completedCount = completedCount,
                volume = volume,
            )
        }
        item {
            FilterRow(selected = filter, onSelect = { filter = it })
        }
        if (visibleCount == 0) {
            item {
                NoMatchState(filter = filter)
            }
        } else {
            sections.forEach { section ->
                if (section.title != null) {
                    item(key = "header-${section.title}") {
                        SectionHeader(title = section.title, count = section.orders.size)
                    }
                }
                items(section.orders, key = { it.id }) { order ->
                    MissionRow(order = order, onClick = { onOrderClick(order) })
                }
            }
        }
    }
}

@Composable
private fun ShiftSummary(activeCount: Int, completedCount: Int, volume: Double) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp, horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SummaryStat(
                modifier = Modifier.weight(1f),
                value = activeCount.toString(),
                label = "En cours",
                color = MaterialTheme.colorScheme.primary,
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(32.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant),
            )
            SummaryStat(
                modifier = Modifier.weight(1f),
                value = completedCount.toString(),
                label = "Terminées",
                color = Color(0xFF2E7D32),
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(32.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant),
            )
            SummaryStat(
                modifier = Modifier.weight(1f),
                value = formatOrderTotal(volume),
                label = "Volume",
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun SummaryStat(
    modifier: Modifier,
    value: String,
    label: String,
    color: Color,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = color,
            maxLines = 1,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun FilterRow(selected: DeliveryFilter, onSelect: (DeliveryFilter) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        DeliveryFilter.entries.forEach { option ->
            FilterChip(
                selected = selected == option,
                onClick = { onSelect(option) },
                label = { Text(option.label) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun SectionHeader(title: String, count: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.width(8.dp))
        Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.surfaceVariant,
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            )
        }
    }
}

@Composable
private fun MissionRow(order: AssignedOrder, onClick: () -> Unit) {
    val visual = statusVisual(order.status)
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Status rail
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(46.dp)
                    .clip(RoundedCornerShape(50))
                    .background(visual.color),
            )
            Spacer(Modifier.width(12.dp))
            RestaurantAvatar(name = order.restaurantName)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = order.restaurantName ?: "Restaurant indisponible",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = visual.icon,
                        contentDescription = null,
                        modifier = Modifier.size(13.dp),
                        tint = visual.color,
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = orderStatusLabel(order.status),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = visual.color,
                    )
                    formatRelativeTime(order.createdAt)?.let { relative ->
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "· $relative",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatOrderTotal(order.totalPrice),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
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

@Composable
private fun NoMatchState(filter: DeliveryFilter) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(40.dp),
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Aucune livraison ${filter.label.lowercase()}",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Changez de filtre pour voir vos autres livraisons.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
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
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Row(modifier = Modifier.padding(16.dp)) {
                repeat(3) {
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        SkeletonBar(widthFraction = 0.4f, height = 18, alpha = alpha)
                        Spacer(Modifier.height(6.dp))
                        SkeletonBar(widthFraction = 0.6f, height = 10, alpha = alpha)
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(4) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(32.dp)
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha)),
                )
            }
        }
        repeat(5) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Row(modifier = Modifier.padding(14.dp)) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(46.dp)
                            .clip(RoundedCornerShape(50))
                            .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha)),
                    )
                    Spacer(Modifier.width(12.dp))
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