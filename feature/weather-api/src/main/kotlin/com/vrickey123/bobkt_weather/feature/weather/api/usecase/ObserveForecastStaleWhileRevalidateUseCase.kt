package com.vrickey123.bobkt_weather.feature.weather.api.usecase

import com.vrickey123.bobkt_weather.core.utils.DataError
import com.vrickey123.bobkt_weather.core.utils.Result
import com.vrickey123.bobkt_weather.feature.weather.api.model.Forecast
import com.vrickey123.bobkt_weather.feature.weather.api.repository.WeatherRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class ObserveForecastStaleWhileRevalidateUseCase @Inject constructor(
    private val weatherRepository: WeatherRepository
) {
    /**
     * Emits cached forecast data immediately regardless of age, and kicks off a background
     * refresh only when the device is online and the cache is missing or past [ttlMillis].
     */
    operator fun invoke(
        isOnline: Boolean = true,
        ttlMillis: Long = DEFAULT_TTL_MILLIS,
        nowMillis: () -> Long = System::currentTimeMillis
    ): Flow<Result<Forecast, DataError.Local>> = flow {
        var hasAttemptedRefresh = false // Prevents refresh -> Result.Error calling refresh in a loop
        weatherRepository.observeForecast().collect { cached ->
            emit(cached)

            val isStale = when (cached) {
                is Result.Success -> (nowMillis() - cached.data.fetchedAtMillis) >= ttlMillis
                is Result.Error -> cached.error == DataError.Local.NOT_FOUND
            }

            if (isStale && isOnline && hasAttemptedRefresh.not()) {
                hasAttemptedRefresh = true
                weatherRepository.refreshForecast()
            }
        }
    }

    companion object {
        const val DEFAULT_TTL_MILLIS: Long = 15 * 60 * 1000L // 15 minutes
    }
}
