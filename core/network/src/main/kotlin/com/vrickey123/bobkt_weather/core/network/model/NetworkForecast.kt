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
    val hourly: NetworkHourlyWeather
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
