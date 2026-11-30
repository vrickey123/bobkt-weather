package com.vrickey123.bobkt_weather.feature.weather.api.repository

import com.vrickey123.bobkt_weather.feature.weather.api.model.Forecast
import kotlinx.coroutines.flow.Flow

interface WeathersRepository {
    fun observeForecast(latitude: Double, longitude: Double): Flow<Forecast>
}
