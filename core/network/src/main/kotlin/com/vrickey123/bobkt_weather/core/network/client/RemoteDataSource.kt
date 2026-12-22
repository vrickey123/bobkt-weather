package com.vrickey123.bobkt_weather.core.network.client

import com.vrickey123.bobkt_weather.core.network.model.NetworkForecast

/**
 * Public interface for cross-feature network calls.
 */
interface RemoteDataSource {
    suspend fun getForecast(lat: Double, long: Double): NetworkForecast
}
