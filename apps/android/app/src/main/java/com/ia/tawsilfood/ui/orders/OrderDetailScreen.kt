package com.ia.tawsilfood.ui.orders

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.outlined.TwoWheeler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ia.tawsilfood.auth.OrderDetail
import com.ia.tawsilfood.auth.brandHeroBrush
import com.ia.tawsilfood.auth.brandHeroContentColor
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style

private const val OPEN_FREE_MAP_STYLE = "https://tiles.openfreemap.org/styles/liberty"
private const val TRACKING_ZOOM = 14.0

private val ScreenPadding = 20.dp
private val SheetOverlap = 24.dp
private val SheetCorner = 28.dp
private val CardCorner = 24.dp
private val TrackingHeroHeight = 320.dp

/**
 * Order tracking screen, organised around one question: "where is my order and
 * what happens next?"
 *
 * - A hero (live map while a courier is assigned/en route, status stage otherwise)
 * - An overlapping status sheet: headline, ETA, segmented progress
 * - "En ce moment" journey card with an expandable timeline
 * - Route card (restaurant → courier → address)
 * - Collapsed order summary, help entry point
 * - A floating, contextual action bar (cancel / reorder)
 *
 * [onReorder] and [onContactSupport] are optional: the matching buttons are
 * hidden when the host does not provide them.
 */
@Composable
fun OrderDetailScreen(
    orderId: String,
    onBack: () -> Unit,
    viewModel: OrderDetailViewModel = viewModel(),
    onReorder: ((OrderDetail) -> Unit)? = null,
    onContactSupport: ((OrderDetail) -> Unit)? = null,
) {
    val state by viewModel.uiState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(orderId) { viewModel.load(orderId) }

    // Reload on resume so a status change made by the restaurant appears when
    // the user comes back to this screen.
    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) {
                viewModel.reload()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    BackHandler(onBack = onBack)

    if (state.showCancelDialog) {
        CancelOrderDialog(
            isCancelling = state.isCancelling,
            onConfirm = viewModel::confirmCancel,
            onDismiss = viewModel::dismissCancelDialog,
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        when (val content = state.content) {
            is OrderLoadState.Loaded -> OrderDetailLoaded(
                loaded = content,
                connectionIssue = state.connectionIssue,
                canCancel = state.canCancel,
                cancellationError = (state.cancellation as? CancellationState.Failed)?.message,
                onBack = onBack,
                onCancel = viewModel::requestCancel,
                onDismissError = viewModel::dismissCancellationError,
                onReorder = onReorder,
                onContactSupport = onContactSupport,
            )

            is OrderLoadState.Loading -> {
                LoadingSkeleton()
                BackOverlay(onBack)
            }

            is OrderLoadState.NotFound -> {
                OrderNotFound(onBack = onBack)
                BackOverlay(onBack)
            }

            is OrderLoadState.Error -> {
                DetailError(message = content.message, onRetry = viewModel::reload)
                BackOverlay(onBack)
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Loaded screen
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun OrderDetailLoaded(
    loaded: OrderLoadState.Loaded,
    connectionIssue: Boolean,
    canCancel: Boolean,
    cancellationError: String?,
    onBack: () -> Unit,
    onCancel: () -> Unit,
    onDismissError: () -> Unit,
    onReorder: ((OrderDetail) -> Unit)?,
    onContactSupport: ((OrderDetail) -> Unit)?,
) {
    val order = loaded.order
    val journey = loaded.journey

    val listState = rememberLazyListState()
    var showHelp by rememberSaveable { mutableStateOf(false) }

    val thresholdPx = with(LocalDensity.current) { 96.dp.toPx() }
    val collapsed by remember(thresholdPx) {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 ||
                    listState.firstVisibleItemScrollOffset > thresholdPx
        }
    }

    val hasReorder = onReorder != null
    val barVisible =
        (journey.action == OrderAction.Cancel && canCancel) ||
                (journey.action == OrderAction.Reorder && hasReorder)
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bottomPadding = navBottom + if (barVisible) 112.dp else 32.dp

    val tracking = journey.tracking
    val focusLat = tracking?.focusLatitude
    val focusLon = tracking?.focusLongitude

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = bottomPadding),
        ) {
            item(key = "hero") {
                if (tracking != null && focusLat != null && focusLon != null) {
                    TrackingHero(
                        tracking = tracking,
                        latitude = focusLat,
                        longitude = focusLon,
                    )
                } else {
                    StageHero(journey)
                }
            }

            item(key = "panel") {
                StatusPanel(journey = journey, connectionIssue = connectionIssue)
            }

            item(key = "journey") {
                JourneyCard(
                    journey = journey,
                    modifier = Modifier
                        .padding(horizontal = ScreenPadding)
                        .padding(top = 4.dp),
                )
            }

            item(key = "route") {
                RouteCard(
                    journey = journey,
                    modifier = Modifier
                        .padding(horizontal = ScreenPadding)
                        .padding(top = 16.dp),
                )
            }

            item(key = "summary") {
                SummaryCard(
                    summary = journey.summary,
                    modifier = Modifier
                        .padding(horizontal = ScreenPadding)
                        .padding(top = 16.dp),
                )
            }

            item(key = "help") {
                HelpRow(
                    hint = journey.supportHint,
                    onClick = { showHelp = true },
                    modifier = Modifier
                        .padding(horizontal = ScreenPadding)
                        .padding(top = 16.dp),
                )
            }
        }

        TopOverlay(
            collapsed = collapsed,
            journey = journey,
            onBack = onBack,
            onHelp = { showHelp = true },
            modifier = Modifier.align(Alignment.TopCenter),
        )

        BottomArea(
            action = journey.action,
            barVisible = barVisible,
            cancellationError = cancellationError,
            onCancel = onCancel,
            onReorder = { onReorder?.invoke(order) },
            onDismissError = onDismissError,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }

    if (showHelp) {
        HelpSheet(
            journey = journey,
            onContactSupport = onContactSupport?.let { callback -> { callback(order) } },
            onDismiss = { showHelp = false },
        )
    }
}

/** Lets an item overlap the previous one; the layout height shrinks by [overlap]. */
private fun Modifier.overlapTop(overlap: Dp): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    val px = overlap.roundToPx().coerceAtMost(placeable.height)
    layout(placeable.width, placeable.height - px) {
        placeable.place(0, -px)
    }
}

@Composable
private fun rememberDetailPulse(): State<Float> {
    val transition = rememberInfiniteTransition(label = "detailPulse")
    return transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "detailPulseAlpha",
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// Top overlay (floating buttons → sticky header)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun TopOverlay(
    collapsed: Boolean,
    journey: OrderJourney,
    onBack: () -> Unit,
    onHelp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val progress by animateFloatAsState(
        targetValue = if (collapsed) 1f else 0f,
        label = "overlayProgress",
    )
    val elevation by animateDpAsState(
        targetValue = if (collapsed) 4.dp else 0.dp,
        label = "overlayElevation",
    )
    val subtitle = journey.tracking?.etaMinutes?.let { "Arrivée estimée ≈ $it min" }
        ?: journey.restaurantName
        ?: journey.reference

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(elevation)
            .background(colors.surface.copy(alpha = progress)),
    ) {
        Row(
            modifier = Modifier
                .statusBarsPadding()
                .height(64.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DetailCircleButton(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Retour",
                onClick = onBack,
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
                    .graphicsLayer { alpha = progress },
            ) {
                Text(
                    "${journey.headline.emoji} ${journey.headline.title}",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            DetailCircleButton(
                icon = Icons.AutoMirrored.Outlined.HelpOutline,
                contentDescription = "Aide",
                onClick = onHelp,
            )
        }
    }
}

@Composable
private fun DetailCircleButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = colors.surface.copy(alpha = 0.94f),
        contentColor = colors.onSurface,
        shadowElevation = 3.dp,
        modifier = modifier.size(48.dp),
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
private fun BackOverlay(onBack: () -> Unit) {
    Box(
        modifier = Modifier
            .statusBarsPadding()
            .padding(12.dp),
    ) {
        DetailCircleButton(
            icon = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Retour",
            onClick = onBack,
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Hero: live map or status stage
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun TrackingHero(
    tracking: LiveTracking,
    latitude: Double,
    longitude: Double,
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(TrackingHeroHeight),
    ) {
        TrackingMap(
            latitude = latitude,
            longitude = longitude,
            modifier = Modifier.fillMaxSize(),
        )

        // Keeps the floating buttons legible over any map tile.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Black.copy(alpha = 0.32f), Color.Transparent),
                    ),
                ),
        )

        MapPin(
            hasDriver = tracking.hasDriver,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = SheetOverlap),
        )

        val chipText = if (tracking.hasDriver) {
            tracking.lastUpdateAt?.let { "Mis à jour à ${formatOrderTime(it)}" }
                ?: "Suivi en direct"
        } else {
            "Position du livreur bientôt disponible"
        }
        Surface(
            shape = CircleShape,
            color = colors.surface.copy(alpha = 0.95f),
            shadowElevation = 3.dp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = SheetOverlap + 12.dp),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DetailPulseDot(color = colors.primary)
                Spacer(Modifier.width(8.dp))
                Text(
                    chipText,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurface,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun MapPin(hasDriver: Boolean, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val pulse = rememberDetailPulse()
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        if (hasDriver) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .graphicsLayer { alpha = pulse.value * 0.3f }
                    .background(colors.primary, CircleShape),
            )
        }
        Surface(
            shape = CircleShape,
            color = colors.primary,
            contentColor = colors.onPrimary,
            border = BorderStroke(3.dp, Color.White),
            shadowElevation = 6.dp,
            modifier = Modifier.size(46.dp),
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (hasDriver) Icons.Outlined.TwoWheeler else Icons.Filled.LocationOn,
                    contentDescription = if (hasDriver) "Livreur" else "Adresse de livraison",
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}

@Composable
private fun StageHero(journey: OrderJourney) {
    val colors = MaterialTheme.colorScheme
    val negative = journey.isNegative
    val brush: Brush = if (negative) SolidColor(colors.errorContainer) else brandHeroBrush()
    val content: Color = if (negative) colors.onErrorContainer else brandHeroContentColor()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(brush)
            .statusBarsPadding()
            .padding(
                start = ScreenPadding,
                end = ScreenPadding,
                top = 64.dp,
                bottom = SheetOverlap + 20.dp,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .background(content.copy(alpha = 0.14f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Crossfade(targetState = journey.headline.emoji, label = "stageEmoji") { emoji ->
                Text(emoji, fontSize = 44.sp)
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            journey.restaurantName ?: "Votre commande",
            style = MaterialTheme.typography.titleMedium,
            color = content,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            "${journey.reference} · ${journey.placedAtLabel}",
            style = MaterialTheme.typography.bodySmall,
            color = content.copy(alpha = 0.8f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Status panel: headline, ETA, segmented progress
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun StatusPanel(
    journey: OrderJourney,
    connectionIssue: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    val headline = journey.headline
    val etaMinutes = journey.tracking?.etaMinutes
    val distanceKm = journey.tracking?.distanceKm

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .zIndex(1f)
            .overlapTop(SheetOverlap)
            .clip(RoundedCornerShape(topStart = SheetCorner, topEnd = SheetCorner))
            .background(colors.background)
            .padding(
                start = ScreenPadding,
                end = ScreenPadding,
                top = SheetCorner,
                bottom = 8.dp,
            ),
    ) {
        if (connectionIssue) {
            Surface(
                shape = CircleShape,
                color = colors.surfaceVariant,
                contentColor = colors.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 12.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ErrorOutline,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "Connexion instable · dernières infos affichées",
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
        }

        Text(
            headline.title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = colors.onSurface,
        )
        if (headline.subtitle.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                headline.subtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onSurfaceVariant,
            )
        }

        if (etaMinutes != null) {
            Spacer(Modifier.height(16.dp))
            EtaBlock(etaMinutes = etaMinutes, distanceKm = distanceKm)
        }

        if (journey.showsProgress) {
            Spacer(Modifier.height(20.dp))
            SegmentedProgress(journey = journey)
            journey.stepLabel?.let { label ->
                Spacer(Modifier.height(8.dp))
                Text(
                    label,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun EtaBlock(etaMinutes: Int, distanceKm: Double?) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.primaryContainer,
        contentColor = colors.onPrimaryContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    "Arrivée estimée",
                    style = MaterialTheme.typography.labelMedium,
                )
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        "≈ $etaMinutes",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "min",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                }
            }
            if (distanceKm != null) {
                Column(horizontalAlignment = Alignment.End) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        formatDistance(distanceKm),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        "de chez vous",
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
        }
    }
}

@Composable
private fun SegmentedProgress(journey: OrderJourney) {
    val colors = MaterialTheme.colorScheme
    val pulse = rememberDetailPulse()
    val steps = journey.steps
    val description = journey.stepLabel ?: "Progression de la commande"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        steps.forEach { step ->
            val reached = step.state != JourneyStepState.Upcoming
            val color by animateColorAsState(
                targetValue = if (reached) colors.primary else colors.outlineVariant,
                label = "segmentColor",
            )
            val pulsing = step.state == JourneyStepState.Current && !journey.isTerminal
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(color)
                    .then(
                        if (pulsing) Modifier.graphicsLayer { alpha = pulse.value }
                        else Modifier,
                    ),
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Journey card + timeline
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun JourneyCard(
    journey: OrderJourney,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val negative = journey.isNegative
    var expanded by rememberSaveable { mutableStateOf(negative) }
    val chevron by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "journeyChevron",
    )

    val focus = journey.currentStep ?: journey.steps.lastOrNull()
    val next = journey.nextStep
    val container = if (negative) colors.errorContainer else colors.surfaceVariant.copy(alpha = 0.5f)
    val onContainer = if (negative) colors.onErrorContainer else colors.onSurface
    val accent = if (negative) colors.onErrorContainer else colors.primary
    val overline = when {
        journey.phase == OrderPhase.Delivered -> "Terminé"
        negative -> "Détail"
        else -> "En ce moment"
    }

    Surface(
        shape = RoundedCornerShape(CardCorner),
        color = container,
        contentColor = onContainer,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp)) {
            Text(
                overline.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = accent,
            )
            Spacer(Modifier.height(8.dp))

            if (focus != null) {
                Row(verticalAlignment = Alignment.Top) {
                    if (!journey.isTerminal) {
                        DetailPulseDot(
                            color = colors.primary,
                            modifier = Modifier.padding(top = 6.dp, end = 10.dp),
                        )
                    }
                    Column {
                        Text(
                            focus.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        if (focus.description.isNotBlank()) {
                            Text(
                                focus.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = onContainer.copy(alpha = 0.8f),
                                modifier = Modifier.padding(top = 2.dp),
                            )
                        }
                    }
                }
            }

            if (next != null) {
                Spacer(Modifier.height(10.dp))
                Text(
                    "Ensuite · ${next.title}",
                    style = MaterialTheme.typography.bodySmall,
                    color = onContainer.copy(alpha = 0.7f),
                )
            }

            if (journey.steps.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clickable { expanded = !expanded },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        if (expanded) "Masquer les étapes" else "Voir toutes les étapes",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = accent,
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowDown,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.graphicsLayer { rotationZ = chevron },
                    )
                }
            } else {
                Spacer(Modifier.height(16.dp))
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                Timeline(
                    steps = journey.steps,
                    contentColor = onContainer,
                    modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
                )
            }
        }
    }
}

@Composable
private fun Timeline(
    steps: List<JourneyStep>,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Column(modifier = modifier) {
        steps.forEachIndexed { index, step ->
            val isLast = index == steps.lastIndex
            val upcoming = step.state == JourneyStepState.Upcoming
            DetailRailRow(
                lineColor = if (step.state == JourneyStepState.Done) {
                    colors.primary
                } else {
                    contentColor.copy(alpha = 0.2f)
                },
                showLine = !isLast,
                markerSize = 24.dp,
                marker = { TimelineDot(step) },
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            step.title,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (step.state == JourneyStepState.Current) {
                                FontWeight.Bold
                            } else {
                                FontWeight.Normal
                            },
                            color = if (upcoming) contentColor.copy(alpha = 0.5f) else contentColor,
                        )
                        if (step.description.isNotBlank() && !upcoming) {
                            Text(
                                step.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = contentColor.copy(alpha = 0.75f),
                            )
                        }
                    }
                    step.timeLabel?.let { time ->
                        Spacer(Modifier.width(8.dp))
                        Text(
                            time,
                            style = MaterialTheme.typography.labelMedium,
                            color = contentColor.copy(alpha = 0.7f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TimelineDot(step: JourneyStep) {
    val colors = MaterialTheme.colorScheme
    val pulse = rememberDetailPulse()
    when {
        step.isNegative -> DotFilled(
            background = colors.error,
            icon = Icons.Filled.Close,
            tint = colors.onError,
        )

        step.state == JourneyStepState.Done -> DotFilled(
            background = colors.primary,
            icon = Icons.Filled.Check,
            tint = colors.onPrimary,
        )

        step.state == JourneyStepState.Current -> Box(
            modifier = Modifier
                .size(24.dp)
                .border(2.dp, colors.primary, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .graphicsLayer { alpha = pulse.value }
                    .background(colors.primary, CircleShape),
            )
        }

        else -> Box(
            modifier = Modifier
                .size(24.dp)
                .border(2.dp, colors.outlineVariant, CircleShape),
        )
    }
}

@Composable
private fun DotFilled(background: Color, icon: ImageVector, tint: Color) {
    Box(
        modifier = Modifier
            .size(24.dp)
            .background(background, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(14.dp),
        )
    }
}

/** A marker + connector rail on the left, free content on the right. */
@Composable
private fun DetailRailRow(
    lineColor: Color,
    showLine: Boolean,
    markerSize: Dp,
    marker: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Row(modifier = modifier.height(IntrinsicSize.Min)) {
        Column(
            modifier = Modifier
                .width(markerSize)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            marker()
            if (showLine) {
                Box(
                    modifier = Modifier
                        .padding(vertical = 4.dp)
                        .width(2.dp)
                        .weight(1f)
                        .background(lineColor, RoundedCornerShape(1.dp)),
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (showLine) 16.dp else 0.dp),
        ) {
            content()
        }
    }
}

@Composable
private fun DetailPulseDot(
    color: Color,
    modifier: Modifier = Modifier,
) {
    val pulse = rememberDetailPulse()
    Box(
        modifier = modifier
            .size(10.dp)
            .graphicsLayer { alpha = pulse.value }
            .background(color, CircleShape),
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// Route card
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun RouteCard(
    journey: OrderJourney,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val stops = journey.route
    Surface(
        shape = RoundedCornerShape(CardCorner),
        color = colors.surfaceVariant.copy(alpha = 0.5f),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Trajet",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface,
            )
            Spacer(Modifier.height(14.dp))
            stops.forEachIndexed { index, stop ->
                val isLast = index == stops.lastIndex
                DetailRailRow(
                    lineColor = if (stop.state == JourneyStepState.Done) {
                        colors.primary
                    } else {
                        colors.outlineVariant
                    },
                    showLine = !isLast,
                    markerSize = 36.dp,
                    marker = { StopMarker(stop) },
                ) {
                    Column(
                        modifier = Modifier.heightIn(min = 36.dp),
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            stop.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (stop.subtitle.isNotBlank()) {
                            Text(
                                stop.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StopMarker(stop: RouteStop) {
    val colors = MaterialTheme.colorScheme
    val icon = when (stop.role) {
        RouteRole.Restaurant -> Icons.Outlined.Storefront
        RouteRole.Courier -> Icons.Outlined.TwoWheeler
        RouteRole.Destination -> Icons.Filled.LocationOn
    }
    val (background, tint) = when (stop.state) {
        JourneyStepState.Done -> colors.primary to colors.onPrimary
        JourneyStepState.Current -> colors.primaryContainer to colors.primary
        JourneyStepState.Upcoming -> Color.Transparent to colors.onSurfaceVariant
    }
    Box(
        modifier = Modifier
            .size(36.dp)
            .background(background, CircleShape)
            .then(
                if (stop.state == JourneyStepState.Upcoming) {
                    Modifier.border(1.5.dp, colors.outlineVariant, CircleShape)
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(20.dp),
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Summary (collapsed by default)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun SummaryCard(
    summary: OrderSummary,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    var expanded by rememberSaveable { mutableStateOf(false) }
    val chevron by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "summaryChevron",
    )

    Surface(
        shape = RoundedCornerShape(CardCorner),
        color = colors.surfaceVariant.copy(alpha = 0.5f),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(colors.primaryContainer, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ReceiptLong,
                        contentDescription = null,
                        tint = colors.onPrimaryContainer,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Récapitulatif",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface,
                    )
                    if (summary.itemsPreview.isNotBlank()) {
                        Text(
                            summary.itemsPreview,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        summary.totalLabel,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface,
                        maxLines = 1,
                    )
                    Text(
                        summary.itemCountLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = if (expanded) "Réduire" else "Développer",
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.graphicsLayer { rotationZ = chevron },
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
                    HorizontalDivider(color = colors.outlineVariant)
                    if (summary.lines.isEmpty()) {
                        Text(
                            "Aucun article disponible.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 12.dp),
                        )
                    } else {
                        summary.lines.forEach { line -> SummaryLineRow(line) }
                    }
                    HorizontalDivider(color = colors.outlineVariant)
                    Spacer(Modifier.height(12.dp))
                    PriceRow("Sous-total", summary.subtotalLabel)
                    Spacer(Modifier.height(6.dp))
                    PriceRow("Frais de livraison", summary.deliveryFeeLabel)
                    Spacer(Modifier.height(10.dp))
                    PriceRow("Total", summary.totalLabel, emphasized = true)
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Payments,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            summary.paymentLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryLineRow(line: SummaryLine) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .heightIn(min = 28.dp)
                .background(colors.primaryContainer, RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                line.quantityLabel,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = colors.onPrimaryContainer,
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                line.name,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                line.unitPriceLabel,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(
            line.totalLabel,
            style = MaterialTheme.typography.titleSmall,
            color = colors.onSurface,
            maxLines = 1,
        )
    }
}

@Composable
private fun PriceRow(
    label: String,
    value: String,
    emphasized: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    val style = if (emphasized) {
        MaterialTheme.typography.titleMedium
    } else {
        MaterialTheme.typography.bodyMedium
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label,
            style = style,
            color = if (emphasized) colors.onSurface else colors.onSurfaceVariant,
        )
        Text(
            value,
            style = style,
            fontWeight = if (emphasized) FontWeight.Bold else FontWeight.Normal,
            color = colors.onSurface,
            maxLines = 1,
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Help
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun HelpRow(
    hint: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(CardCorner),
        color = colors.surfaceVariant.copy(alpha = 0.5f),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(CardCorner))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(colors.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.SupportAgent,
                    contentDescription = null,
                    tint = colors.onPrimaryContainer,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Besoin d’aide ?",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface,
                )
                Text(
                    hint,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HelpSheet(
    journey: OrderJourney,
    onContactSupport: (() -> Unit)?,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = ScreenPadding)
                .padding(bottom = 24.dp),
        ) {
            Text(
                "Besoin d’aide ?",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                journey.supportHint,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
            Spacer(Modifier.height(20.dp))

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.surfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Référence de commande",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSurfaceVariant,
                        )
                        Text(
                            journey.reference,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface,
                        )
                    }
                    FilledTonalButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(journey.reference))
                            copied = true
                        },
                    ) {
                        Icon(
                            imageVector = if (copied) Icons.Filled.Check else Icons.Outlined.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (copied) "Copiée" else "Copier")
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            if (onContactSupport != null) {
                Button(
                    onClick = {
                        onContactSupport()
                        onDismiss()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SupportAgent,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Contacter le support")
                }
            } else {
                Text(
                    "Indiquez cette référence au support ou au restaurant pour accélérer le traitement.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Bottom action area
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun BottomArea(
    action: OrderAction,
    barVisible: Boolean,
    cancellationError: String?,
    onCancel: () -> Unit,
    onReorder: () -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        if (cancellationError != null) {
            ErrorBanner(
                message = cancellationError,
                onDismiss = onDismissError,
                modifier = Modifier
                    .then(if (barVisible) Modifier else Modifier.navigationBarsPadding())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }
        AnimatedVisibility(
            visible = barVisible,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
        ) {
            ActionBar(action = action, onCancel = onCancel, onReorder = onReorder)
        }
    }
}

@Composable
private fun ActionBar(
    action: OrderAction,
    onCancel: () -> Unit,
    onReorder: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        color = colors.surface,
        shadowElevation = 12.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(horizontal = ScreenPadding, vertical = 12.dp),
        ) {
            when (action) {
                OrderAction.Cancel -> {
                    OutlinedButton(
                        onClick = onCancel,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, colors.error),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.error),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Cancel,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Annuler la commande")
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Possible tant que le restaurant n’a pas accepté la commande.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                OrderAction.Reorder -> Button(
                    onClick = onReorder,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Replay,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Commander à nouveau")
                }

                OrderAction.None -> Unit
            }
        }
    }
}

@Composable
private fun ErrorBanner(
    message: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = colors.errorContainer,
        contentColor = colors.onErrorContainer,
        shadowElevation = 4.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, top = 4.dp, bottom = 4.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Outlined.ErrorOutline,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                message,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Fermer",
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Live map (display-only: gestures are disabled so the page keeps scrolling)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun TrackingMap(
    latitude: Double,
    longitude: Double,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val density = LocalDensity.current
    var mapRef by remember { mutableStateOf<MapLibreMap?>(null) }
    val mapView = remember(context) {
        MapView(context).also { it.onCreate(null) }
    }
    // Keeps the logo and the (required) attribution visible above the overlapping sheet.
    val bottomInsetPx = with(density) { (SheetOverlap + 8.dp).roundToPx() }

    LaunchedEffect(latitude, longitude, mapRef) {
        mapRef?.animateCamera(
            CameraUpdateFactory.newLatLngZoom(
                LatLng(latitude, longitude),
                TRACKING_ZOOM,
            ),
        )
    }

    DisposableEffect(mapView, lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        mapView.getMapAsync { map ->
            mapRef = map
            val ui = map.uiSettings
            ui.setAllGesturesEnabled(false)
            ui.isLogoEnabled = true
            ui.isAttributionEnabled = true
            ui.setLogoMargins(
                ui.logoMarginLeft,
                ui.logoMarginTop,
                ui.logoMarginRight,
                ui.logoMarginBottom + bottomInsetPx,
            )
            ui.setAttributionMargins(
                ui.attributionMarginLeft,
                ui.attributionMarginTop,
                ui.attributionMarginRight,
                ui.attributionMarginBottom + bottomInsetPx,
            )
            map.setStyle(Style.Builder().fromUri(OPEN_FREE_MAP_STYLE)) {
                map.cameraPosition = CameraPosition.Builder()
                    .target(LatLng(latitude, longitude))
                    .zoom(TRACKING_ZOOM)
                    .build()
            }
        }

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDestroy()
        }
    }

    Box(modifier = modifier) {
        AndroidView(
            factory = { mapView },
            modifier = Modifier.fillMaxSize(),
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Loading / error states
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun LoadingSkeleton() {
    val pulse = rememberDetailPulse()
    val block = MaterialTheme.colorScheme.surfaceVariant
    Column(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = 0.5f + pulse.value * 0.5f },
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .background(block),
        )
        Column(
            modifier = Modifier.padding(ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .height(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(block),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.5f)
                    .height(16.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(block),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clip(RoundedCornerShape(CardCorner))
                    .background(block),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clip(RoundedCornerShape(CardCorner))
                    .background(block),
            )
        }
    }
}

@Composable
private fun OrderNotFound(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(64.dp),
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ReceiptLong,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            "Commande introuvable",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Cette commande n’existe pas ou n’est plus accessible.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onBack,
            modifier = Modifier.height(48.dp),
            shape = MaterialTheme.shapes.medium,
        ) {
            Text("Retour à mes commandes")
        }
    }
}

@Composable
private fun DetailError(
    message: String,
    onRetry: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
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
            "Commande indisponible",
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

@Composable
private fun CancelOrderDialog(
    isCancelling: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Annuler la commande") },
        text = {
            Text(
                "Le restaurant n’a pas encore accepté cette commande. " +
                        "Voulez-vous vraiment l’annuler ? Cette action est définitive.",
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                enabled = !isCancelling,
            ) {
                if (isCancelling) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(if (isCancelling) "Annulation…" else "Oui, annuler")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isCancelling,
            ) {
                Text("Conserver")
            }
        },
    )
}