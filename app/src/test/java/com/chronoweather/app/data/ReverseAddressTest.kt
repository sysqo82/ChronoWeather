package com.chronoweather.app.data

import com.chronoweather.app.data.remote.ReverseAddress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReverseAddressTest {
    @Test
    fun prefersSuburbOverTown() =
        assertEquals("Town Centre", ReverseAddress(town = "Horsham", suburb = "Town Centre", county = "West Sussex").bestName())

    @Test
    fun prefersSuburbOverVillage() =
        assertEquals(
            "Wickhurst Green",
            ReverseAddress(town = "Horsham", village = "Broadbridge Heath", suburb = "Wickhurst Green").bestName(),
        )

    @Test
    fun prefersSuburbOverCity() =
        assertEquals(
            "Brook Green",
            ReverseAddress(
                city = "Greater London",
                suburb = "Brook Green",
                cityDistrict = "London Borough of Hammersmith and Fulham",
            ).bestName(),
        )

    @Test
    fun prefersNeighbourhoodOverSuburb() =
        assertEquals("Soho", ReverseAddress(city = "London", suburb = "Westminster", neighbourhood = "Soho").bestName())

    @Test
    fun prefersHamletOverTown() =
        assertEquals("Tedfold", ReverseAddress(town = "Billingshurst", hamlet = "Tedfold", city = "Horsham").bestName())

    @Test
    fun prefersVillageOverTown() =
        assertEquals("Broadbridge Heath", ReverseAddress(town = "Horsham", village = "Broadbridge Heath").bestName())

    @Test
    fun prefersCityDistrictOverCity() =
        assertEquals("Camden", ReverseAddress(city = "Greater London", cityDistrict = "Camden").bestName())

    @Test
    fun fallsBackToCounty() = assertEquals("West Sussex", ReverseAddress(county = "West Sussex").bestName())

    @Test
    fun nullWhenEmpty() = assertNull(ReverseAddress().bestName())
}
