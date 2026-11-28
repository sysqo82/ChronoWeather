package com.chronoweather.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Single-row table holding the location and current conditions of the last sync. */
@Entity(tableName = "forecast_meta")
data class ForecastMetaEntity(
    @PrimaryKey val id: Int = 0,
    val locationName: String,
    val latitude: Double,
    val longitude: Double,
    val utcOffsetSeconds: Int,
    val fetchedAt: Long,
    val currentTemperature: Double,
    val currentApparentTemperature: Double,
    val currentWeatherCode: Int,
    val currentIsDay: Boolean,
)

/** Hourly metrics, always stored in metric units. [time] is unix seconds. */
@Entity(tableName = "hourly")
data class HourlyEntity(
    @PrimaryKey val time: Long,
    val temperature: Double,
    val apparentTemperature: Double,
    val precipitationProbability: Int,
    val rain: Double,
    val snowfall: Double,
    val weatherCode: Int,
    val windSpeed: Double,
    val windDirection: Int,
    val windGusts: Double,
    val humidity: Int,
    val pressure: Double,
    val uvIndex: Double,
    val solarRadiation: Double,
    val isDay: Boolean,
)

@Entity(tableName = "daily")
data class DailyEntity(
    @PrimaryKey val date: Long,
    val weatherCode: Int,
    val temperatureMax: Double,
    val temperatureMin: Double,
    val sunrise: Long,
    val sunset: Long,
    val precipitationProbabilityMax: Int,
)
