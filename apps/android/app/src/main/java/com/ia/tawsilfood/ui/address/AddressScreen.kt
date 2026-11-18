package com.ia.tawsilfood.ui.address

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ia.tawsilfood.auth.brandHeroBrush
import com.ia.tawsilfood.auth.brandHeroContentColor
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.OnMapReadyCallback
import org.maplibre.android.maps.Style

private const val OPEN_FREE_MAP_STYLE =
    "https://tiles.openfreemap.org/styles/liberty"
private const val LOCATION_ZOOM = 15.0

@Composable
fun AddressScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: AddressViewModel = viewModel(),
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { permissions ->
        if (permissions.values.any { it }) {
            viewModel.retrieveLocation(context)
        } else {
            viewModel.onLocationPermissionDenied()
        }
    }

    LaunchedEffect(context) {
        viewModel.setApplicationContext(context)
        if (hasLocationPermission(context)) {
            viewModel.retrieveLocation(context)
        } else {
            locationPermissionLauncher.launch(LOCATION_PERMISSIONS)
        }
    }

    LaunchedEffect(state.saved) {
        if (state.saved) onSaved()
    }

    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        AddressHeader(
            adresse = state.adresse,
            isGeocoding = state.isGeocoding,
            onBack = onBack,
        )
        AddressMap(
            latitude = state.latitude,
            longitude = state.longitude,
            recenterRequest = state.recenterRequest,
            onLocationSelected = viewModel::onLocationSelected,
            onMapError = viewModel::onMapError,
            onMyLocation = {
                if (hasLocationPermission(context)) {
                    viewModel.retrieveLocation(context)
                } else {
                    locationPermissionLauncher.launch(LOCATION_PERMISSIONS)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        )
        AddressFormCard(
            state = state,
            onAddressChange = viewModel::onAddressChange,
            onLabelChange = viewModel::onLabelChange,
            onSave = viewModel::save,
        )
    }
}

// ---------- Header ----------

@Composable
private fun AddressHeader(
    adresse: String,
    isGeocoding: Boolean,
    onBack: () -> Unit,
) {
    val heroContent = brandHeroContentColor()
    val hasAddress = adresse.isNotBlank()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(brandHeroBrush())
            .statusBarsPadding()
            .height(72.dp)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Translucent circular back button — matches CartScreen.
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
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Retour",
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                "Adresse de livraison",
                style = MaterialTheme.typography.titleLarge,
                color = heroContent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            val subtitle = when {
                isGeocoding -> "Recherche de l’adresse…"
                hasAddress -> adresse
                else -> "Choisissez un point sur la carte"
            }
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = heroContent.copy(alpha = 0.82f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

// ---------- Map ----------

@Composable
private fun AddressMap(
    latitude: Double,
    longitude: Double,
    recenterRequest: Int,
    onLocationSelected: (Double, Double) -> Unit,
    onMapError: () -> Unit,
    onMyLocation: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnLocationSelected by rememberUpdatedState(onLocationSelected)
    val currentOnMapError by rememberUpdatedState(onMapError)

    val mapLibreMap = remember { mutableStateOf<MapLibreMap?>(null) }
    var mapReady by remember { mutableStateOf(false) }
    val latestLatitude by rememberUpdatedState(latitude)
    val latestLongitude by rememberUpdatedState(longitude)

    val mapView = remember(context) {
        MapView(context).also { it.onCreate(null) }
    }

    DisposableEffect(mapView, lifecycleOwner) {
        val renderErrorListener = MapView.OnRenderErrorListener {
            currentOnMapError()
        }
        val lifecycleObserver = object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) = mapView.onStart()
            override fun onResume(owner: LifecycleOwner) = mapView.onResume()
            override fun onPause(owner: LifecycleOwner) = mapView.onPause()
            override fun onStop(owner: LifecycleOwner) = mapView.onStop()
        }
        lifecycleOwner.lifecycle.addObserver(lifecycleObserver)
        mapView.addOnRenderErrorListener(renderErrorListener)

        var map: MapLibreMap? = null
        var cameraIdleListener: MapLibreMap.OnCameraIdleListener? = null
        var mapClickListener: MapLibreMap.OnMapClickListener? = null

        mapView.getMapAsync(object : OnMapReadyCallback {
            override fun onMapReady(readyMap: MapLibreMap) {
                map = readyMap
                mapLibreMap.value = readyMap
                val styleBuilder = Style.Builder().fromUri(OPEN_FREE_MAP_STYLE)
                readyMap.setStyle(styleBuilder) {
                    readyMap.uiSettings.isLogoEnabled = true
                    readyMap.uiSettings.isAttributionEnabled = true
                    val lat = latestLatitude
                    val lon = latestLongitude
                    val hasInitial = lat != 0.0 || lon != 0.0
                    val initialTarget = if (hasInitial) LatLng(lat, lon) else LatLng(0.0, 0.0)
                    readyMap.cameraPosition = CameraPosition.Builder()
                        .target(initialTarget)
                        .zoom(if (hasInitial) LOCATION_ZOOM else 2.0)
                        .build()

                    cameraIdleListener = MapLibreMap.OnCameraIdleListener {
                        val target = readyMap.cameraPosition.target ?: return@OnCameraIdleListener
                        if (target.latitude == 0.0 && target.longitude == 0.0) {
                            return@OnCameraIdleListener
                        }
                        currentOnLocationSelected(target.latitude, target.longitude)
                    }.also(readyMap::addOnCameraIdleListener)

                    mapClickListener = MapLibreMap.OnMapClickListener { point ->
                        readyMap.animateCamera(CameraUpdateFactory.newLatLng(point))
                        true
                    }.also(readyMap::addOnMapClickListener)

                    mapReady = true
                }
            }
        })

        onDispose {
            mapReady = false
            lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
            mapView.removeOnRenderErrorListener(renderErrorListener)
            map?.let { currentMap ->
                cameraIdleListener?.let(currentMap::removeOnCameraIdleListener)
                mapClickListener?.let(currentMap::removeOnMapClickListener)
            }
            mapView.onDestroy()
        }
    }

    LaunchedEffect(recenterRequest) {
        if (recenterRequest > 0) {
            mapLibreMap.value?.animateCamera(
                CameraUpdateFactory.newLatLngZoom(
                    LatLng(latitude, longitude),
                    LOCATION_ZOOM,
                ),
            )
        }
    }

    Box(modifier = modifier) {
        AndroidView(
            factory = { mapView },
            modifier = Modifier.fillMaxSize(),
            update = {},
        )

        // Branded centre pin — uses the brand orange and reads as "selected position".
        if (mapReady) {
            Icon(
                imageVector = Icons.Filled.LocationOn,
                contentDescription = "Position sélectionnée",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = (-22).dp)
                    .size(48.dp),
            )
        }

        // Loading pill while the map is still initialising.
        if (!mapReady) {
            Surface(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 4.dp,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator(
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp),
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        "Chargement de la carte…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = onMyLocation,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.MyLocation,
                contentDescription = "Ma position",
            )
        }
    }
}

// ---------- Form ----------

@Composable
private fun AddressFormCard(
    state: AddressDraftState,
    onAddressChange: (String) -> Unit,
    onLabelChange: (String) -> Unit,
    onSave: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 12.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 10.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Decorative drag handle.
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(36.dp)
                    .height(4.dp)
                    .background(
                        color = MaterialTheme.colorScheme.outlineVariant,
                        shape = RoundedCornerShape(2.dp),
                    ),
            )
            Spacer(Modifier.height(2.dp))

            Text(
                text = "Position de livraison",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "Déplacez la carte pour ajuster le repère.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (state.isGeocoding) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CircularProgressIndicator(
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp),
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "Recherche de l’adresse…",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            state.errorMessage?.let { message ->
                InfoBanner(
                    icon = { Icon(Icons.Outlined.ErrorOutline, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    text = message,
                    container = MaterialTheme.colorScheme.errorContainer,
                    content = MaterialTheme.colorScheme.onErrorContainer,
                )
            }

            state.locationMessage?.let { message ->
                InfoBanner(
                    icon = { Icon(Icons.Filled.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    text = message,
                    container = MaterialTheme.colorScheme.surfaceContainerHigh,
                    content = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            OutlinedTextField(
                value = state.adresse,
                onValueChange = onAddressChange,
                label = { Text("Adresse") },
                placeholder = { Text("Saisissez ou déplacez le repère") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 4,
                leadingIcon = {
                    Icon(Icons.Outlined.Place, contentDescription = null)
                },
                isError = state.errorMessage != null && state.adresse.isBlank(),
                shape = MaterialTheme.shapes.small,
            )

            OutlinedTextField(
                value = state.label,
                onValueChange = onLabelChange,
                label = { Text("Libellé") },
                placeholder = { Text("Maison, travail…") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                leadingIcon = {
                    Icon(Icons.Outlined.BookmarkBorder, contentDescription = null)
                },
                isError = state.errorMessage != null && state.label.isBlank(),
                shape = MaterialTheme.shapes.small,
            )

            // Coordinates pill — brand-tinted, not a stray line of small text.
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Coordonnées",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = "%.6f, %.6f".format(state.latitude, state.longitude),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            Button(
                onClick = onSave,
                enabled = !state.isSaving &&
                        state.adresse.isNotBlank() &&
                        state.label.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = MaterialTheme.shapes.small,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp),
                        color = LocalContentColor.current,
                    )
                } else {
                    Text(
                        text = "Enregistrer l’adresse",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoBanner(
    icon: @Composable () -> Unit,
    text: String,
    container: androidx.compose.ui.graphics.Color,
    content: androidx.compose.ui.graphics.Color,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        color = container,
        contentColor = content,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            icon()
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

// ---------- Helpers ----------

private val LOCATION_PERMISSIONS = arrayOf(
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION,
)

private fun hasLocationPermission(context: Context): Boolean {
    val fine = ContextCompat.checkSelfPermission(
        context, Manifest.permission.ACCESS_FINE_LOCATION,
    ) == PackageManager.PERMISSION_GRANTED
    val coarse = ContextCompat.checkSelfPermission(
        context, Manifest.permission.ACCESS_COARSE_LOCATION,
    ) == PackageManager.PERMISSION_GRANTED
    return fine || coarse
}