package com.ia.tawsilfood.ui.orders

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ia.tawsilfood.auth.OrderDetail
import com.ia.tawsilfood.auth.OrderItemDetail
import com.ia.tawsilfood.auth.OrderAddressDetail
import com.ia.tawsilfood.auth.brandHeroBrush
import com.ia.tawsilfood.auth.brandHeroContentColor
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.OnMapReadyCallback
import org.maplibre.android.maps.Style

private const val OPEN_FREE_MAP_STYLE = "https://tiles.openfreemap.org/styles/liberty"
private const val TRACKING_ZOOM = 14.0

/**
 * C-11 order tracking: status and progression, detail, rejection reason and
 * cancellation while the order is still `CREATED`.
 *
 * The live map, Realtime subscription and driver position belong to Day 8 and
 * are intentionally absent.
 */
@Composable
fun OrderDetailScreen(
    orderId: String,
    onBack: () -> Unit,
    viewModel: OrderDetailViewModel = viewModel(),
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        DetailHeader(
            restaurantName = state.order?.restaurantName,
            onBack = onBack,
        )

        Surface(
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
            ) {
                val order = state.order
                when {
                    order != null -> OrderDetailContent(
                        order = order,
                        canCancel = state.canCancel,
                        cancellationError = state.cancellationError,
                        onCancel = viewModel::requestCancel,
                    )

                    state.notFound -> OrderNotFound(onBack = onBack)

                    state.isLoading -> Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(28.dp))
                    }

                    else -> DetailError(
                        message = state.errorMessage
                            ?: "Impossible de charger cette commande. Réessayez.",
                        onRetry = viewModel::reload,
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailHeader(
    restaurantName: String?,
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
            color = Color.White.copy(alpha = 0.18f),
            contentColor = heroContent,
            modifier = Modifier.size(44.dp),
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Retour",
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                "Suivi de commande",
                style = MaterialTheme.typography.titleLarge,
                color = heroContent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                restaurantName?.takeIf { it.isNotBlank() } ?: "Commande",
                style = MaterialTheme.typography.bodySmall,
                color = heroContent.copy(alpha = 0.82f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Surface(
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.16f),
            contentColor = heroContent,
            modifier = Modifier.size(38.dp),
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ReceiptLong,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun OrderDetailContent(
    order: OrderDetail,
    canCancel: Boolean,
    cancellationError: String?,
    onCancel: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 20.dp,
            bottom = 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "status") {
            StatusSection(order.status)
        }

        if (order.status == "REJECTED") {
            item(key = "rejection") {
                RejectionSection(order.rejectionReason)
            }
        }

        val trackingAvailable = (order.status == "ASSIGNED" || order.status == "PICKED_UP") &&
            (order.driverLatitude != null || order.address?.latitude != null)
        if (trackingAvailable) {
            item(key = "tracking") {
                TrackingSection(order)
            }
        }

        item(key = "restaurant") {
            RestaurantSection(order)
        }

        item(key = "address") {
            AddressSection(order.address)
        }

        item(key = "items") {
            SectionTitle("Détail de la commande")
            Spacer(Modifier.height(8.dp))
            ItemsSection(order.items)
        }

        item(key = "totals") {
            TotalsSection(order)
        }

        if (canCancel) {
            item(key = "cancel") {
                CancelSection(onCancel = onCancel)
            }
        }

        if (cancellationError != null) {
            item(key = "cancellation-error") {
                ErrorBanner(cancellationError)
            }
        }
    }
}

@Composable
private fun StatusSection(status: String) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = MaterialTheme.shapes.large,
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineVariant),
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            StatusBadge(status)
            Spacer(Modifier.height(14.dp))

            when (status) {
                "REJECTED" -> Text(
                    "Le restaurant a refusé cette commande.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )

                "CANCELLED" -> Text(
                    "Cette commande a été annulée.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )

                else -> StatusProgress(status)
            }
        }
    }
}

@Composable
private fun StatusProgress(status: String) {
    val colors = MaterialTheme.colorScheme
    val steps = orderProgressSteps(status)
    val currentIndex = orderProgressIndex(status)

    Column {
        steps.forEachIndexed { index, step ->
            val reached = index <= currentIndex
            val isCurrent = index == currentIndex
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (reached) {
                        Icons.Filled.CheckCircle
                    } else {
                        Icons.Outlined.RadioButtonUnchecked
                    },
                    contentDescription = null,
                    tint = if (reached) colors.primary else colors.outlineVariant,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    orderStatusLabel(step),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isCurrent) {
                        colors.onSurface
                    } else {
                        colors.onSurfaceVariant
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (index < steps.lastIndex) {
                Box(
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .width(2.dp)
                        .height(14.dp)
                        .background(
                            if (index < currentIndex) {
                                colors.primary
                            } else {
                                colors.outlineVariant
                            },
                        ),
                )
            }
        }
    }
}

@Composable
private fun RejectionSection(reason: String?) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = MaterialTheme.shapes.large,
        color = colors.errorContainer,
        contentColor = colors.onErrorContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Motif du refus",
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                reason?.takeIf { it.isNotBlank() }
                    ?: "Le restaurant n’a pas communiqué de motif.",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun RestaurantSection(order: OrderDetail) {
    val colors = MaterialTheme.colorScheme
    val restaurantName = order.restaurantName?.takeIf { it.isNotBlank() }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineVariant),
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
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
                    imageVector = Icons.Outlined.Restaurant,
                    contentDescription = null,
                    tint = colors.onPrimaryContainer,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    restaurantName ?: "Restaurant indisponible",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (restaurantName == null) {
                        colors.onSurfaceVariant
                    } else {
                        colors.onSurface
                    },
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    formatOrderDate(order.createdAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun AddressSection(address: OrderAddressDetail?) {
    val colors = MaterialTheme.colorScheme
    SectionTitle("Adresse de livraison")
    Spacer(Modifier.height(8.dp))
    Surface(
        shape = MaterialTheme.shapes.large,
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineVariant),
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = Icons.Filled.LocationOn,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    address?.label?.takeIf { it.isNotBlank() }
                        ?: "Adresse indisponible",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                )
                if (address != null) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        address.adresse,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun TrackingSection(order: OrderDetail) {
    val colors = MaterialTheme.colorScheme
    val driverLatitude = order.driverLatitude
    val driverLongitude = order.driverLongitude
    val hasDriver = driverLatitude != null && driverLongitude != null
    val addressLatitude = order.address?.latitude
    val addressLongitude = order.address?.longitude

    SectionTitle("Suivi en direct")
    Spacer(Modifier.height(8.dp))
    Surface(
        shape = MaterialTheme.shapes.large,
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineVariant),
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            TrackingMap(
                driverLatitude = if (hasDriver) driverLatitude else null,
                driverLongitude = if (hasDriver) driverLongitude else null,
                addressLatitude = addressLatitude,
                addressLongitude = addressLongitude,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
            )
            Column(modifier = Modifier.padding(16.dp)) {
                if (hasDriver) {
                    Text(
                        "Le livreur est en route.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurface,
                    )
                    order.driverLocationUpdatedAt?.let {
                        Text(
                            "Dernière position : ${formatOrderDate(it)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }
                } else {
                    Text(
                        "La position du livreur sera disponible pendant la livraison.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun TrackingMap(
    driverLatitude: Double?,
    driverLongitude: Double?,
    addressLatitude: Double?,
    addressLongitude: Double?,
    modifier: Modifier = Modifier,
) {
    val targetLatitude = driverLatitude ?: addressLatitude
    val targetLongitude = driverLongitude ?: addressLongitude

    if (targetLatitude == null || targetLongitude == null) {
        Box(
            modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                "Carte indisponible",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var mapRef by remember { mutableStateOf<MapLibreMap?>(null) }
    val mapView = remember(context) {
        MapView(context).also { it.onCreate(null) }
    }

    LaunchedEffect(targetLatitude, targetLongitude, mapRef) {
        mapRef?.animateCamera(
            CameraUpdateFactory.newLatLngZoom(
                LatLng(targetLatitude, targetLongitude),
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

        mapView.getMapAsync(OnMapReadyCallback { map ->
            mapRef = map
            map.setStyle(Style.Builder().fromUri(OPEN_FREE_MAP_STYLE)) {
                map.uiSettings.isLogoEnabled = true
                map.uiSettings.isAttributionEnabled = true
                map.cameraPosition = CameraPosition.Builder()
                    .target(LatLng(targetLatitude, targetLongitude))
                    .zoom(TRACKING_ZOOM)
                    .build()
            }
        })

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

@Composable
private fun ItemsSection(items: List<OrderItemDetail>) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = MaterialTheme.shapes.large,
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineVariant),
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        if (items.isEmpty()) {
            Text(
                "Aucun article disponible.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(16.dp),
            )
        } else {
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                items.forEachIndexed { index, item ->
                    OrderItemRow(item)
                    if (index < items.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = colors.outlineVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderItemRow(item: OrderItemDetail) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                item.name?.takeIf { it.isNotBlank() } ?: "Plat indisponible",
                style = MaterialTheme.typography.bodyLarge,
                color = if (item.name.isNullOrBlank()) {
                    colors.onSurfaceVariant
                } else {
                    colors.onSurface
                },
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                "${item.quantity} × ${formatOrderTotal(item.unitPrice)}",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(
            formatOrderTotal(item.lineTotal),
            style = MaterialTheme.typography.titleSmall,
            color = colors.onSurface,
            maxLines = 1,
        )
    }
}

@Composable
private fun TotalsSection(order: OrderDetail) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = MaterialTheme.shapes.large,
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineVariant),
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            TotalRow("Sous-total", order.subtotal)
            Spacer(Modifier.height(6.dp))
            TotalRow("Frais de livraison", order.deliveryFee)
            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = colors.outlineVariant)
            Spacer(Modifier.height(10.dp))
            TotalRow(
                label = "Total",
                amount = order.totalPrice,
                emphasized = true,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Paiement à la livraison",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun TotalRow(
    label: String,
    amount: Double,
    emphasized: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label,
            style = if (emphasized) {
                MaterialTheme.typography.titleMedium
            } else {
                MaterialTheme.typography.bodyMedium
            },
            color = if (emphasized) colors.onSurface else colors.onSurfaceVariant,
        )
        Text(
            formatOrderTotal(amount),
            style = if (emphasized) {
                MaterialTheme.typography.titleMedium
            } else {
                MaterialTheme.typography.bodyMedium
            },
            color = colors.onSurface,
            maxLines = 1,
        )
    }
}

@Composable
private fun CancelSection(onCancel: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column {
        OutlinedButton(
            onClick = onCancel,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(1.dp, colors.error),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = colors.error,
            ),
        ) {
            Icon(
                imageVector = Icons.Outlined.Cancel,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text("Annuler la commande")
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "L’annulation n’est possible que tant que le restaurant " +
                    "n’a pas accepté la commande.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun ErrorBanner(message: String) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = colors.errorContainer,
        contentColor = colors.onErrorContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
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
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
    )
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
