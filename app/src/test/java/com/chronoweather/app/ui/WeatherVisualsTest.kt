package com.chronoweather.app.ui

import com.chronoweather.app.R
import org.junit.Assert.assertEquals
import org.junit.Test

class WeatherVisualsTest {
    @Test
    fun formatsInLocationTime() {
        assertEquals("12:00", formatHour(0, 12 * 3600))
        assertEquals("05:30", formatHour(0, 5 * 3600 + 1800))
    }

    @Test
    fun currentHourLowerBoundKeepsRunningHour() {
        // 10:45 UTC -> entries starting after 09:45:01 are kept, so a 10:00 (or 10:30 offset) hour stays.
        val now = (10 * 3600 + 45 * 60) * 1000L
        assertEquals(10 * 3600 + 45 * 60 - 3599L, currentHourStart(now))
    }

    @Test
    fun iconsReflectDayNight() {
        assertEquals(R.drawable.ic_wx_clear_day, weatherIcon(0, true))
        assertEquals(R.drawable.ic_wx_clear_night, weatherIcon(0, false))
        assertEquals(R.drawable.ic_wx_rain, weatherIcon(63, false))
    }
}
