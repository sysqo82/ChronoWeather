package com.chronoweather.app.data

import com.chronoweather.app.data.local.WeatherDao
import com.chronoweather.app.data.remote.OpenMeteoApi
import com.chronoweather.app.data.remote.PlaceDto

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
                Triple(loc.latitude, loc.longitude, location.placeName(loc.latitude, loc.longitude) ?: "Current location")
            } else {
                val last = dao.getMeta() ?: error("Location unavailable. Enable location or choose a city in Settings.")
                Triple(last.latitude, last.longitude, last.locationName)
            }
        }
        val mapped = api.forecast(lat, lon).toEntities(name, System.currentTimeMillis())
        dao.replaceAll(mapped.meta, mapped.hourly, mapped.daily)
    }

    suspend fun search(query: String): List<PlaceDto> = api.search(query).results
}
