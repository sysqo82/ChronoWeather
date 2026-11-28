package com.chronoweather.app.data

import android.content.Context
import com.chronoweather.app.domain.RefreshInterval
import com.chronoweather.app.domain.UnitSystem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SavedPlace(val name: String, val latitude: Double, val longitude: Double)

data class Settings(
    val units: UnitSystem = UnitSystem.METRIC,
    val refreshInterval: RefreshInterval = RefreshInterval.H1,
    /** null = use device location. */
    val place: SavedPlace? = null,
)

class SettingsRepository(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
    private val _settings = MutableStateFlow(read())
    val settings: StateFlow<Settings> = _settings.asStateFlow()

    private fun read(): Settings {
        val name = prefs.getString(KEY_PLACE_NAME, null)
        return Settings(
            units = enumOrDefault(prefs.getString(KEY_UNITS, null), UnitSystem.METRIC),
            refreshInterval = enumOrDefault(prefs.getString(KEY_INTERVAL, null), RefreshInterval.H1),
            place = name?.let {
                SavedPlace(
                    it,
                    prefs.getFloat(KEY_PLACE_LAT, 0f).toDouble(),
                    prefs.getFloat(KEY_PLACE_LON, 0f).toDouble(),
                )
            },
        )
    }

    fun setUnits(units: UnitSystem) {
        prefs.edit().putString(KEY_UNITS, units.name).apply()
        _settings.value = read()
    }

    fun setRefreshInterval(interval: RefreshInterval) {
        prefs.edit().putString(KEY_INTERVAL, interval.name).apply()
        _settings.value = read()
    }

    fun setPlace(place: SavedPlace?) {
        prefs.edit().apply {
            if (place == null) {
                remove(KEY_PLACE_NAME); remove(KEY_PLACE_LAT); remove(KEY_PLACE_LON)
            } else {
                putString(KEY_PLACE_NAME, place.name)
                putFloat(KEY_PLACE_LAT, place.latitude.toFloat())
                putFloat(KEY_PLACE_LON, place.longitude.toFloat())
            }
        }.apply()
        _settings.value = read()
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(value: String?, default: T): T =
        enumValues<T>().firstOrNull { it.name == value } ?: default

    private companion object {
        const val KEY_UNITS = "units"
        const val KEY_INTERVAL = "refresh_interval"
        const val KEY_PLACE_NAME = "place_name"
        const val KEY_PLACE_LAT = "place_lat"
        const val KEY_PLACE_LON = "place_lon"
    }
}
