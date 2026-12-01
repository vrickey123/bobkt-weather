package com.vrickey123.bobkt_weather.feature.weather.api.usecase

import com.vrickey123.bobkt_weather.core.utils.DataError
import com.vrickey123.bobkt_weather.core.utils.Result
import com.vrickey123.bobkt_weather.feature.weather.api.repository.WeatherRepository
import javax.inject.Inject

class RefreshForecastUseCase @Inject constructor(
    private val weatherRepository: WeatherRepository
) {
    suspend operator fun invoke(latitude: Double = 40.7143, longitude: Double = -74.006): Result<Unit, DataError.Network> {
        return weatherRepository.refreshForecast(latitude, longitude)
    }
}
