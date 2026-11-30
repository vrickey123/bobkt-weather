package com.vrickey123.bobkt_weather.feature.weather.api.usecase

import com.vrickey123.bobkt_weather.feature.weather.api.model.Forecast
import com.vrickey123.bobkt_weather.feature.weather.api.repository.WeathersRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveForecastUseCase @Inject constructor(
    private val weathersRepository: WeathersRepository
) {
    operator fun invoke(latitude: Double = 40.7143, longitude: Double = -74.006): Flow<Forecast> {
        return weathersRepository.observeForecast(latitude, longitude)
    }
}
