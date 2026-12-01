package com.vrickey123.bobkt_weather.feature.weather.api.model

/**
 * Geographic coordinates and cache key identifying a forecast location.
 */
data class Coordinates(
    val latitude: Double = 40.7143,
    val longitude: Double = -74.006,
    val locationKey: String = "nyc"
)
