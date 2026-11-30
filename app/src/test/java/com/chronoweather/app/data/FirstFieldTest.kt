package com.chronoweather.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FirstFieldTest {
    private data class Place(val town: String?, val county: String?)

    @Test
    fun prefersTownFromAnyResultOverCountyOfFirst() {
        val places = listOf(Place(null, "West Sussex"), Place("Horsham", "West Sussex"))
        assertEquals("Horsham", firstField(places, Place::town, Place::county))
    }

    @Test
    fun fallsBackToNextField() {
        assertEquals("West Sussex", firstField(listOf(Place(null, "West Sussex")), Place::town, Place::county))
    }

    @Test
    fun nullWhenNothingFound() {
        assertNull(firstField(emptyList<Place>(), Place::town, Place::county))
    }
}
