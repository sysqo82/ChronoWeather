package com.chronoweather.app.data

import com.chronoweather.app.data.remote.ReverseAddress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReverseAddressTest {
    @Test
    fun prefersTownOverCounty() =
        assertEquals("Horsham", ReverseAddress(town = "Horsham", suburb = "Town Centre", county = "West Sussex").bestName())

    @Test
    fun prefersVillageOverTown() =
        assertEquals(
            "Broadbridge Heath",
            ReverseAddress(town = "Horsham", village = "Broadbridge Heath", suburb = "Wickhurst Green").bestName(),
        )

    @Test
    fun fallsBackToCounty() = assertEquals("West Sussex", ReverseAddress(county = "West Sussex").bestName())

    @Test
    fun nullWhenEmpty() = assertNull(ReverseAddress().bestName())
}
