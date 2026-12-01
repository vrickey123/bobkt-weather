package com.vrickey123.bobkt_weather.core.network.client

import com.vrickey123.bobkt_weather.core.network.model.NetworkForecast
import kotlinx.serialization.InternalSerializationApi

/**
 * Public interface for cross-feature network calls.
 */
@OptIn(InternalSerializationApi::class)
interface RemoteDataSource {
    suspend fun getForecast(lat: Double, long: Double): NetworkForecast
}
