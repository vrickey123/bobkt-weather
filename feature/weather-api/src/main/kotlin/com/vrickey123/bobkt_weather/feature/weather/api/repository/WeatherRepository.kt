package com.vrickey123.bobkt_weather.feature.weather.api.repository

import com.vrickey123.bobkt_weather.core.utils.DataError
import com.vrickey123.bobkt_weather.core.utils.Result
import com.vrickey123.bobkt_weather.feature.weather.api.model.FooActionKind
import com.vrickey123.bobkt_weather.feature.weather.api.model.Forecast
import kotlinx.coroutines.flow.Flow

interface WeatherRepository {
    fun observeForecast(latitude: Double = 40.7143, longitude: Double = -74.006): Flow<Result<Forecast, DataError.Local>>
    suspend fun refreshForecast(latitude: Double = 40.7143, longitude: Double = -74.006): Result<Unit, DataError.Network>
    suspend fun performAction(
        itemId: String,
        kind: FooActionKind,
        payload: String? = null
    ): Result<Unit, DataError.Network>
}
