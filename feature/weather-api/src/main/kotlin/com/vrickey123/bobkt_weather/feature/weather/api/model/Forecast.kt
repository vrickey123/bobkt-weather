package com.vrickey123.bobkt_weather.feature.weather.api.model

import kotlinx.serialization.Serializable

@Serializable
data class Forecast(
    val locationName: String,
    val current: CurrentWeather,
    val hourly: List<HourWeather>,
    val fetchedAtMillis: Long
)

@Serializable
data class CurrentWeather(
    val temperature: Double,
    val windSpeed: Double,
    val weatherCode: Int
)

@Serializable
data class HourWeather(
    val timeMillis: Long,
    val temperature: Double,
    val weatherCode: Int,
    val precipitation: Double,
    val windSpeed: Double
)
