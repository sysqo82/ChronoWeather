package com.chronoweather.app.data

import com.chronoweather.app.data.remote.ForecastResponse
import com.chronoweather.app.data.remote.GeocodingResponse
import com.chronoweather.app.data.remote.OpenMeteoApi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ForecastMapperTest {
    private val sample = """
    {"latitude":52.52,"longitude":13.42,"utc_offset_seconds":3600,"timezone":"Europe/Berlin","elevation":38,
     "current":{"time":1700000000,"interval":900,"temperature_2m":5.1,"apparent_temperature":2.0,"weather_code":61,"is_day":0},
     "hourly":{"time":[1700000000,1700003600,1700007200],
       "temperature_2m":[5.0,4.5,null],"apparent_temperature":[2.0,1.5,null],
       "precipitation_probability":[80,null,10],"rain":[1.2,0.4,0.0],"snowfall":[0.0,0.0,0.0],
       "weather_code":[61,63,3],"wind_speed_10m":[14.0,16.5,10.0],"wind_direction_10m":[250,260,270],
       "wind_gusts_10m":[30.0,33.0,20.0],"relative_humidity_2m":[90,92,85],"surface_pressure":[1003.1,1002.7,1002.0],
       "uv_index":[0.0,0.0,0.0],"shortwave_radiation":[0.0,0.0,0.0],"is_day":[0,0,1]},
     "daily":{"time":[1699996400],"weather_code":[61],"temperature_2m_max":[7.3],"temperature_2m_min":[3.1],
       "sunrise":[1700023000],"sunset":[1700054000],"precipitation_probability_max":[85]}}
    """.trimIndent()

    private val response = OpenMeteoApi.json.decodeFromString(ForecastResponse.serializer(), sample)

    @Test
    fun parsesResponse() {
        assertEquals(3600, response.utcOffsetSeconds)
        assertEquals(61, response.current.weatherCode)
        assertEquals(3, response.hourly.time.size)
    }

    @Test
    fun mapsMeta() {
        val meta = response.toEntities("Berlin", 42L).meta
        assertEquals("Berlin", meta.locationName)
        assertEquals(42L, meta.fetchedAt)
        assertEquals(5.1, meta.currentTemperature, 0.0)
        assertFalse(meta.currentIsDay)
    }

    @Test
    fun mapsHourlyAndDropsMissingTemperatures() {
        val hours = response.toEntities("Berlin", 0).hourly
        assertEquals(2, hours.size)
        assertEquals(1.2, hours[0].rain, 0.0)
        assertEquals(0, hours[1].precipitationProbability)
        assertEquals(260, hours[1].windDirection)
        assertFalse(hours[0].isDay)
    }

    @Test
    fun mapsDaily() {
        val day = response.toEntities("Berlin", 0).daily.single()
        assertEquals(7.3, day.temperatureMax, 0.0)
        assertEquals(1700023000, day.sunrise)
        assertEquals(85, day.precipitationProbabilityMax)
    }

    @Test
    fun parsesGeocoding() {
        val empty = OpenMeteoApi.json.decodeFromString(GeocodingResponse.serializer(), """{"generationtime_ms":0.5}""")
        assertTrue(empty.results.isEmpty())
        val one = OpenMeteoApi.json.decodeFromString(
            GeocodingResponse.serializer(),
            """{"results":[{"id":2950159,"name":"Berlin","latitude":52.52,"longitude":13.41,"country":"Germany","admin1":"Land Berlin"}]}""",
        )
        assertEquals("Berlin", one.results.single().name)
    }
}
