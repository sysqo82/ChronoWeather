package com.chronoweather.app.data

import com.chronoweather.app.data.remote.ReverseAddress
import com.chronoweather.app.data.remote.ReverseResponse
import com.chronoweather.app.data.remote.areaOrTownName
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Coordinates and types are real OSM Nominatim results (zoom 14 area, zoom 12 town). */
class AreaOrTownNameTest {
    private fun area(lat: String, lon: String, address: ReverseAddress) = ReverseResponse(address, lat = lat, lon = lon)
    private fun town(name: String, type: String, lat: String, lon: String) =
        ReverseResponse(name = name, addressType = type, lat = lat, lon = lon)

    private val horsham = town("Horsham", "town", "51.0630273", "-0.3295028")

    @Test
    fun suburbNearTownCentreUsesTown() = assertEquals(
        "Horsham",
        areaOrTownName(area("51.0588301", "-0.3212534", ReverseAddress(suburb = "New Town", town = "Horsham")), horsham),
    )

    @Test
    fun outerSuburbKeepsItsName() = assertEquals(
        "Littlehaven",
        areaOrTownName(area("51.0786898", "-0.3075687", ReverseAddress(suburb = "Littlehaven", town = "Horsham")), horsham),
    )

    @Test
    fun villageIsNeverReplaced() = assertEquals(
        "Broadbridge Heath",
        areaOrTownName(area("51.0640", "-0.3300", ReverseAddress(village = "Broadbridge Heath", town = "Horsham")), horsham),
    )

    @Test
    fun suburbInsideVillageUsesVillage() = assertEquals(
        "Broadbridge Heath",
        areaOrTownName(
            area("51.0613274", "-0.3664687", ReverseAddress(suburb = "Wickhurst Green", village = "Broadbridge Heath", town = "Horsham")),
            null,
        ),
    )

    @Test
    fun hamletInsideVillageKeepsItsName() = assertEquals(
        "Tedfold",
        areaOrTownName(area("51.0", "-0.4", ReverseAddress(hamlet = "Tedfold", village = "Billingshurst")), null),
    )

    @Test
    fun boroughNeverReplacesArea() = assertEquals(
        "Stockwell Park",
        areaOrTownName(
            area("51.4714986", "-0.1173842", ReverseAddress(quarter = "Stockwell Park", suburb = "Stockwell")),
            town("London Borough of Lambeth", "city_district", "51.4604662", "-0.1213128"),
        ),
    )

    @Test
    fun londonAreaNearNamedCentreUsesIt() = assertEquals(
        "Camden Town",
        areaOrTownName(
            area("51.5414756", "-0.1569288", ReverseAddress(quarter = "Primrose Hill", suburb = "Chalk Farm")),
            town("Camden Town", "town", "51.5392533", "-0.1427570"),
        ),
    )

    @Test
    fun londonAreaFarFromCentreKeepsName() = assertEquals(
        "Soho",
        areaOrTownName(
            area("51.5140654", "-0.1350494", ReverseAddress(suburb = "Soho")),
            town("City of Westminster", "city", "51.4973206", "-0.1371490"),
        ),
    )

    @Test
    fun missingTownKeepsArea() = assertEquals(
        "New Town",
        areaOrTownName(area("51.0588301", "-0.3212534", ReverseAddress(suburb = "New Town")), null),
    )

    @Test
    fun missingCoordinatesKeepArea() = assertEquals(
        "New Town",
        areaOrTownName(ReverseResponse(ReverseAddress(suburb = "New Town")), horsham),
    )

    @Test
    fun nullWithoutArea() = assertNull(areaOrTownName(null, horsham))
}
