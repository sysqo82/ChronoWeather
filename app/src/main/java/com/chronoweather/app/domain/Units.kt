package com.chronoweather.app.domain

import kotlin.math.roundToInt

enum class UnitSystem { METRIC, IMPERIAL }

/** All values are stored in metric (°C, mm, cm, km/h, hPa) and converted at display time. */
object UnitConverter {
    fun celsiusToFahrenheit(c: Double) = c * 9.0 / 5.0 + 32.0
    fun mmToInches(mm: Double) = mm / 25.4
    fun cmToInches(cm: Double) = cm / 2.54
    fun kmhToMph(kmh: Double) = kmh / 1.609344
    fun hpaToInHg(hpa: Double) = hpa * 0.0295299830714
}

class UnitFormatter(private val system: UnitSystem) {
    private val metric get() = system == UnitSystem.METRIC

    fun temp(c: Double): String =
        "${(if (metric) c else UnitConverter.celsiusToFahrenheit(c)).roundToInt()}°"

    fun rain(mm: Double): String =
        if (metric) "%.1f mm".format(mm) else "%.2f in".format(UnitConverter.mmToInches(mm))

    fun snow(cm: Double): String =
        if (metric) "%.1f cm".format(cm) else "%.2f in".format(UnitConverter.cmToInches(cm))

    fun wind(kmh: Double): String =
        if (metric) "${kmh.roundToInt()} km/h" else "${UnitConverter.kmhToMph(kmh).roundToInt()} mph"

    fun pressure(hpa: Double): String =
        if (metric) "${hpa.roundToInt()} hPa" else "%.2f inHg".format(UnitConverter.hpaToInHg(hpa))
}

/** Arrow pointing where the wind blows TO (meteorological direction is where it comes FROM). */
fun windArrow(directionDeg: Int): String {
    val arrows = listOf("↓", "↙", "←", "↖", "↑", "↗", "→", "↘")
    val idx = (((directionDeg % 360 + 360) % 360 + 22.5) / 45).toInt() % 8
    return arrows[idx]
}

fun compassPoint(directionDeg: Int): String {
    val points = listOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
    return points[(((directionDeg % 360 + 360) % 360 + 22.5) / 45).toInt() % 8]
}

/** WHO exposure category for a UV index. */
fun uvLabel(uv: Double): String = when {
    uv < 3 -> "Low"
    uv < 6 -> "Moderate"
    uv < 8 -> "High"
    uv < 11 -> "Very high"
    else -> "Extreme"
}
