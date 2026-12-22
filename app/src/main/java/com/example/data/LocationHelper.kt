package com.example.data

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Looper
import com.example.model.LocationSource
import com.example.model.SavedLocation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import java.util.TimeZone
import kotlin.coroutines.resume

sealed class GpsFetchResult {
    data class Success(val location: SavedLocation) : GpsFetchResult()
    data object ProviderDisabled : GpsFetchResult()
    data object Unavailable : GpsFetchResult()
}

/**
 * Pure Android LocationManager helper that works on both smartphones and Android TV boxes
 * without requiring Google Play Services.
 */
object LocationHelper {

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentLocation(context: Context): GpsFetchResult {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return GpsFetchResult.Unavailable

        val gpsEnabled = runCatching { manager.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)
        val networkEnabled = runCatching { manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)

        if (!gpsEnabled && !networkEnabled) {
            // Still check cached last known location if available
            val cached = getBestLastKnownLocation(manager)
            return if (cached != null) {
                GpsFetchResult.Success(toSavedLocation(context, cached))
            } else {
                GpsFetchResult.ProviderDisabled
            }
        }

        val provider = if (networkEnabled) LocationManager.NETWORK_PROVIDER else LocationManager.GPS_PROVIDER
        val freshLocation = withTimeoutOrNull(12_000L) {
            requestSingleFix(context, manager, provider)
        } ?: getBestLastKnownLocation(manager)

        return if (freshLocation != null) {
            GpsFetchResult.Success(toSavedLocation(context, freshLocation))
        } else {
            GpsFetchResult.Unavailable
        }
    }

    @SuppressLint("MissingPermission")
    private fun getBestLastKnownLocation(manager: LocationManager): Location? {
        val providers = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        )
        return providers.mapNotNull { provider ->
            runCatching { manager.getLastKnownLocation(provider) }.getOrNull()
        }.maxByOrNull { it.time }
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestSingleFix(
        context: Context,
        manager: LocationManager,
        provider: String
    ): Location? = suspendCancellableCoroutine { cont ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val signal = CancellationSignal()
            cont.invokeOnCancellation { signal.cancel() }
            runCatching {
                manager.getCurrentLocation(
                    provider,
                    signal,
                    androidx.core.content.ContextCompat.getMainExecutor(context)
                ) { loc ->
                    if (cont.isActive) cont.resume(loc)
                }
            }.onFailure {
                if (cont.isActive) cont.resume(null)
            }
        } else {
            val listener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    runCatching { manager.removeUpdates(this) }
                    if (cont.isActive) cont.resume(location)
                }

                @Deprecated("Deprecated in Java")
                override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
                override fun onProviderEnabled(provider: String) = Unit
                override fun onProviderDisabled(provider: String) = Unit
            }
            cont.invokeOnCancellation { runCatching { manager.removeUpdates(listener) } }
            runCatching {
                @Suppress("DEPRECATION")
                manager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
            }.onFailure {
                if (cont.isActive) cont.resume(null)
            }
        }
    }

    private suspend fun toSavedLocation(context: Context, location: Location): SavedLocation =
        withContext(Dispatchers.IO) {
            var cityName = "موقعي الحالي"
            var countryName = ""

            if (Geocoder.isPresent()) {
                runCatching {
                    val geocoder = Geocoder(context, Locale("ar"))
                    @Suppress("DEPRECATION")
                    val results = geocoder.getFromLocation(location.latitude, location.longitude, 1)
                    val address = results?.firstOrNull()
                    if (address != null) {
                        cityName = address.locality
                            ?: address.subAdminArea
                            ?: address.adminArea
                            ?: cityName
                        countryName = address.countryName.orEmpty()
                    }
                }
            }

            SavedLocation(
                name = cityName,
                country = countryName,
                latitude = location.latitude,
                longitude = location.longitude,
                elevationMeters = if (location.hasAltitude()) location.altitude.coerceAtLeast(0.0) else 0.0,
                timeZoneId = TimeZone.getDefault().id,
                source = LocationSource.GPS
            )
        }
}
