package com.vrickey123.bobkt_weather.feature.weather.ui

import androidx.annotation.DrawableRes
import com.vrickey123.bobkt_weather.core.ui.R as CoreUiR

/**
 * UI representation of a WMO weather code with its label and Weather Icons drawable resource.
 */
data class WeatherConditionUi(
    val description: String,
    @DrawableRes val iconRes: Int
)

/**
 * Maps an Open-Meteo WMO weather interpretation code to a display description and Weather Icon.
 */
internal fun weatherCodeToCondition(weatherCode: Int): WeatherConditionUi = when (weatherCode) {
    0 -> WeatherConditionUi("Clear", CoreUiR.drawable.wi_day_sunny)
    1 -> WeatherConditionUi("Mainly Clear", CoreUiR.drawable.wi_day_sunny_overcast)
    2 -> WeatherConditionUi("Partly Cloudy", CoreUiR.drawable.wi_day_cloudy)
    3 -> WeatherConditionUi("Overcast", CoreUiR.drawable.wi_cloudy)
    45, 48 -> WeatherConditionUi("Fog", CoreUiR.drawable.wi_fog)
    51, 53, 55 -> WeatherConditionUi("Drizzle", CoreUiR.drawable.wi_sprinkle)
    56, 57 -> WeatherConditionUi("Freezing Drizzle", CoreUiR.drawable.wi_rain_mix)
    61, 63, 65 -> WeatherConditionUi("Rain", CoreUiR.drawable.wi_rain)
    66, 67 -> WeatherConditionUi("Freezing Rain", CoreUiR.drawable.wi_sleet)
    71, 73, 75, 77 -> WeatherConditionUi("Snow", CoreUiR.drawable.wi_snow)
    80, 81, 82 -> WeatherConditionUi("Rain Showers", CoreUiR.drawable.wi_showers)
    85, 86 -> WeatherConditionUi("Snow Showers", CoreUiR.drawable.wi_snow)
    95, 96, 99 -> WeatherConditionUi("Thunderstorm", CoreUiR.drawable.wi_thunderstorm)
    else -> WeatherConditionUi("Unknown", CoreUiR.drawable.wi_na)
}

internal fun weatherCodeToDescription(weatherCode: Int): String =
    weatherCodeToCondition(weatherCode).description
