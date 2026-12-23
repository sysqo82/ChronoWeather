package com.chronoweather.app.data

import com.chronoweather.app.data.local.WeatherDao
import com.chronoweather.app.data.remote.OpenMeteoApi
import com.chronoweather.app.data.remote.PlaceDto
import com.chronoweather.app.data.remote.ReverseResponse
import com.chronoweather.app.data.remote.areaOrTownName
import android.util.Log
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull

private const val TAG = "PlaceName"
private const val REVERSE_TIMEOUT_MS = 5_000L
private const val NOMINATIM_GAP_MS = 1_000L
private const val AREA_ZOOM = 14
private const val TOWN_ZOOM = 12

class WeatherRepository(
    private val api: OpenMeteoApi,
    private val dao: WeatherDao,
    private val settings: SettingsRepository,
    private val location: LocationProvider,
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

    /**
     * Area or town name via OSM reverse geocoding (see [areaOrTownName]), else the on-device geocoder, else a
     * generic label. The town lookup is only made for areas inside a town.
     */
    private suspend fun placeName(lat: Double, lon: Double): String {
        val area = reverse(lat, lon, AREA_ZOOM)
        val town = if (area?.address?.isPartOfTown() == true) {
            delay(NOMINATIM_GAP_MS) // Nominatim usage policy: max 1 request per second.
            reverse(lat, lon, TOWN_ZOOM)
        } else null
        return areaOrTownName(area, town) ?: location.placeName(lat, lon) ?: "Current location"
    }

    private suspend fun reverse(lat: Double, lon: Double, zoom: Int): ReverseResponse? =
        withTimeoutOrNull(REVERSE_TIMEOUT_MS) {
            runCatching { api.reverse(lat, lon, zoom = zoom) }
                .onFailure { Log.w(TAG, "Nominatim zoom $zoom failed for $lat,$lon", it) }
                .getOrNull()
        }

    suspend fun search(query: String): List<PlaceDto> = api.search(query).results
}
