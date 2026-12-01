package com.vrickey123.bobkt_weather.core.network.model

import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@InternalSerializationApi
@Serializable
data class NetworkForecast(
    val latitude: Double,
    val longitude: Double,
    val current: NetworkCurrentWeather,
    val hourly: NetworkHourlyWeather,
    val daily: NetworkDailyWeather? = null
)

@InternalSerializationApi
@Serializable
data class NetworkCurrentWeather(
    @SerialName("temperature_2m") val temperature2m: Double,
    @SerialName("wind_speed_10m") val windSpeed10m: Double,
    @SerialName("weather_code") val weatherCode: Int,
    val precipitation: Double
)

@InternalSerializationApi
@Serializable
data class NetworkHourlyWeather(
    val time: List<String>,
    @SerialName("temperature_2m") val temperature2m: List<Double>,
    @SerialName("weather_code") val weatherCode: List<Int>,
    val precipitation: List<Double>,
    @SerialName("wind_speed_10m") val windSpeed10m: List<Double>
)

@InternalSerializationApi
@Serializable
data class NetworkDailyWeather(
    val time: List<String>,
    @SerialName("weather_code") val weatherCode: List<Int>,
    @SerialName("temperature_2m_max") val temperature2mMax: List<Double>,
    @SerialName("temperature_2m_min") val temperature2mMin: List<Double>,
    @SerialName("precipitation_sum") val precipitationSum: List<Double>,
    @SerialName("precipitation_probability_max") val precipitationProbabilityMax: List<Int>,
    @SerialName("precipitation_hours") val precipitationHours: List<Double>
)
