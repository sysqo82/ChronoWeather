package com.chronoweather.app.data

import org.junit.Assert.assertEquals
import org.junit.Test

class SavedPlacesTest {
    private val london = SavedPlace("London", 51.5, -0.12)
    private val paris = SavedPlace("Paris", 48.85, 2.35)

    @Test fun roundTripsThroughJson() =
        assertEquals(listOf(london, paris), decodePlaces(encodePlaces(listOf(london, paris))))

    @Test fun missingOrCorruptJsonIsEmpty() {
        assertEquals(emptyList<SavedPlace>(), decodePlaces(null))
        assertEquals(emptyList<SavedPlace>(), decodePlaces("not json"))
    }

    @Test fun withPlaceAppendsNewPlace() = assertEquals(listOf(london, paris), withPlace(listOf(london), paris))

    @Test fun withPlaceSkipsDuplicate() = assertEquals(listOf(london), withPlace(listOf(london), london))

    @Test fun withPlaceIgnoresDeviceLocation() = assertEquals(listOf(london), withPlace(listOf(london), null))
}
