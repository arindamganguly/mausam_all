package com.example.utils

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import com.example.data.remote.NominatimApiService
import com.example.data.remote.createDefaultNominatimService
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

data class TrackedLocation(
    val cityName: String,
    val stateName: String,
    val districtName: String,
    val latitude: Double,
    val longitude: Double,
    val isExactGps: Boolean
)

class LocationTracker(
    private val context: Context,
    private val nominatimService: NominatimApiService = createDefaultNominatimService()
) {
    private val fusedClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    fun hasLocationPermission(): Boolean {
        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fineGranted || coarseGranted
    }

    suspend fun getCurrentLocation(): TrackedLocation = withContext(Dispatchers.IO) {
        var rawLocation: Location? = null

        // 1. Try FusedLocationProviderClient if permission granted
        if (hasLocationPermission()) {
            rawLocation = tryGetFusedLocation()
            if (rawLocation == null) {
                rawLocation = tryGetSystemLocationManager()
            }
        }

        if (rawLocation != null) {
            val lat = rawLocation.latitude
            val lon = rawLocation.longitude
            Log.d("LocationTracker", "Acquired GPS location: lat=$lat, lon=$lon")

            // Reverse-geocode with OpenStreetMap Nominatim
            val resolved = reverseGeocode(lat, lon)
            return@withContext resolved.copy(isExactGps = true)
        }

        // 2. Fallback to W3C / Network IP Geolocation tracer
        Log.d("LocationTracker", "GPS unavailable, falling back to IP Geolocation tracer")
        val ipLocation = tryGetIpGeolocation()
        if (ipLocation != null) {
            return@withContext ipLocation
        }

        // 3. Fallback default if all else fails
        TrackedLocation(
            cityName = "Kolkata",
            stateName = "West Bengal",
            districtName = "Kolkata",
            latitude = 22.5726,
            longitude = 88.3639,
            isExactGps = false
        )
    }

    @SuppressLint("MissingPermission")
    private suspend fun tryGetFusedLocation(): Location? {
        return withTimeoutOrNull(5000L) {
            suspendCancellableCoroutine { continuation ->
                try {
                    val cts = CancellationTokenSource()
                    continuation.invokeOnCancellation { cts.cancel() }

                    fusedClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.token)
                        .addOnSuccessListener { loc: Location? ->
                            if (loc != null) {
                                continuation.resume(loc)
                            } else {
                                // Try last known location
                                fusedClient.lastLocation.addOnSuccessListener { lastLoc ->
                                    continuation.resume(lastLoc)
                                }.addOnFailureListener {
                                    continuation.resume(null)
                                }
                            }
                        }
                        .addOnFailureListener {
                            fusedClient.lastLocation.addOnSuccessListener { lastLoc ->
                                continuation.resume(lastLoc)
                            }.addOnFailureListener {
                                continuation.resume(null)
                            }
                        }
                } catch (e: Exception) {
                    Log.e("LocationTracker", "Error accessing FusedLocation", e)
                    continuation.resume(null)
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun tryGetSystemLocationManager(): Location? {
        return try {
            val locationManager =
                context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                    ?: return null

            val providers = locationManager.getProviders(true)
            var bestLoc: Location? = null
            for (provider in providers) {
                val loc = locationManager.getLastKnownLocation(provider) ?: continue
                if (bestLoc == null || loc.accuracy < bestLoc.accuracy) {
                    bestLoc = loc
                }
            }
            bestLoc
        } catch (e: Exception) {
            Log.e("LocationTracker", "Error in LocationManager fallback", e)
            null
        }
    }

    private suspend fun tryGetIpGeolocation(): TrackedLocation? {
        return try {
            val dto = nominatimService.traceIpGeolocation("http://ip-api.com/json/")
            if (dto.status.equals("success", ignoreCase = true) && dto.lat != null && dto.lon != null) {
                TrackedLocation(
                    cityName = dto.city?.ifBlank { "Current Location" } ?: "Current Location",
                    stateName = dto.regionName ?: "India",
                    districtName = dto.city ?: "",
                    latitude = dto.lat,
                    longitude = dto.lon,
                    isExactGps = false
                )
            } else {
                null
            }
        } catch (e: Exception) {
            Log.w("LocationTracker", "Failed to trace IP Geolocation: ${e.message}")
            null
        }
    }

    suspend fun reverseGeocode(lat: Double, lon: Double): TrackedLocation {
        return try {
            val res = nominatimService.reverseGeocode(lat, lon)
            val addr = res.address
            val city = addr?.city
                ?: addr?.town
                ?: addr?.village
                ?: addr?.municipality
                ?: addr?.suburb
                ?: res.name?.ifBlank { "Current Location" }
                ?: "Current Location"
            val state = addr?.state ?: addr?.stateDistrict ?: "India"
            val district = addr?.suburb ?: addr?.neighbourhood ?: addr?.stateDistrict ?: city

            TrackedLocation(
                cityName = city,
                stateName = state,
                districtName = district,
                latitude = lat,
                longitude = lon,
                isExactGps = true
            )
        } catch (e: Exception) {
            Log.w("LocationTracker", "Reverse geocode failed: ${e.message}")
            TrackedLocation(
                cityName = "Current Location",
                stateName = "India",
                districtName = "",
                latitude = lat,
                longitude = lon,
                isExactGps = false
            )
        }
    }
}
