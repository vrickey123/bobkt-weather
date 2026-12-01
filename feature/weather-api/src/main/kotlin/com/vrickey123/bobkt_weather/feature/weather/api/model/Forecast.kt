package com.vrickey123.bobkt_weather.feature.weather.api.model

import kotlinx.serialization.Serializable

@Serializable
data class Forecast(
    val locationName: String,
    val current: CurrentWeather,
    val hourly: List<HourWeather>,
    val daily: List<DayWeather> = emptyList(),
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

@Serializable
data class DayWeather(
    val timeMillis: Long,
    val weatherCode: Int,
    val temperatureMax: Double,
    val temperatureMin: Double,
    val precipitationSum: Double,
    val precipitationProbabilityMax: Int,
    val precipitationHours: Double
)
