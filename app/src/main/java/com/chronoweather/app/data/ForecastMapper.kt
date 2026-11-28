package com.chronoweather.app.data

import com.chronoweather.app.data.local.DailyEntity
import com.chronoweather.app.data.local.ForecastMetaEntity
import com.chronoweather.app.data.local.HourlyEntity
import com.chronoweather.app.data.remote.ForecastResponse

data class MappedForecast(
    val meta: ForecastMetaEntity,
    val hourly: List<HourlyEntity>,
    val daily: List<DailyEntity>,
)

/** Maps an Open-Meteo response to Room entities. Hours with no temperature are dropped. */
fun ForecastResponse.toEntities(locationName: String, fetchedAt: Long): MappedForecast {
    val meta = ForecastMetaEntity(
        locationName = locationName,
        latitude = latitude,
        longitude = longitude,
        utcOffsetSeconds = utcOffsetSeconds,
        fetchedAt = fetchedAt,
        currentTemperature = current.temperature,
        currentApparentTemperature = current.apparentTemperature,
        currentWeatherCode = current.weatherCode,
        currentIsDay = current.isDay == 1,
    )
    val h = hourly
    val hours = h.time.indices.mapNotNull { i ->
        val temp = h.temperature.getOrNull(i) ?: return@mapNotNull null
        HourlyEntity(
            time = h.time[i],
            temperature = temp,
            apparentTemperature = h.apparentTemperature.getOrNull(i) ?: temp,
            precipitationProbability = h.precipitationProbability.getOrNull(i) ?: 0,
            rain = h.rain.getOrNull(i) ?: 0.0,
            snowfall = h.snowfall.getOrNull(i) ?: 0.0,
            weatherCode = h.weatherCode.getOrNull(i) ?: 3,
            windSpeed = h.windSpeed.getOrNull(i) ?: 0.0,
            windDirection = h.windDirection.getOrNull(i) ?: 0,
            windGusts = h.windGusts.getOrNull(i) ?: 0.0,
            humidity = h.humidity.getOrNull(i) ?: 0,
            pressure = h.pressure.getOrNull(i) ?: 0.0,
            uvIndex = h.uvIndex.getOrNull(i) ?: 0.0,
            solarRadiation = h.solarRadiation.getOrNull(i) ?: 0.0,
            isDay = (h.isDay.getOrNull(i) ?: 1) == 1,
        )
    }
    val d = daily
    val days = d.time.indices.mapNotNull { i ->
        DailyEntity(
            date = d.time[i],
            weatherCode = d.weatherCode.getOrNull(i) ?: 3,
            temperatureMax = d.temperatureMax.getOrNull(i) ?: return@mapNotNull null,
            temperatureMin = d.temperatureMin.getOrNull(i) ?: return@mapNotNull null,
            sunrise = d.sunrise.getOrNull(i) ?: 0,
            sunset = d.sunset.getOrNull(i) ?: 0,
            precipitationProbabilityMax = d.precipitationProbabilityMax.getOrNull(i) ?: 0,
        )
    }
    return MappedForecast(meta, hours, days)
}
