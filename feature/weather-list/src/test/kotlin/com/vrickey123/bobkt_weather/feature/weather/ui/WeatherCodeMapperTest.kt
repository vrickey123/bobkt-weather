package com.vrickey123.bobkt_weather.feature.weather.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class WeatherCodeMapperTest {

    @Test
    fun weatherCodeToDescription_mapsWmoCodes() {
        assertEquals("Clear", weatherCodeToDescription(0))
        assertEquals("Partly Cloudy", weatherCodeToDescription(2))
        assertEquals("Overcast", weatherCodeToDescription(3))
        assertEquals("Fog", weatherCodeToDescription(45))
        assertEquals("Drizzle", weatherCodeToDescription(51))
        assertEquals("Rain", weatherCodeToDescription(61))
        assertEquals("Snow", weatherCodeToDescription(71))
        assertEquals("Rain Showers", weatherCodeToDescription(80))
        assertEquals("Thunderstorm", weatherCodeToDescription(95))
        assertEquals("Unknown", weatherCodeToDescription(999))
    }
}
