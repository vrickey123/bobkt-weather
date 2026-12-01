package com.vrickey123.bobkt_weather.core.network

import com.vrickey123.bobkt_weather.core.network.model.NetworkForecast
import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class NetworkForecastTest {

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    @OptIn(InternalSerializationApi::class)
    @Test
    fun parseNetworkForecastJson_deserializesCoordinatesCurrentAndHourly() {
        val sampleJson = """
            {
              "latitude": 40.7143,
              "longitude": -74.006,
              "current": {
                "time": "2026-11-30T17:00",
                "temperature_2m": 8.0,
                "weather_code": 3,
                "wind_speed_10m": 21.0,
                "precipitation": 0.0
              },
              "hourly": {
                "time": ["2026-11-30T00:00", "2026-11-30T01:00"],
                "temperature_2m": [9.4, 9.1],
                "weather_code": [3, 3],
                "precipitation": [0.0, 0.0],
                "wind_speed_10m": [18.5, 19.2]
              },
              "daily": {
                "time": ["2026-11-30", "2026-12-01"],
                "weather_code": [3, 61],
                "temperature_2m_max": [12.0, 9.5],
                "temperature_2m_min": [4.0, 3.2],
                "precipitation_sum": [0.0, 6.4],
                "precipitation_probability_max": [20, 80],
                "precipitation_hours": [0.0, 4.0]
              }
            }
        """.trimIndent()

        val forecast = json.decodeFromString<NetworkForecast>(sampleJson)

        assertNotNull(forecast)
        assertEquals(40.7143, forecast.latitude, 0.001)
        assertEquals(-74.006, forecast.longitude, 0.001)
        assertEquals(8.0, forecast.current.temperature2m, 0.1)
        assertEquals(21.0, forecast.current.windSpeed10m, 0.1)
        assertEquals(3, forecast.current.weatherCode)
        assertEquals(2, forecast.hourly.time.size)
        assertEquals("2026-11-30T00:00", forecast.hourly.time[0])
        assertEquals(9.4, forecast.hourly.temperature2m[0], 0.1)
        assertNotNull(forecast.daily)
        assertEquals(2, forecast.daily!!.time.size)
        assertEquals("2026-11-30", forecast.daily!!.time[0])
        assertEquals(12.0, forecast.daily!!.temperature2mMax[0], 0.1)
        assertEquals(4.0, forecast.daily!!.temperature2mMin[0], 0.1)
        assertEquals(80, forecast.daily!!.precipitationProbabilityMax[1])
        assertEquals(6.4, forecast.daily!!.precipitationSum[1], 0.1)
        assertEquals(4.0, forecast.daily!!.precipitationHours[1], 0.1)
    }
}
