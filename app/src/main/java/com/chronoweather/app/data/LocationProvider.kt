package com.chronoweather.app.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import androidx.core.content.ContextCompat
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.Task
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

private const val MAX_LOCATION_AGE_MS = 10 * 60 * 1000L
private const val LOCATION_TIMEOUT_MS = 5_000L
private const val GEOCODE_TIMEOUT_MS = 5_000L

/** First non-null value across [items], trying each field in order (all items for field 1, then field 2, …). */
internal fun <T> firstField(items: List<T>, vararg fields: (T) -> String?): String? =
    fields.firstNotNullOfOrNull { field -> items.firstNotNullOfOrNull(field) }

class LocationProvider(private val context: Context) {
    private val client = LocationServices.getFusedLocationProviderClient(context)
    private val io = CoroutineScope(Dispatchers.IO)

    fun hasPermission(): Boolean = listOf(
        Manifest.permission.ACCESS_COARSE_LOCATION,
        Manifest.permission.ACCESS_FINE_LOCATION,
    ).any { ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED }

    /**
     * Current device location: a cached fix up to 10 min old is returned instantly, otherwise a fresh
     * fix is awaited for at most 5 s. Falls back to the last known location; null if unavailable.
     */
    @SuppressLint("MissingPermission")
    suspend fun currentLocation(): Location? {
        if (!hasPermission()) return null
        val request = CurrentLocationRequest.Builder()
            .setPriority(Priority.PRIORITY_BALANCED_POWER_ACCURACY)
            .setMaxUpdateAgeMillis(MAX_LOCATION_AGE_MS)
            .setDurationMillis(LOCATION_TIMEOUT_MS)
            .build()
        return runCatching { client.getCurrentLocation(request, null).await() }.getOrNull()
            ?: runCatching { client.lastLocation.await() }.getOrNull()
    }

    /** Most specific place name (town, then village/district, then county, then region); null after 5 s. */
    @Suppress("DEPRECATION")
    suspend fun placeName(lat: Double, lon: Double): String? = withTimeoutOrNull(GEOCODE_TIMEOUT_MS) {
        // Geocoder blocks and ignores cancellation, so run it detached and stop waiting on timeout.
        io.async {
            runCatching {
                val addresses = Geocoder(context).getFromLocation(lat, lon, 5).orEmpty()
                firstField(addresses, Address::getLocality, Address::getSubLocality, Address::getSubAdminArea, Address::getAdminArea)
            }.getOrNull()
        }.await()
    }

    private suspend fun <T> Task<T>.await(): T? = suspendCancellableCoroutine { cont ->
        addOnSuccessListener { cont.resume(it) }
        addOnFailureListener { cont.resume(null) }
        addOnCanceledListener { cont.resume(null) }
    }
}
