package com.example.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

private const val TAG = "LocationHelper"

object LocationHelper {

    fun hasCoarseLocationPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Resolves an approximate city/neighborhood label only—never exposes exact lat/lng coordinates.
     */
    @SuppressLint("MissingPermission")
    suspend fun resolveApproximateArea(context: Context): String = withContext(Dispatchers.IO) {
        if (!hasCoarseLocationPermission(context)) {
            return@withContext "Approximate area unavailable"
        }
        try {
            val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                ?: return@withContext "Nearby Area"

            val providers = listOf(
                LocationManager.NETWORK_PROVIDER,
                LocationManager.PASSIVE_PROVIDER,
                LocationManager.GPS_PROVIDER
            )
            var bestLocation: Location? = null
            for (provider in providers) {
                if (runCatching { locationManager.isProviderEnabled(provider) }.getOrDefault(false)) {
                    val loc = runCatching { locationManager.getLastKnownLocation(provider) }.getOrNull()
                    if (loc != null && (bestLocation == null || loc.accuracy < bestLocation.accuracy)) {
                        bestLocation = loc
                    }
                }
            }

            if (bestLocation != null && Geocoder.isPresent()) {
                val geocoder = Geocoder(context, Locale.getDefault())
                @Suppress("DEPRECATION")
                val addresses = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    runCatching {
                        geocoder.getFromLocation(bestLocation.latitude, bestLocation.longitude, 1)
                    }.getOrNull()
                } else {
                    runCatching {
                        geocoder.getFromLocation(bestLocation.latitude, bestLocation.longitude, 1)
                    }.getOrNull()
                }
                val first = addresses?.firstOrNull()
                val label = listOfNotNull(first?.subLocality, first?.locality)
                    .distinct()
                    .joinToString(", ")
                    .ifBlank { first?.adminArea.orEmpty() }
                if (label.isNotBlank()) {
                    return@withContext label
                }
            }
            "Your Local Area (Approx.)"
        } catch (e: Exception) {
            Log.w(TAG, "Unable to resolve approximate area label", e)
            "Your Local Area (Approx.)"
        }
    }
}
