package com.ia.tawsilfood.delivery.ui.active

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ia.tawsilfood.auth.ActiveDeliveryDetail
import com.ia.tawsilfood.auth.DeliveryAddressDetail
import kotlinx.coroutines.delay
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import kotlin.time.Duration.Companion.milliseconds

private const val OPEN_FREE_MAP_STYLE = "https://tiles.openfreemap.org/styles/liberty"
private const val DELIVERY_ZOOM = 15.0
private const val LOCATION_SHARE_INTERVAL_MS = 20_000L

// ---------------------------------------------------------------------------
// Status visual identity (consistent with MyDeliveriesScreen)
// ---------------------------------------------------------------------------

private data class StatusVisual(
    val label: String,
    val color: Color,
    val icon: ImageVector,
)

@Composable
private fun statusVisual(status: String): StatusVisual = when (status) {
    "ASSIGNED" -> StatusVisual(
        label = "Assignée",
        color = Color(0xFFF57C00),           // orange — pending pickup
        icon = Icons.Default.LocalShipping,
    )
    "PICKED_UP" -> StatusVisual(
        label = "En livraison",
        color = Color(0xFF1E88E5),           // blue — in transit
        icon = Icons.Default.LocalShipping,
    )
    "DELIVERED" -> StatusVisual(
        label = "Livrée",
        color = Color(0xFF2E7D32),           // green — done
        icon = Icons.Default.CheckCircle,
    )
    else -> StatusVisual(
        label = status,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        icon = Icons.Default.LocalShipping,
    )
}

// ---------------------------------------------------------------------------
// Screen
// ---------------------------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveDeliveryScreen(
    orderId: String,
    onBack: () -> Unit,
    viewModel: ActiveDeliveryViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val actionError by viewModel.actionError.collectAsState()
    val isActioning by viewModel.isActioning.collectAsState()
    val context = LocalContext.current

    var hasLocationPermission by remember {
        mutableStateOf(hasLocationPermission(context))
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { result ->
        hasLocationPermission = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
    }

    LaunchedEffect(orderId) {
        viewModel.load(orderId)
    }

    val currentStatus = (state as? ActiveDeliveryUiState.Content)?.detail?.status
    val currentShareLocation by rememberUpdatedState(viewModel::shareLocation)

    LaunchedEffect(orderId, currentStatus, hasLocationPermission) {
        if (!hasLocationPermission) return@LaunchedEffect
        if (currentStatus != "ASSIGNED" && currentStatus != "PICKED_UP") return@LaunchedEffect
        while (true) {
            val location = lastKnownLocation(context)
            if (location != null) {
                currentShareLocation(location.latitude, location.longitude)
            }
            delay(LOCATION_SHARE_INTERVAL_MS.milliseconds)
        }
    }

    val content = state as? ActiveDeliveryUiState.Content

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Livraison en cours",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                        content?.let {
                            StatusChip(status = it.detail.status)
                        }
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
                    IconButton(onClick = { viewModel.load(orderId) }) {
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
        bottomBar = {
            if (content != null &&
                (content.detail.status == "ASSIGNED" || content.detail.status == "PICKED_UP")
            ) {
                ActionBottomBar(
                    status = content.detail.status,
                    actionError = actionError,
                    isActioning = isActioning,
                    onAction = {
                        when (content.detail.status) {
                            "ASSIGNED" -> viewModel.markPickedUp { viewModel.load(orderId) }
                            "PICKED_UP" -> viewModel.markDelivered { viewModel.load(orderId) }
                        }
                    },
                )
            }
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            AnimatedContent(
                targetState = state,
                contentKey = { it::class },
                label = "active-delivery-state",
            ) { current ->
                when (current) {
                    ActiveDeliveryUiState.Loading -> LoadingSkeleton()

                    ActiveDeliveryUiState.NotFound -> CenteredState(
                        icon = Icons.Default.Warning,
                        title = "Livraison indisponible",
                        description = "Cette livraison n'est plus disponible.",
                        actionLabel = "Retour",
                        onAction = onBack,
                        isError = false,
                    )

                    is ActiveDeliveryUiState.Error -> CenteredState(
                        icon = Icons.Default.Warning,
                        title = "Erreur de chargement",
                        description = current.message,
                        actionLabel = "Réessayer",
                        onAction = { viewModel.load(orderId) },
                        isError = true,
                    )

                    is ActiveDeliveryUiState.Content -> ActiveDeliveryContent(
                        detail = current.detail,
                        hasLocationPermission = hasLocationPermission,
                        onRequestLocation = {
                            permissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION,
                                ),
                            )
                        },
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
private fun ActiveDeliveryContent(
    detail: ActiveDeliveryDetail,
    hasLocationPermission: Boolean,
    onRequestLocation: () -> Unit,
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Restaurant header
        Row(verticalAlignment = Alignment.CenterVertically) {
            RestaurantAvatar(name = detail.restaurantName)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = detail.restaurantName ?: "Restaurant indisponible",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Livraison #${detail.id.take(8)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Map — primary content, rounded & elevated
        DeliveryMap(
            address = detail.address,
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .clip(RoundedCornerShape(16.dp)),
        )

        // Address card
        detail.address?.let { address ->
            SectionCard(
                icon = Icons.Default.LocationOn,
                title = "Adresse de livraison",
            ) {
                Text(
                    text = listOfNotNull(address.label, address.adresse)
                        .joinToString(" — "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (address.latitude != null && address.longitude != null) {
                    TextButton(
                        onClick = {
                            openInMaps(
                                context = context,
                                latitude = address.latitude!!,
                                longitude = address.longitude!!,
                                label = address.label,
                            )
                        },
                        contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp),
                    ) {
                        Text("Ouvrir dans Maps")
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }

        // Client card
        detail.client?.let { client ->
            val fullName = listOf(client.prenom, client.nom)
                .filter(String::isNotBlank)
                .joinToString(" ")
            SectionCard(
                icon = null,
                title = "Client",
                trailing = {
                    client.telephone?.takeIf { it.isNotBlank() }?.let { phone ->
                        IconButton(
                            onClick = { callNumber(context, phone) },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Phone,
                                contentDescription = "Appeler le client",
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                },
            ) {
                Text(
                    text = fullName.ifBlank { "Client inconnu" },
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                client.telephone?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }
        }

        // Location permission banner
        if (!hasLocationPermission) {
            LocationPermissionBanner(onRequestLocation = onRequestLocation)
        }

        // Delivered success state
        if (detail.status == "DELIVERED") {
            DeliveredSuccessCard()
        }

        Spacer(Modifier.height(4.dp))
    }
}

// ---------------------------------------------------------------------------
// Components
// ---------------------------------------------------------------------------

@Composable
private fun StatusChip(status: String) {
    val visual = statusVisual(status)
    Surface(
        shape = RoundedCornerShape(50),
        color = visual.color.copy(alpha = 0.14f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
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
                text = visual.label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = visual.color,
            )
        }
    }
}

@Composable
private fun SectionCard(
    icon: ImageVector?,
    title: String,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.width(6.dp))
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                trailing?.invoke()
            }
            Spacer(Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
private fun LocationPermissionBanner(onRequestLocation: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.size(24.dp),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Localisation désactivée",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                )
                Text(
                    text = "Partagez votre position pour que le client suive votre progression.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                )
            }
            Spacer(Modifier.width(8.dp))
            TextButton(onClick = onRequestLocation) {
                Text(
                    text = "Autoriser",
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun DeliveredSuccessCard() {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(32.dp),
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = "Livraison terminée",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    text = "Merci pour votre travail.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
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
    val color = palette[displayName.hashCode().let { if (it < 0) -it else it } % palette.size]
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

// ---------------------------------------------------------------------------
// Bottom action bar
// ---------------------------------------------------------------------------

@Composable
private fun ActionBottomBar(
    status: String,
    actionError: String?,
    isActioning: Boolean,
    onAction: () -> Unit,
) {
    val (label, activeLabel) = when (status) {
        "ASSIGNED" -> "Confirmer la récupération" to "Confirmation…"
        "PICKED_UP" -> "Confirmer la livraison" to "Confirmation…"
        else -> return
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp,
        shadowElevation = 8.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            if (actionError != null) {
                InlineError(message = actionError)
                Spacer(Modifier.height(10.dp))
            }
            Button(
                onClick = onAction,
                enabled = !isActioning,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                if (isActioning) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = if (isActioning) activeLabel else label,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun InlineError(message: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Feedback states
// ---------------------------------------------------------------------------

@Composable
private fun LoadingSkeleton() {
    val transition = rememberInfiniteTransition(label = "active-skeleton")
    val alpha by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "active-skeleton-alpha",
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Map skeleton
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha * 0.5f),
                ),
        )
        repeat(2) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SkeletonBar(widthFraction = 0.4f, height = 14, alpha = alpha)
                    Spacer(Modifier.height(12.dp))
                    SkeletonBar(widthFraction = 0.9f, height = 12, alpha = alpha)
                    Spacer(Modifier.height(8.dp))
                    SkeletonBar(widthFraction = 0.6f, height = 12, alpha = alpha)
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
    Box(
        modifier = Modifier
            .fillMaxSize()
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

// ---------------------------------------------------------------------------
// Intents
// ---------------------------------------------------------------------------

private fun openInMaps(
    context: Context,
    latitude: Double,
    longitude: Double,
    label: String?,
) {
    try {
        val query = Uri.encode(label ?: "Destination")
        val uri = "geo:$latitude,$longitude?q=$latitude,$longitude($query)".toUri()
        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
    } catch (_: ActivityNotFoundException) {
        try {
            context.startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    "https://www.google.com/maps?q=$latitude,$longitude".toUri(),
                ),
            )
        } catch (_: Exception) {
            // Nothing we can do — no maps app, no browser.
        }
    }
}

private fun callNumber(context: Context, phone: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_DIAL, "tel:$phone".toUri()))
    } catch (_: ActivityNotFoundException) {
        // No dialer app.
    }
}

// ---------------------------------------------------------------------------
// Permissions & location
// ---------------------------------------------------------------------------

private fun hasLocationPermission(context: Context): Boolean {
    val fine = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION,
    ) == PackageManager.PERMISSION_GRANTED
    val coarse = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_COARSE_LOCATION,
    ) == PackageManager.PERMISSION_GRANTED
    return fine || coarse
}

private fun lastKnownLocation(context: Context): android.location.Location? {
    if (!hasLocationPermission(context)) return null
    return try {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
        providers.mapNotNull { provider ->
            if (manager.isProviderEnabled(provider)) {
                manager.getLastKnownLocation(provider)
            } else {
                null
            }
        }.maxByOrNull { it.time }
    } catch (_: SecurityException) {
        null
    } catch (_: Exception) {
        null
    }
}

// ---------------------------------------------------------------------------
// Map
// ---------------------------------------------------------------------------

@Composable
private fun DeliveryMap(
    address: DeliveryAddressDetail?,
    modifier: Modifier = Modifier,
) {
    val latitude = address?.latitude
    val longitude = address?.longitude
    if (latitude == null || longitude == null) {
        Box(
            modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Carte indisponible",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val mapView = remember(context) {
        MapView(context).also { it.onCreate(null) }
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
            map.setStyle(Style.Builder().fromUri(OPEN_FREE_MAP_STYLE)) {
                map.uiSettings.isLogoEnabled = true
                map.uiSettings.isAttributionEnabled = true
                val target = LatLng(latitude, longitude)
                map.cameraPosition = CameraPosition.Builder()
                    .target(target)
                    .zoom(DELIVERY_ZOOM)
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