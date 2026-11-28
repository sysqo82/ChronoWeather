package com.chronoweather.app.domain

/** WMO Weather Interpretation Codes grouped into display conditions. */
enum class WeatherCondition(val label: String) {
    CLEAR("Clear"),
    MAINLY_CLEAR("Mainly Clear"),
    OVERCAST("Overcast"),
    FOG("Fog"),
    RAIN("Rain"),
    SNOW("Snow"),
    THUNDERSTORM("Thunderstorm");

    companion object {
        fun fromWmo(code: Int): WeatherCondition = when (code) {
            0 -> CLEAR
            1, 2 -> MAINLY_CLEAR
            3 -> OVERCAST
            45, 48 -> FOG
            in 51..67, in 80..82 -> RAIN
            in 71..77, 85, 86 -> SNOW
            95, 96, 99 -> THUNDERSTORM
            else -> OVERCAST
        }
    }
}
