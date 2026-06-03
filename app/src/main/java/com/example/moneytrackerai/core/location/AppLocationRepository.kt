package com.example.moneytrackerai.core.location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@Singleton
class AppLocationRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val locationManager: LocationManager? =
        context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager

    private val _locationState = MutableStateFlow(defaultState(permissionGranted = hasLocationPermission()))
    val locationState: StateFlow<AppLocationState> = _locationState.asStateFlow()

    fun refreshFromPermissionState() {
        updateForPermission(granted = hasLocationPermission())
    }

    fun updateForPermission(granted: Boolean) {
        if (!granted) {
            _locationState.value = defaultState(permissionGranted = false)
            return
        }

        val currentLocation = bestLastKnownLocation()
        _locationState.value = if (currentLocation != null) {
            AppLocationState(
                latitude = currentLocation.latitude,
                longitude = currentLocation.longitude,
                source = AppLocationSource.Device,
                permissionGranted = true,
            )
        } else {
            defaultState(permissionGranted = true)
        }
    }

    fun markPermissionDenied() {
        _locationState.update { defaultState(permissionGranted = false) }
    }

    private fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
        return fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED
    }

    private fun bestLastKnownLocation(): Location? {
        if (!hasLocationPermission()) return null
        val manager = locationManager ?: return null
        return runCatching {
            manager.getProviders(true)
                .mapNotNull { provider -> runCatching { manager.getLastKnownLocation(provider) }.getOrNull() }
                .maxWithOrNull(compareBy<Location> { it.time }.thenBy { it.accuracy })
        }.getOrNull()
    }

    private fun defaultState(permissionGranted: Boolean): AppLocationState {
        return AppLocationState(
            latitude = DefaultDaNangLatitude,
            longitude = DefaultDaNangLongitude,
            source = AppLocationSource.DefaultDaNang,
            permissionGranted = permissionGranted,
        )
    }

    private companion object {
        const val DefaultDaNangLatitude = 16.0471
        const val DefaultDaNangLongitude = 108.2068
    }
}

data class AppLocationState(
    val latitude: Double,
    val longitude: Double,
    val source: AppLocationSource,
    val permissionGranted: Boolean,
)

enum class AppLocationSource {
    Device,
    DefaultDaNang,
}
