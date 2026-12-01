package com.vrickey123.bobkt_weather.feature.weather.ui

import com.vrickey123.bobkt_weather.core.ui.R as CoreUiR
import org.junit.Assert.assertEquals
import org.junit.Test

class WeatherCodeMapperTest {

    @Test
    fun weatherCodeToCondition_mapsAllWmoCodesToDescriptionsAndWeatherIcons() {
        assertEquals(WeatherConditionUi("Clear", CoreUiR.drawable.wi_day_sunny), weatherCodeToCondition(0))
        assertEquals(WeatherConditionUi("Mainly Clear", CoreUiR.drawable.wi_day_sunny_overcast), weatherCodeToCondition(1))
        assertEquals(WeatherConditionUi("Partly Cloudy", CoreUiR.drawable.wi_day_cloudy), weatherCodeToCondition(2))
        assertEquals(WeatherConditionUi("Overcast", CoreUiR.drawable.wi_cloudy), weatherCodeToCondition(3))
        assertEquals(WeatherConditionUi("Fog", CoreUiR.drawable.wi_fog), weatherCodeToCondition(45))
        assertEquals(WeatherConditionUi("Fog", CoreUiR.drawable.wi_fog), weatherCodeToCondition(48))
        assertEquals(WeatherConditionUi("Drizzle", CoreUiR.drawable.wi_sprinkle), weatherCodeToCondition(51))
        assertEquals(WeatherConditionUi("Freezing Drizzle", CoreUiR.drawable.wi_rain_mix), weatherCodeToCondition(56))
        assertEquals(WeatherConditionUi("Rain", CoreUiR.drawable.wi_rain), weatherCodeToCondition(61))
        assertEquals(WeatherConditionUi("Freezing Rain", CoreUiR.drawable.wi_sleet), weatherCodeToCondition(66))
        assertEquals(WeatherConditionUi("Snow", CoreUiR.drawable.wi_snow), weatherCodeToCondition(71))
        assertEquals(WeatherConditionUi("Rain Showers", CoreUiR.drawable.wi_showers), weatherCodeToCondition(80))
        assertEquals(WeatherConditionUi("Snow Showers", CoreUiR.drawable.wi_snow), weatherCodeToCondition(85))
        assertEquals(WeatherConditionUi("Thunderstorm", CoreUiR.drawable.wi_thunderstorm), weatherCodeToCondition(95))
        assertEquals(WeatherConditionUi("Unknown", CoreUiR.drawable.wi_na), weatherCodeToCondition(999))
    }

    @Test
    fun weatherCodeToDescription_returnsMappedDescription() {
        assertEquals("Overcast", weatherCodeToDescription(3))
        assertEquals("Unknown", weatherCodeToDescription(-1))
    }
}
