package com.chronoweather.app.ui

import com.chronoweather.app.R
import com.chronoweather.app.domain.WeatherCondition
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

fun weatherIcon(code: Int, isDay: Boolean): Int = when (WeatherCondition.fromWmo(code)) {
    WeatherCondition.CLEAR -> if (isDay) R.drawable.ic_wx_clear_day else R.drawable.ic_wx_clear_night
    WeatherCondition.MAINLY_CLEAR -> if (isDay) R.drawable.ic_wx_partly else R.drawable.ic_wx_clear_night
    WeatherCondition.OVERCAST -> R.drawable.ic_wx_cloud
    WeatherCondition.FOG -> R.drawable.ic_wx_fog
    WeatherCondition.RAIN -> R.drawable.ic_wx_rain
    WeatherCondition.SNOW -> R.drawable.ic_wx_snow
    WeatherCondition.THUNDERSTORM -> R.drawable.ic_wx_thunder
}

private val hourFormat = DateTimeFormatter.ofPattern("HH:mm")
private val dayFormat = DateTimeFormatter.ofPattern("EEE d")

/** Formats a unix-seconds timestamp in the forecast location's local time. */
fun formatHour(epochSec: Long, utcOffsetSec: Int): String =
    Instant.ofEpochSecond(epochSec).atOffset(ZoneOffset.ofTotalSeconds(utcOffsetSec)).format(hourFormat)

fun formatDay(epochSec: Long, utcOffsetSec: Int): String =
    Instant.ofEpochSecond(epochSec).atOffset(ZoneOffset.ofTotalSeconds(utcOffsetSec)).format(dayFormat)

/** Lower bound (unix seconds) that keeps the hourly entry covering "now"; works for any UTC offset. */
fun currentHourStart(nowMillis: Long = System.currentTimeMillis()): Long = nowMillis / 1000 - 3599
