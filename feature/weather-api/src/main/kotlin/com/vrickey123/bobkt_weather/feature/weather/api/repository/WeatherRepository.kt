package com.vrickey123.bobkt_weather.feature.weather.api.repository

import com.vrickey123.bobkt_weather.core.utils.DataError
import com.vrickey123.bobkt_weather.core.utils.Result
import com.vrickey123.bobkt_weather.feature.weather.api.model.FooActionKind
import com.vrickey123.bobkt_weather.feature.weather.api.model.Forecast
import kotlinx.coroutines.flow.Flow

interface WeatherRepository {
    fun observeForecast(): Flow<Result<Forecast, DataError.Local>>
    suspend fun refreshForecast(): Result<Unit, DataError.Network>
    suspend fun performAction(
        itemId: String,
        kind: FooActionKind,
        payload: String? = null
    ): Result<Unit, DataError.Network>
}
