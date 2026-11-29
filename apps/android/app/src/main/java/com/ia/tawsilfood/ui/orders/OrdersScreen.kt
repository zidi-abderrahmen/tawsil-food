package com.ia.tawsilfood.ui.orders

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ia.tawsilfood.auth.OrderSummary
import com.ia.tawsilfood.auth.brandHeroBrush
import com.ia.tawsilfood.auth.brandHeroContentColor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val LIVE_REFRESH_MS = 15_000L
private const val LIVE_CLOCK_MS = 30_000L

// ─────────────────────────────────────────────────────────────────────────────
// Entry point
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Orders hub.
 *
 * Active orders are pinned in a live zone at the top, reorder shortcuts and
 * insights follow, and finished orders live in a searchable, filterable archive
 * grouped by month. Opening an order goes to the C-11 tracking screen.
 *
 * @param onReorder optional. When provided, reorder shortcuts ("Commander à
 * nouveau", "Recommander") are shown; the caller decides how to fill the cart.
 */
@Composable
fun OrdersScreen(
    onBack: () -> Unit,
    onOrderClick: (String) -> Unit,
    onReorder: ((OrderSummary) -> Unit)? = null,
    viewModel: OrdersViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current

    // Reload on resume so an order created after checkout appears on return.
    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) {
                viewModel.loadOrders()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // While something is in progress, keep the live zone fresh (only while visible).
    val hasActive = (state as? OrdersUiState.Content)?.overview?.active?.isNotEmpty() == true
    LaunchedEffect(lifecycleOwner, hasActive) {
        if (hasActive) {
            lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                while (true) {
                    delay(LIVE_REFRESH_MS)
                    viewModel.loadOrders()
                }
            }
        }
    }

    BackHandler(onBack = onBack)

    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxSize(),
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            OrdersTopBar(onBack = onBack)
            Box(modifier = Modifier.weight(1f)) {
                when (val current = state) {
                    OrdersUiState.Loading -> OrdersSkeleton()

                    is OrdersUiState.Failure -> OrdersError(
                        message = current.message,
                        onRetry = viewModel::loadOrders,
                    )

                    is OrdersUiState.Content ->
                        if (current.orders.isEmpty()) {
                            EmptyOrders(onBrowseRestaurants = onBack)
                        } else {
                            OrdersDashboard(
                                state = current,
                                onFilterChange = viewModel::onFilterChange,
                                onQueryChange = viewModel::onQueryChange,
                                onResetHistory = viewModel::onClearHistoryFilters,
                                onOrderClick = onOrderClick,
                                onReorder = onReorder,
                                onBrowseRestaurants = onBack,
                            )
                        }
                }
            }
        }
    }
}

@Composable
private fun OrdersTopBar(onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Retour",
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Dashboard
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun OrdersDashboard(
    state: OrdersUiState.Content,
    onFilterChange: (HistoryFilter) -> Unit,
    onQueryChange: (String) -> Unit,
    onResetHistory: () -> Unit,
    onOrderClick: (String) -> Unit,
    onReorder: ((OrderSummary) -> Unit)?,
    onBrowseRestaurants: () -> Unit,
) {
    val overview = state.overview
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var searchOpen by rememberSaveable { mutableStateOf(false) }

    // Items 0 (title) and 1 (live zone) are always present, so once the first
    // visible item is past index 1 the live zone is off screen.
    val liveOffscreen by remember { derivedStateOf { listState.firstVisibleItemIndex > 1 } }
    val hasActive = overview.active.isNotEmpty()
    val sections = state.historySections

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(bottom = if (hasActive) 96.dp else 24.dp),
        ) {
            item(key = "title", contentType = "title") {
                OrdersTitle(overview)
            }

            item(key = "live", contentType = "live") {
                if (hasActive) {
                    LiveSection(orders = overview.active, onOrderClick = onOrderClick)
                } else {
                    QuietBanner(onBrowseRestaurants)
                }
            }

            if (onReorder != null && overview.frequent.isNotEmpty()) {
                item(key = "habits", contentType = "habits") {
                    HabitsShelf(
                        restaurants = overview.frequent,
                        onReorder = onReorder,
                    )
                }
            }

            if (overview.deliveredCount >= 2) {
                item(key = "insights", contentType = "insights") {
                    InsightsStrip(overview)
                }
            }

            item(key = "history-header", contentType = "section-title") {
                HistoryHeader(
                    showSearch = overview.past.isNotEmpty(),
                    searchOpen = searchOpen,
                    onToggleSearch = {
                        if (searchOpen) onQueryChange("")
                        searchOpen = !searchOpen
                    },
                )
            }

            if (overview.past.isEmpty()) {
                item(key = "history-placeholder", contentType = "note") {
                    Text(
                        "Votre historique apparaîtra ici dès que vos commandes seront terminées.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                    )
                }
            } else {
                if (searchOpen) {
                    item(key = "history-search", contentType = "search") {
                        HistorySearchField(query = state.query, onQueryChange = onQueryChange)
                    }
                }

                item(key = "history-filters", contentType = "filters") {
                    HistoryFilters(
                        selected = state.filter,
                        overview = overview,
                        onSelect = onFilterChange,
                    )
                }

                if (sections.isEmpty()) {
                    item(key = "history-empty", contentType = "empty") {
                        EmptyHistory(
                            onReset = {
                                searchOpen = false
                                onResetHistory()
                            },
                        )
                    }
                } else {
                    sections.forEach { section ->
                        stickyHeader(key = "month-${section.label}", contentType = "month") {
                            MonthHeader(section.label)
                        }
                        items(
                            items = section.orders,
                            key = { "order-${it.id}" },
                            contentType = { "history-row" },
                        ) { order ->
                            HistoryRow(
                                order = order,
                                onClick = { onOrderClick(order.id) },
                                onReorder = onReorder,
                            )
                        }
                    }
                }
            }
        }

        // Keeps the active order reachable once the live zone has scrolled away.
        AnimatedVisibility(
            visible = hasActive && liveOffscreen,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, bottom = 16.dp),
        ) {
            MiniLiveBar(
                active = overview.active,
                onClick = {
                    val only = overview.active.singleOrNull()
                    if (only != null) {
                        onOrderClick(only.id)
                    } else {
                        scope.launch { listState.animateScrollToItem(1) }
                    }
                },
            )
        }
    }
}

@Composable
private fun OrdersTitle(overview: OrdersOverview) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 16.dp),
    ) {
        Text(
            "Mes commandes",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            summaryLine(overview),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Live zone
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LiveSection(
    orders: List<OrderSummary>,
    onOrderClick: (String) -> Unit,
) {
    // Drives the relative ages ("il y a 8 min"); only exists while orders are active.
    val now by produceState(initialValue = System.currentTimeMillis()) {
        while (true) {
            delay(LIVE_CLOCK_MS)
            value = System.currentTimeMillis()
        }
    }

    Column {
        Text(
            "En cours",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        Spacer(Modifier.height(12.dp))

        if (orders.size == 1) {
            val order = orders.first()
            LiveOrderCard(
                order = order,
                now = now,
                onClick = { onOrderClick(order.id) },
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        } else {
            val pagerState = rememberPagerState(pageCount = { orders.size })
            HorizontalPager(
                state = pagerState,
                contentPadding = PaddingValues(horizontal = 20.dp),
                pageSpacing = 12.dp,
            ) { page ->
                val order = orders[page]
                LiveOrderCard(
                    order = order,
                    now = now,
                    onClick = { onOrderClick(order.id) },
                )
            }
            Spacer(Modifier.height(12.dp))
            PagerDots(pagerState)
        }
    }
}

@Composable
private fun LiveOrderCard(
    order: OrderSummary,
    now: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val content = brandHeroContentColor()
    val colors = MaterialTheme.colorScheme
    val copy = remember(order.status) { liveCopy(order.status) }
    val createdAt = remember(order.createdAt) { orderEpochMillis(order.createdAt) }
    val age = relativeAge(createdAt, now)
    val restaurantName = order.restaurantName?.takeIf { it.isNotBlank() }
    val currentStep = orderProgressIndex(order.status)
    val stepCount = orderProgressSteps(order.status).size

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(28.dp),
        color = Color.Transparent,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .background(brandHeroBrush())
                .padding(20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                LivePill(age = age, content = content)
                Spacer(Modifier.weight(1f))
                Text(
                    formatOrderTotal(order.totalPrice),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = content,
                    maxLines = 1,
                )
            }

            Spacer(Modifier.height(16.dp))
            Text(
                restaurantName ?: "Restaurant indisponible",
                style = MaterialTheme.typography.titleSmall,
                color = content.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.Top) {
                Text(copy.emoji, fontSize = 34.sp)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        copy.headline,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = content,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        copy.detail,
                        style = MaterialTheme.typography.bodyMedium,
                        color = content.copy(alpha = 0.85f),
                    )
                }
            }

            if (currentStep >= 0 && stepCount > 0) {
                Spacer(Modifier.height(20.dp))
                ProgressTrack(current = currentStep, total = stepCount, color = content)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Étape ${currentStep + 1} sur $stepCount · ${orderStatusLabel(order.status)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = content.copy(alpha = 0.85f),
                )
            }

            Spacer(Modifier.height(16.dp))
            Surface(
                shape = CircleShape,
                color = content,
                contentColor = colors.primary,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "Suivre la commande",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        modifier = Modifier
                            .padding(start = 4.dp)
                            .size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun LivePill(
    age: String?,
    content: Color,
) {
    val pulse = rememberPulse(min = 0.3f, max = 1f)
    Surface(
        shape = CircleShape,
        color = content.copy(alpha = 0.18f),
        contentColor = content,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .graphicsLayer { this.alpha = pulse.value }
                    .background(content, CircleShape),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                if (age != null) "En direct · $age" else "En direct",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

/** Segmented lifecycle bar: done steps are solid, the current step pulses. */
@Composable
private fun ProgressTrack(
    current: Int,
    total: Int,
    color: Color,
) {
    val pulse = rememberPulse(min = 0.35f, max = 1f)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        repeat(total) { index ->
            val isCurrent = index == current
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .graphicsLayer { this.alpha = if (isCurrent) pulse.value else 1f }
                    .clip(CircleShape)
                    .background(if (index <= current) color else color.copy(alpha = 0.25f)),
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PagerDots(pagerState: PagerState) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
    ) {
        repeat(pagerState.pageCount) { index ->
            val active = pagerState.currentPage == index
            val width by animateDpAsState(
                targetValue = if (active) 20.dp else 6.dp,
                label = "dotWidth",
            )
            Box(
                modifier = Modifier
                    .padding(horizontal = 3.dp)
                    .height(6.dp)
                    .width(width)
                    .clip(CircleShape)
                    .background(if (active) colors.primary else colors.outlineVariant),
            )
        }
    }
}

@Composable
private fun QuietBanner(onBrowseRestaurants: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("🍽️", fontSize = 28.sp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Rien en route pour le moment",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    "Une petite faim ?",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(8.dp))
            FilledTonalButton(
                onClick = onBrowseRestaurants,
                contentPadding = PaddingValues(horizontal = 16.dp),
            ) {
                Text("Commander")
            }
        }
    }
}

@Composable
private fun MiniLiveBar(
    active: List<OrderSummary>,
    onClick: () -> Unit,
) {
    val first = active.firstOrNull() ?: return
    val colors = MaterialTheme.colorScheme
    val pulse = rememberPulse(min = 0.35f, max = 1f)
    val label = if (active.size > 1) {
        "${active.size} commandes en cours"
    } else {
        liveCopy(first.status).headline
    }

    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = colors.inverseSurface,
        contentColor = colors.inverseOnSurface,
        shadowElevation = 8.dp,
    ) {
        Row(
            modifier = Modifier.padding(start = 18.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .graphicsLayer { this.alpha = pulse.value }
                    .background(colors.inversePrimary, CircleShape),
            )
            Spacer(Modifier.width(10.dp))
            Text(
                label,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            Spacer(Modifier.width(12.dp))
            Surface(
                shape = CircleShape,
                color = colors.primary,
                contentColor = colors.onPrimary,
            ) {
                Text(
                    "Suivre",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Reorder and insights
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun HabitsShelf(
    restaurants: List<FrequentRestaurant>,
    onReorder: (OrderSummary) -> Unit,
) {
    Column(modifier = Modifier.padding(top = 28.dp)) {
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Text(
                "Commander à nouveau",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                "Vos restaurants habituels",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(12.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(restaurants, key = { it.name.lowercase() }, contentType = { "habit" }) { item ->
                HabitCard(item = item, onReorder = { onReorder(item.lastOrder) })
            }
        }
    }
}

@Composable
private fun HabitCard(
    item: FrequentRestaurant,
    onReorder: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier.width(152.dp),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            OrderAvatar(name = item.name, status = "DELIVERED", size = 52.dp)
            Spacer(Modifier.height(10.dp))
            Text(
                item.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                if (item.orderCount > 1) "${item.orderCount} commandes" else "1 commande",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            FilledTonalButton(
                onClick = onReorder,
                contentPadding = PaddingValues(horizontal = 8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Recommander", style = MaterialTheme.typography.labelMedium, maxLines = 1)
            }
        }
    }
}

@Composable
private fun InsightsStrip(overview: OrdersOverview) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 28.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        InsightTile(
            value = overview.deliveredCount.toString(),
            label = "Livrées",
            modifier = Modifier.weight(1f),
        )
        InsightTile(
            value = formatOrderTotal(overview.totalSpent),
            label = "Dépensé",
            modifier = Modifier.weight(1f),
        )
        InsightTile(
            value = overview.favoriteRestaurant ?: "—",
            label = "Favori",
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun InsightTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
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
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Archive
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun HistoryHeader(
    showSearch: Boolean,
    searchOpen: Boolean,
    onToggleSearch: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 8.dp, top = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            "Historique",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        if (showSearch) {
            IconButton(onClick = onToggleSearch) {
                Icon(
                    imageVector = if (searchOpen) Icons.Filled.Close else Icons.Outlined.Search,
                    contentDescription = if (searchOpen) "Fermer la recherche"
                    else "Rechercher dans l’historique",
                )
            }
        }
    }
}

@Composable
private fun HistorySearchField(
    query: String,
    onQueryChange: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 4.dp)
            .focusRequester(focusRequester),
        singleLine = true,
        shape = CircleShape,
        placeholder = { Text("Rechercher un restaurant") },
        leadingIcon = {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
            )
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = colors.surfaceVariant,
            unfocusedContainerColor = colors.surfaceVariant,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            focusedTextColor = colors.onSurface,
            unfocusedTextColor = colors.onSurface,
        ),
    )
}

@Composable
private fun HistoryFilters(
    selected: HistoryFilter,
    overview: OrdersOverview,
    onSelect: (HistoryFilter) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        HistoryFilter.entries.forEach { filter ->
            FilterPill(
                label = filter.label,
                count = overview.count(filter),
                selected = filter == selected,
                onClick = { onSelect(filter) },
            )
        }
    }
}

@Composable
private fun FilterPill(
    label: String,
    count: Int,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val container by animateColorAsState(
        targetValue = if (selected) colors.onSurface else colors.surface,
        label = "pillContainer",
    )
    val content = if (selected) colors.surface else colors.onSurface

    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = container,
        contentColor = content,
        border = if (selected) null else BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.width(6.dp))
            Text(
                count.toString(),
                style = MaterialTheme.typography.labelMedium,
                color = content.copy(alpha = 0.7f),
            )
        }
    }
}

@Composable
private fun MonthHeader(label: String) {
    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            label,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
        )
    }
}

@Composable
private fun HistoryRow(
    order: OrderSummary,
    onClick: () -> Unit,
    onReorder: ((OrderSummary) -> Unit)?,
) {
    val colors = MaterialTheme.colorScheme
    val restaurantName = order.restaurantName?.takeIf { it.isNotBlank() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OrderAvatar(name = restaurantName, status = order.status, size = 48.dp)
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    restaurantName ?: "Restaurant indisponible",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (restaurantName == null) colors.onSurfaceVariant
                    else colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    formatOrderDate(order.createdAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                )
                Spacer(Modifier.height(4.dp))
                StatusLabel(order.status)
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    formatOrderTotal(order.totalPrice),
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                    maxLines = 1,
                )
                if (onReorder != null && order.status == "DELIVERED") {
                    TextButton(
                        onClick = { onReorder(order) },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                    ) {
                        Text("Recommander", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
        Box(
            modifier = Modifier
                .padding(start = 82.dp)
                .fillMaxWidth()
                .height(1.dp)
                .background(colors.outlineVariant.copy(alpha = 0.4f)),
        )
    }
}

@Composable
private fun OrderAvatar(
    name: String?,
    status: String,
    size: Dp,
) {
    val colors = MaterialTheme.colorScheme
    val (container, content) = when (status) {
        "DELIVERED" -> Color(0xFF2EB872).copy(alpha = 0.16f) to colors.onSurface
        "REJECTED", "CANCELLED" -> colors.errorContainer to colors.onErrorContainer
        else -> colors.primaryContainer to colors.onPrimaryContainer
    }
    Box(
        modifier = Modifier
            .size(size)
            .background(container, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            name?.trim()?.take(1)?.uppercase() ?: "?",
            fontSize = (size.value * 0.42f).sp,
            fontWeight = FontWeight.Bold,
            color = content,
        )
    }
}

@Composable
private fun StatusLabel(status: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(statusAccent(status), CircleShape),
        )
        Spacer(Modifier.width(6.dp))
        Text(
            orderStatusLabel(status),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun statusAccent(status: String): Color {
    val colors = MaterialTheme.colorScheme
    return when (status) {
        "DELIVERED" -> Color(0xFF2EB872)
        "REJECTED", "CANCELLED" -> colors.error
        else -> colors.primary
    }
}

@Composable
private fun EmptyHistory(onReset: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("🔍", fontSize = 40.sp)
        Spacer(Modifier.height(12.dp))
        Text(
            "Aucune commande ne correspond",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(4.dp))
        TextButton(onClick = onReset) { Text("Réinitialiser les filtres") }
    }
}

/**
 * Kept `internal` (same signature as before): other screens of the package may
 * still use it for a plain status chip.
 */
@Composable
internal fun StatusBadge(status: String) {
    val colors = MaterialTheme.colorScheme
    val container: Color
    val content: Color
    when (status) {
        "DELIVERED" -> {
            container = Color(0xFF2EB872).copy(alpha = 0.16f)
            content = colors.onSurface
        }

        "REJECTED", "CANCELLED" -> {
            container = colors.errorContainer
            content = colors.onErrorContainer
        }

        "CREATED" -> {
            container = colors.surfaceContainerHigh
            content = colors.onSurfaceVariant
        }

        else -> {
            container = colors.primaryContainer
            content = colors.onPrimaryContainer
        }
    }

    Surface(
        shape = CircleShape,
        color = container,
        contentColor = content,
    ) {
        Text(
            orderStatusLabel(status),
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Loading, empty, error
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun OrdersSkeleton() {
    val pulse = rememberPulse(min = 0.35f, max = 0.75f)
    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 16.dp)) {
            SkeletonBlock(
                pulse = pulse,
                shape = CircleShape,
                modifier = Modifier
                    .width(200.dp)
                    .height(28.dp),
            )
            Spacer(Modifier.height(8.dp))
            SkeletonBlock(
                pulse = pulse,
                shape = CircleShape,
                modifier = Modifier
                    .width(120.dp)
                    .height(14.dp),
            )
        }
        SkeletonBlock(
            pulse = pulse,
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .fillMaxWidth()
                .height(220.dp),
        )
        Spacer(Modifier.height(28.dp))
        repeat(3) {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SkeletonBlock(pulse = pulse, shape = CircleShape, modifier = Modifier.size(48.dp))
                Spacer(Modifier.width(14.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SkeletonBlock(
                        pulse = pulse,
                        shape = CircleShape,
                        modifier = Modifier
                            .width(160.dp)
                            .height(14.dp),
                    )
                    SkeletonBlock(
                        pulse = pulse,
                        shape = CircleShape,
                        modifier = Modifier
                            .width(110.dp)
                            .height(10.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SkeletonBlock(
    pulse: State<Float>,
    shape: Shape,
    modifier: Modifier = Modifier,
) {
    val color = MaterialTheme.colorScheme.surfaceVariant
    Box(
        modifier = modifier
            .graphicsLayer { this.alpha = pulse.value }
            .clip(shape)
            .background(color),
    )
}

/** Shared pulse; read only inside graphicsLayer so it never triggers recomposition. */
@Composable
private fun rememberPulse(
    min: Float,
    max: Float,
): State<Float> {
    val transition = rememberInfiniteTransition(label = "pulse")
    return transition.animateFloat(
        initialValue = min,
        targetValue = max,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulseValue",
    )
}

@Composable
private fun EmptyOrders(onBrowseRestaurants: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("🧾", fontSize = 56.sp)
        Spacer(Modifier.height(16.dp))
        Text(
            "Aucune commande pour l’instant",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Vos commandes en cours et passées apparaîtront ici, avec leur suivi en direct.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onBrowseRestaurants,
            modifier = Modifier.height(48.dp),
            shape = MaterialTheme.shapes.medium,
        ) {
            Text("Parcourir les restaurants")
        }
    }
}

@Composable
private fun OrdersError(
    message: String,
    onRetry: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = Icons.Outlined.ErrorOutline,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(32.dp),
        )
        Spacer(Modifier.height(12.dp))
        Text(
            "Commandes indisponibles",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onRetry,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = MaterialTheme.shapes.medium,
        ) {
            Text("Réessayer")
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Presentation copy (pure helpers)
// ─────────────────────────────────────────────────────────────────────────────

private data class LiveCopy(
    val emoji: String,
    val headline: String,
    val detail: String,
)

/** Human wording for the in-progress statuses; unknown ones fall back to the raw label. */
private fun liveCopy(status: String): LiveCopy = when (status) {
    "CREATED" -> LiveCopy(
        "⏳",
        "En attente du restaurant",
        "Vous pouvez encore l’annuler tant qu’il n’a pas accepté.",
    )

    "ACCEPTED" -> LiveCopy(
        "👨‍🍳",
        "Votre commande est en préparation",
        "Le restaurant s’en occupe.",
    )

    "AVAILABLE_FOR_DELIVERY" -> LiveCopy(
        "📦",
        "Prête, on cherche un livreur",
        "Un livreur va bientôt la récupérer.",
    )

    "ASSIGNED" -> LiveCopy(
        "🛵",
        "Un livreur est assigné",
        "Il se dirige vers le restaurant.",
    )

    "PICKED_UP" -> LiveCopy(
        "🚀",
        "Votre commande est en route",
        "Suivez le livreur en direct.",
    )

    else -> LiveCopy("🧾", orderStatusLabel(status), "Touchez pour voir le détail.")
}

/** "À l’instant", "il y a 8 min", "il y a 2 h"; null beyond a day (the date is shown instead). */
private fun relativeAge(createdAtMillis: Long?, now: Long): String? {
    if (createdAtMillis == null) return null
    val minutes = ((now - createdAtMillis) / 60_000L).coerceAtLeast(0L)
    return when {
        minutes < 1L -> "à l’instant"
        minutes < 60L -> "il y a $minutes min"
        minutes < 24L * 60L -> "il y a ${minutes / 60L} h"
        else -> null
    }
}

private fun summaryLine(overview: OrdersOverview): String {
    val total = overview.active.size + overview.past.size
    val totalLabel = if (total > 1) "$total commandes" else "$total commande"
    return if (overview.active.isNotEmpty()) {
        "${overview.active.size} en cours · $totalLabel"
    } else {
        totalLabel
    }
}