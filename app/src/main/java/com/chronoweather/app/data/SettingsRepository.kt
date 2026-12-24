package com.chronoweather.app.data

import android.content.Context
import com.chronoweather.app.domain.RefreshInterval
import com.chronoweather.app.domain.UnitSystem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class SavedPlace(val name: String, val latitude: Double, val longitude: Double)

internal fun encodePlaces(places: List<SavedPlace>): String = Json.encodeToString(places)

internal fun decodePlaces(json: String?): List<SavedPlace> =
    json?.let { runCatching { Json.decodeFromString<List<SavedPlace>>(it) }.getOrNull() }.orEmpty()

/** [places] with [place] appended unless already present (null = device location, nothing added). */
internal fun withPlace(places: List<SavedPlace>, place: SavedPlace?): List<SavedPlace> =
    if (place == null || place in places) places else places + place

data class Settings(
    val units: UnitSystem = UnitSystem.METRIC,
    val refreshInterval: RefreshInterval = RefreshInterval.H1,
    /** null = use device location. */
    val place: SavedPlace? = null,
    /** All locations the user has saved; [place] is always one of them when non-null. */
    val places: List<SavedPlace> = emptyList(),
)

class SettingsRepository(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
    private val _settings = MutableStateFlow(read())
    val settings: StateFlow<Settings> = _settings.asStateFlow()

    private fun read(): Settings {
        val name = prefs.getString(KEY_PLACE_NAME, null)
        val place = name?.let {
            SavedPlace(
                it,
                prefs.getFloat(KEY_PLACE_LAT, 0f).toDouble(),
                prefs.getFloat(KEY_PLACE_LON, 0f).toDouble(),
            )
        }
        return Settings(
            units = enumOrDefault(prefs.getString(KEY_UNITS, null), UnitSystem.METRIC),
            refreshInterval = enumOrDefault(prefs.getString(KEY_INTERVAL, null), RefreshInterval.H1),
            place = place,
            places = withPlace(decodePlaces(prefs.getString(KEY_PLACES, null)), place),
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

    /** Makes [place] active (null = device location) and adds it to the saved list. */
    fun setPlace(selected: SavedPlace?) {
        // Active coordinates are stored as floats; round now so the read-back equals the list entry.
        val place = selected?.let { it.copy(latitude = it.latitude.toFloat().toDouble(), longitude = it.longitude.toFloat().toDouble()) }
        prefs.edit().apply {
            putString(KEY_PLACES, encodePlaces(withPlace(_settings.value.places, place)))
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

    /** Removes [place] from the saved list; falls back to device location if it was active. */
    fun removePlace(place: SavedPlace) {
        prefs.edit().apply {
            putString(KEY_PLACES, encodePlaces(_settings.value.places - place))
            if (_settings.value.place == place) {
                remove(KEY_PLACE_NAME); remove(KEY_PLACE_LAT); remove(KEY_PLACE_LON)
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
        const val KEY_PLACES = "places"
    }
}
