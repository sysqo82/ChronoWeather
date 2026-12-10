package com.chronoweather.app.data

import com.chronoweather.app.data.local.WeatherDao
import com.chronoweather.app.data.remote.OpenMeteoApi
import com.chronoweather.app.data.remote.PlaceDto
import android.util.Log
import kotlinx.coroutines.withTimeoutOrNull

private const val TAG = "PlaceName"
private const val REVERSE_TIMEOUT_MS = 5_000L

class WeatherRepository(
    private val api: OpenMeteoApi,
    private val dao: WeatherDao,
    private val settings: SettingsRepository,
    private val location: LocationProvider,
    private val placeLog: PlaceLog,
) {
    val meta = dao.observeMeta()
    val hourly = dao.observeHourly()
    val daily = dao.observeDaily()

    /**
     * Fetches the forecast for the saved place, or the device location, falling back to the last
     * synced coordinates. Stores the result in Room.
     */
    suspend fun refresh() {
        val saved = settings.settings.value.place
        val (lat, lon, name) = if (saved != null) {
            Triple(saved.latitude, saved.longitude, saved.name)
        } else {
            val loc = location.currentLocation()
            if (loc != null) {
                Triple(loc.latitude, loc.longitude, placeName(loc.latitude, loc.longitude))
            } else {
                val last = dao.getMeta() ?: error("Location unavailable. Enable location or choose a city in Settings.")
                Triple(last.latitude, last.longitude, last.locationName)
            }
        }
        val mapped = api.forecast(lat, lon).toEntities(name, System.currentTimeMillis())
        dao.replaceAll(mapped.meta, mapped.hourly, mapped.daily)
    }

    /** Town/village via OSM reverse geocoding, else the on-device geocoder, else a generic label. */
    private suspend fun placeName(lat: Double, lon: Double): String {
        val osm = withTimeoutOrNull(REVERSE_TIMEOUT_MS) {
            runCatching { api.reverse(lat, lon) }
                .onFailure { Log.w(TAG, "Nominatim failed for $lat,$lon", it) }
                .getOrNull()
        }
        val chosen = osm?.address?.bestName()
        val fallback = if (chosen == null) location.placeName(lat, lon) else null
        placeLog.append("$lat,$lon display_name=${osm?.displayName} address=${osm?.address} chosen=${chosen ?: "fallback:$fallback"}")
        return chosen ?: fallback ?: "Current location"
    }

    suspend fun search(query: String): List<PlaceDto> = api.search(query).results
}
