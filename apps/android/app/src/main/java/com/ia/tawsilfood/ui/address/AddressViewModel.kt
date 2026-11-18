package com.ia.tawsilfood.ui.address

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address as AndroidAddress
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Looper
import androidx.annotation.RequiresPermission
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ia.tawsilfood.auth.AddressRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.IOException
import kotlin.coroutines.resume
import kotlin.time.Duration.Companion.milliseconds

data class AddressDraftState(
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val adresse: String = "",
    val label: String = "",
    val isGeocoding: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val saved: Boolean = false,
    val locationMessage: String? = null,
    val recenterRequest: Int = 0,
)

class AddressViewModel(
    private val repository: AddressRepository = AddressRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddressDraftState())
    val uiState: StateFlow<AddressDraftState> = _uiState.asStateFlow()

    private var geocodingJob: Job? = null
    private var locationTimeoutJob: Job? = null
    private var locationListener: LocationListener? = null
    private var activeLocationManager: LocationManager? = null
    private var applicationContext: Context? = null

    fun setApplicationContext(context: Context) {
        applicationContext = context.applicationContext
    }

    fun onLocationSelected(
        latitude: Double,
        longitude: Double,
        force: Boolean = false,
    ) {
        val current = _uiState.value

        // Skip when the location hasn't meaningfully changed (e.g. camera-idle fired
        // right after a programmatic recenter). Preserves manually typed addresses.
        if (!force && (current.latitude != 0.0 || current.longitude != 0.0)) {
            val moved = distanceMeters(
                current.latitude, current.longitude, latitude, longitude,
            )
            if (moved < MIN_GEOCODE_DISTANCE_METERS) {
                if (current.latitude != latitude || current.longitude != longitude) {
                    _uiState.value = current.copy(latitude = latitude, longitude = longitude)
                }
                return
            }
        }

        geocodingJob?.cancel()
        _uiState.value = current.copy(
            latitude = latitude,
            longitude = longitude,
            isGeocoding = true,
            errorMessage = null,
            // NOTE: `adresse` is intentionally left untouched so the previous
            // value stays visible until the new geocode resolves. This removes
            // the "field empties, then fills" flash the user complained about.
        )

        geocodingJob = viewModelScope.launch {
            // Pan: 800ms debounce so the user can keep dragging freely.
            // "Ma position": 150ms — quick but still coalesces double-taps.
            delay((if (force) FORCED_GEOCODE_DELAY_MS else DEBOUNCE_GEOCODE_MS).milliseconds)

            val address = reverseGeocode(latitude, longitude)

            // If the user panned again, a newer job replaced this one — bail.
            // If the user typed, `onAddressChange` cancelled this job already.
            val latest = _uiState.value
            if (latest.latitude != latitude || latest.longitude != longitude) return@launch

            _uiState.value = latest.copy(
                adresse = address.orEmpty(),
                isGeocoding = false,
                errorMessage = if (address == null) {
                    "Adresse introuvable. Vous pouvez la saisir manuellement."
                } else {
                    null
                },
            )
        }
    }

    fun onAddressChange(value: String) {
        // Any manual edit invalidates any in-flight auto-fill.
        geocodingJob?.cancel()
        _uiState.value = _uiState.value.copy(
            adresse = value,
            isGeocoding = false,
            errorMessage = null,
        )
    }

    fun onLabelChange(value: String) {
        _uiState.value = _uiState.value.copy(
            label = value,
            errorMessage = null,
        )
    }

    fun onMapError() {
        _uiState.value = _uiState.value.copy(
            errorMessage = "La carte est momentanément indisponible. " +
                    "Vous pouvez toujours saisir l’adresse manuellement.",
        )
    }

    fun onLocationPermissionDenied() {
        _uiState.value = _uiState.value.copy(
            locationMessage = "Permission de localisation refusée. " +
                    "Vous pouvez déplacer la carte manuellement.",
        )
    }

    @SuppressLint("MissingPermission")
    fun retrieveLocation(context: Context) {
        if (!hasLocationPermission(context)) {
            onLocationPermissionDenied()
            return
        }
        val locationManager =
            context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        if (locationManager == null) {
            _uiState.value = _uiState.value.copy(
                locationMessage = "Localisation indisponible sur cet appareil.",
            )
            return
        }

        try {
            val gpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
            val networkEnabled =
                locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
            if (!gpsEnabled && !networkEnabled) {
                _uiState.value = _uiState.value.copy(
                    locationMessage = "Activez le GPS dans les réglages Android.",
                )
                return
            }

            bestLastKnownLocation(locationManager, gpsEnabled, networkEnabled)
                ?.let { applyLocation(it); return }

            // Clear any previous request so we don't leak a stale listener.
            stopLocationUpdates()

            val provider = if (gpsEnabled) {
                LocationManager.GPS_PROVIDER
            } else {
                LocationManager.NETWORK_PROVIDER
            }
            val listener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    stopLocationUpdates()
                    applyLocation(location)
                }

                // Required on API < 30 to satisfy the interface on some OEMs.
                @Deprecated("Deprecated in API 29")
                override fun onStatusChanged(provider: String?, status: Int, extras: android.os.Bundle?) = Unit
                override fun onProviderEnabled(provider: String) = Unit
                override fun onProviderDisabled(provider: String) = Unit
            }
            locationListener = listener
            activeLocationManager = locationManager
            locationManager.requestLocationUpdates(
                provider,
                0L,
                0f,
                listener,
                Looper.getMainLooper(),
            )
            locationTimeoutJob?.cancel()
            locationTimeoutJob = viewModelScope.launch {
                delay(LOCATION_TIMEOUT_MS.milliseconds)
                stopLocationUpdates()
                _uiState.value = _uiState.value.copy(
                    locationMessage = "Position introuvable. Déplacez la carte ou " +
                            "saisissez l’adresse manuellement.",
                )
            }
        } catch (_: SecurityException) {
            onLocationPermissionDenied()
        } catch (_: Exception) {
            stopLocationUpdates()
            _uiState.value = _uiState.value.copy(
                locationMessage = "Impossible de récupérer votre position.",
            )
        }
    }

    private fun applyLocation(location: Location) {
        _uiState.value = _uiState.value.copy(
            locationMessage = null,
            recenterRequest = _uiState.value.recenterRequest + 1,
        )
        onLocationSelected(location.latitude, location.longitude, force = true)
    }

    private fun stopLocationUpdates() {
        locationTimeoutJob?.cancel()
        locationTimeoutJob = null
        val listener = locationListener
        val manager = activeLocationManager
        if (listener != null && manager != null) {
            try {
                manager.removeUpdates(listener)
            } catch (_: SecurityException) {
                // Permissions revoked between registration and cleanup.
            }
        }
        locationListener = null
        activeLocationManager = null
    }

    fun save() {
        val current = _uiState.value
        if (current.isSaving) return
        val label = current.label.trim()
        val adresse = current.adresse.trim()

        val validationError = when {
            label.isBlank() -> "Veuillez saisir un libellé."
            adresse.isBlank() -> "Veuillez saisir une adresse."
            current.latitude == 0.0 && current.longitude == 0.0 ->
                "Veuillez choisir une position sur la carte."
            !current.latitude.isFinite() || !current.longitude.isFinite() ||
                    current.latitude !in -90.0..90.0 ||
                    current.longitude !in -180.0..180.0 ->
                "Coordonnées invalides. Veuillez repositionner la carte."
            else -> null
        }
        if (validationError != null) {
            _uiState.value = current.copy(errorMessage = validationError)
            return
        }

        _uiState.value = current.copy(isSaving = true, errorMessage = null)
        viewModelScope.launch {
            _uiState.value = try {
                if (!repository.isConfigured) {
                    error("La configuration Supabase est manquante.")
                }
                repository.insert(
                    label = label,
                    adresse = adresse,
                    latitude = current.latitude,
                    longitude = current.longitude,
                )
                _uiState.value.copy(isSaving = false, saved = true)
            } catch (_: Exception) {
                _uiState.value.copy(
                    isSaving = false,
                    errorMessage = "Impossible d’enregistrer l’adresse. " +
                            "Vérifiez votre connexion et réessayez.",
                )
            }
        }
    }

    private suspend fun reverseGeocode(
        latitude: Double,
        longitude: Double,
    ): String? = withTimeoutOrNull(GEOCODE_TIMEOUT_MS.milliseconds) {
        val context = applicationContext ?: return@withTimeoutOrNull null
        if (!Geocoder.isPresent()) return@withTimeoutOrNull null
        val geocoder = Geocoder(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            suspendCancellableCoroutine { continuation ->
                try {
                    geocoder.getFromLocation(
                        latitude,
                        longitude,
                        1,
                        object : Geocoder.GeocodeListener {
                            override fun onGeocode(addresses: MutableList<AndroidAddress>) {
                                if (continuation.isActive) {
                                    continuation.resume(
                                        addresses.firstOrNull()?.getAddressLine(0),
                                    )
                                }
                            }

                            override fun onError(errorMessage: String?) {
                                if (continuation.isActive) continuation.resume(null)
                            }
                        },
                    )
                } catch (_: IllegalArgumentException) {
                    if (continuation.isActive) continuation.resume(null)
                }
            }
        } else {
            withContext(Dispatchers.IO) {
                try {
                    @Suppress("DEPRECATION")
                    geocoder.getFromLocation(latitude, longitude, 1)
                        ?.firstOrNull()
                        ?.getAddressLine(0)
                } catch (_: IOException) {
                    null
                } catch (_: IllegalArgumentException) {
                    null
                }
            }
        }
    }

    @RequiresPermission(allOf = [android.Manifest.permission.ACCESS_FINE_LOCATION, android.Manifest.permission.ACCESS_COARSE_LOCATION])
    private fun bestLastKnownLocation(
        locationManager: LocationManager,
        gpsEnabled: Boolean,
        networkEnabled: Boolean,
    ): Location? {
        val locations = buildList  {
            if (gpsEnabled) {
                locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)?.let(::add)
            }
            if (networkEnabled) {
                locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)?.let(::add)
            }
        }
        if (locations.isEmpty()) return null
        // Prefer the most accurate fix; fall back to the first.
        return locations.minByOrNull { it.accuracy }
    }

    @SuppressLint("EmptySuperCall")
    override fun onCleared() {
        geocodingJob?.cancel()
        stopLocationUpdates()
        super.onCleared()
    }

    private fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context, android.Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context, android.Manifest.permission.ACCESS_COARSE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    companion object {
        private const val DEBOUNCE_GEOCODE_MS = 800L       // was 400L — free-pan feel
        private const val FORCED_GEOCODE_DELAY_MS = 150L   // NEW — "Ma position" only
        private const val GEOCODE_TIMEOUT_MS = 5_000L
        private const val LOCATION_TIMEOUT_MS = 8_000L
        private const val MIN_GEOCODE_DISTANCE_METERS = 2.0f
    }
}

private fun distanceMeters(
    lat1: Double,
    lon1: Double,
    lat2: Double,
    lon2: Double,
): Float {
    val results = FloatArray(1)
    Location.distanceBetween(lat1, lon1, lat2, lon2, results)
    return results[0]
}