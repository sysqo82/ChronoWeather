package com.chronoweather.app.data.remote

import retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.http.GET
import retrofit2.http.Query

const val HOURLY_FIELDS = "temperature_2m,apparent_temperature,precipitation_probability,rain,snowfall," +
    "weather_code,wind_speed_10m,wind_direction_10m,wind_gusts_10m,relative_humidity_2m," +
    "surface_pressure,uv_index,shortwave_radiation,is_day"
const val DAILY_FIELDS = "weather_code,temperature_2m_max,temperature_2m_min,sunrise,sunset,precipitation_probability_max"
const val CURRENT_FIELDS = "temperature_2m,apparent_temperature,weather_code,is_day"

/** Open-Meteo REST API (no key). Data by Open-Meteo.com, CC BY 4.0. */
interface OpenMeteoApi {
    @GET("v1/forecast")
    suspend fun forecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("hourly") hourly: String = HOURLY_FIELDS,
        @Query("daily") daily: String = DAILY_FIELDS,
        @Query("current") current: String = CURRENT_FIELDS,
        @Query("timezone") timezone: String = "auto",
        @Query("timeformat") timeformat: String = "unixtime",
        @Query("forecast_days") forecastDays: Int = 7,
    ): ForecastResponse

    @GET("https://geocoding-api.open-meteo.com/v1/search")
    suspend fun search(
        @Query("name") name: String,
        @Query("count") count: Int = 10,
        @Query("format") format: String = "json",
    ): GeocodingResponse

    /** OpenStreetMap Nominatim reverse geocoding: names the exact town/village at the coordinates. */
    @GET("https://nominatim.openstreetmap.org/reverse")
    suspend fun reverse(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("format") format: String = "jsonv2",
        @Query("zoom") zoom: Int = 14,
        @Query("addressdetails") addressDetails: Int = 1,
        @retrofit2.http.Header("User-Agent") userAgent: String = "ChronoWeather-Android",
    ): ReverseResponse

    companion object {
        val json = Json { ignoreUnknownKeys = true; coerceInputValues = true }

        fun create(): OpenMeteoApi = Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(OpenMeteoApi::class.java)
    }
}

@Serializable
data class ForecastResponse(
    val latitude: Double,
    val longitude: Double,
    @SerialName("utc_offset_seconds") val utcOffsetSeconds: Int = 0,
    val current: CurrentDto,
    val hourly: HourlyDto,
    val daily: DailyDto,
)

@Serializable
data class CurrentDto(
    val time: Long,
    @SerialName("temperature_2m") val temperature: Double,
    @SerialName("apparent_temperature") val apparentTemperature: Double,
    @SerialName("weather_code") val weatherCode: Int,
    @SerialName("is_day") val isDay: Int = 1,
)

@Serializable
data class HourlyDto(
    val time: List<Long>,
    @SerialName("temperature_2m") val temperature: List<Double?>,
    @SerialName("apparent_temperature") val apparentTemperature: List<Double?>,
    @SerialName("precipitation_probability") val precipitationProbability: List<Int?>,
    val rain: List<Double?>,
    val snowfall: List<Double?>,
    @SerialName("weather_code") val weatherCode: List<Int?>,
    @SerialName("wind_speed_10m") val windSpeed: List<Double?>,
    @SerialName("wind_direction_10m") val windDirection: List<Int?>,
    @SerialName("wind_gusts_10m") val windGusts: List<Double?>,
    @SerialName("relative_humidity_2m") val humidity: List<Int?>,
    @SerialName("surface_pressure") val pressure: List<Double?>,
    @SerialName("uv_index") val uvIndex: List<Double?>,
    @SerialName("shortwave_radiation") val solarRadiation: List<Double?>,
    @SerialName("is_day") val isDay: List<Int?>,
)

@Serializable
data class DailyDto(
    val time: List<Long>,
    @SerialName("weather_code") val weatherCode: List<Int?>,
    @SerialName("temperature_2m_max") val temperatureMax: List<Double?>,
    @SerialName("temperature_2m_min") val temperatureMin: List<Double?>,
    val sunrise: List<Long?>,
    val sunset: List<Long?>,
    @SerialName("precipitation_probability_max") val precipitationProbabilityMax: List<Int?>,
)

@Serializable
data class ReverseResponse(
    val address: ReverseAddress? = null,
    @SerialName("display_name") val displayName: String? = null,
    val name: String? = null,
    @SerialName("addresstype") val addressType: String? = null,
    val lat: String? = null,
    val lon: String? = null,
)

private const val TOWN_RADIUS_KM = 1.5
private val TOWN_TYPES = setOf("town", "city")

/**
 * Names an [area] (zoom 14 result) by its [town] (zoom 12 result) when the area is part of a town and its centre
 * lies within 1.5 km of the town centre (e.g. New Town → Horsham), else by the area itself (Littlehaven, Roffey).
 * Boroughs and districts never replace the area name. Parts of a village are always named by the village.
 */
fun areaOrTownName(area: ReverseResponse?, town: ReverseResponse?): String? {
    val address = area?.address ?: return null
    address.parentVillage()?.let { return it }
    val name = address.bestName()
    if (!address.isPartOfTown() || town?.addressType !in TOWN_TYPES || town?.name.isNullOrBlank()) return name
    val d = distanceKm(area.lat, area.lon, town?.lat, town?.lon) ?: return name
    return if (d <= TOWN_RADIUS_KM) town?.name else name
}

/** Equirectangular distance; accurate enough at town scale. Null if any coordinate is missing. */
private fun distanceKm(lat1: String?, lon1: String?, lat2: String?, lon2: String?): Double? {
    val a = lat1?.toDoubleOrNull() ?: return null
    val b = lon1?.toDoubleOrNull() ?: return null
    val c = lat2?.toDoubleOrNull() ?: return null
    val d = lon2?.toDoubleOrNull() ?: return null
    val x = Math.toRadians(d - b) * Math.cos(Math.toRadians((a + c) / 2))
    val y = Math.toRadians(c - a)
    return 6371.0 * Math.sqrt(x * x + y * y)
}

@Serializable
data class ReverseAddress(
    val town: String? = null,
    val city: String? = null,
    val village: String? = null,
    val hamlet: String? = null,
    val suburb: String? = null,
    val neighbourhood: String? = null,
    val quarter: String? = null,
    @SerialName("city_district") val cityDistrict: String? = null,
    val road: String? = null,
    val county: String? = null,
) {
    /** Most specific (closest) place name, smallest area first. */
    fun bestName(): String? =
        listOf(neighbourhood, quarter, hamlet, suburb, village, town, cityDistrict, city, county)
            .firstOrNull { !it.isNullOrBlank() }

    /** The village when the best name is a part of it (neighbourhood, quarter or suburb), e.g. Wickhurst Green → Broadbridge Heath. */
    fun parentVillage(): String? =
        village?.takeIf { it.isNotBlank() && listOf(neighbourhood, quarter, suburb).any { p -> !p.isNullOrBlank() } }

    /** True when the best name is a part of a town (neighbourhood…suburb), not a settlement or part of a village. */
    fun isPartOfTown(): Boolean =
        parentVillage() == null && listOf(neighbourhood, quarter, hamlet, suburb).any { !it.isNullOrBlank() }
}

@Serializable
data class GeocodingResponse(val results: List<PlaceDto> = emptyList())

@Serializable
data class PlaceDto(
    val id: Long,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String? = null,
    val admin1: String? = null,
)
