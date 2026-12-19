package com.chronoweather.app.domain

import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.util.Locale

class UnitsTest {
    @Before
    fun locale() = Locale.setDefault(Locale.US)

    @Test
    fun conversions() {
        assertEquals(212.0, UnitConverter.celsiusToFahrenheit(100.0), 1e-9)
        assertEquals(32.0, UnitConverter.celsiusToFahrenheit(0.0), 1e-9)
        assertEquals(1.0, UnitConverter.mmToInches(25.4), 1e-9)
        assertEquals(1.0, UnitConverter.cmToInches(2.54), 1e-9)
        assertEquals(62.137, UnitConverter.kmhToMph(100.0), 1e-3)
        assertEquals(29.92, UnitConverter.hpaToInHg(1013.25), 1e-2)
    }

    @Test
    fun metricFormatting() {
        val f = UnitFormatter(UnitSystem.METRIC)
        assertEquals("21°", f.temp(20.6))
        assertEquals("1.2 mm", f.rain(1.24))
        assertEquals("3.0 cm", f.snow(3.0))
        assertEquals("15 km/h", f.wind(15.2))
        assertEquals("1013 hPa", f.pressure(1013.25))
    }

    @Test
    fun imperialFormatting() {
        val f = UnitFormatter(UnitSystem.IMPERIAL)
        assertEquals("68°", f.temp(20.0))
        assertEquals("1.00 in", f.rain(25.4))
        assertEquals("1.00 in", f.snow(2.54))
        assertEquals("62 mph", f.wind(100.0))
        assertEquals("29.92 inHg", f.pressure(1013.25))
    }

    @Test
    fun windDirections() {
        assertEquals("↓", windArrow(0))      // from north, blows south
        assertEquals("←", windArrow(90))     // from east, blows west
        assertEquals("↑", windArrow(180))
        assertEquals("→", windArrow(270))
        assertEquals("↓", windArrow(355))
        assertEquals("N", compassPoint(10))
        assertEquals("SW", compassPoint(225))
        assertEquals("NW", compassPoint(-45))
    }

    @Test
    fun uvLabels() {
        assertEquals("Low", uvLabel(2.9))
        assertEquals("Moderate", uvLabel(3.0))
        assertEquals("High", uvLabel(6.0))
        assertEquals("Very high", uvLabel(8.0))
        assertEquals("Extreme", uvLabel(11.0))
    }

    @Test
    fun wmoCodes() {
        assertEquals(WeatherCondition.CLEAR, WeatherCondition.fromWmo(0))
        assertEquals(WeatherCondition.MAINLY_CLEAR, WeatherCondition.fromWmo(2))
        assertEquals(WeatherCondition.OVERCAST, WeatherCondition.fromWmo(3))
        assertEquals(WeatherCondition.FOG, WeatherCondition.fromWmo(48))
        assertEquals(WeatherCondition.RAIN, WeatherCondition.fromWmo(61))
        assertEquals(WeatherCondition.RAIN, WeatherCondition.fromWmo(81))
        assertEquals(WeatherCondition.SNOW, WeatherCondition.fromWmo(75))
        assertEquals(WeatherCondition.SNOW, WeatherCondition.fromWmo(86))
        assertEquals(WeatherCondition.THUNDERSTORM, WeatherCondition.fromWmo(99))
    }

    @Test
    fun refreshIntervals() {
        assertEquals(listOf(15L, 30L, 60L, 180L, null), RefreshInterval.entries.map { it.minutes })
    }
}
