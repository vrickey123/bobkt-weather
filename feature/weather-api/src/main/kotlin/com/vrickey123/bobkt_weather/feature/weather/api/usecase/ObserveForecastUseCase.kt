package com.vrickey123.bobkt_weather.feature.weather.api.usecase

import com.vrickey123.bobkt_weather.core.utils.DataError
import com.vrickey123.bobkt_weather.core.utils.Result
import com.vrickey123.bobkt_weather.feature.weather.api.model.Forecast
import com.vrickey123.bobkt_weather.feature.weather.api.repository.WeatherRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Domain UseCase providing real-time observation of the cached forecast.
 * Zero Android imports; 100% pure Kotlin for fast JVM unit testing.
 */
class ObserveForecastUseCase @Inject constructor(
    private val weatherRepository: WeatherRepository
) {
    operator fun invoke(): Flow<Result<Forecast, DataError.Local>> =
        weatherRepository.observeForecast()
}
