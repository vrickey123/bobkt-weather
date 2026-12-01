package com.vrickey123.bobkt_weather.feature.weather.api.usecase

import com.vrickey123.bobkt_weather.core.utils.DataError
import com.vrickey123.bobkt_weather.core.utils.Result
import com.vrickey123.bobkt_weather.feature.weather.api.model.Forecast
import com.vrickey123.bobkt_weather.feature.weather.api.repository.WeatherRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class ObserveForecastUseCase @Inject constructor(
    private val weatherRepository: WeatherRepository
) {
    operator fun invoke(
        latitude: Double = 40.7143,
        longitude: Double = -74.006,
        isOnline: Boolean = true
    ): Flow<Result<Forecast, DataError.Local>> = flow {
        weatherRepository.observeForecast(latitude, longitude).collect { cached ->
            emit(cached)
            if (isOnline) {
                weatherRepository.refreshForecast(latitude, longitude)
            }
        }
    }
}
