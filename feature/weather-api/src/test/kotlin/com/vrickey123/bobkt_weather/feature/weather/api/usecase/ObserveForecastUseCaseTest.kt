package com.vrickey123.bobkt_weather.feature.weather.api.usecase

import com.vrickey123.bobkt_weather.core.utils.DataError
import com.vrickey123.bobkt_weather.core.utils.Result
import com.vrickey123.bobkt_weather.feature.weather.api.model.CurrentWeather
import com.vrickey123.bobkt_weather.feature.weather.api.model.FooActionKind
import com.vrickey123.bobkt_weather.feature.weather.api.model.Forecast
import com.vrickey123.bobkt_weather.feature.weather.api.repository.WeatherRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ObserveForecastUseCaseTest {

    private val fakeRepository = object : WeatherRepository {
        override fun observeForecast(latitude: Double, longitude: Double): Flow<Result<Forecast, DataError.Local>> {
            return flowOf(
                Result.Success(
                    Forecast(
                        locationName = "New York",
                        current = CurrentWeather(temperature = 8.0, windSpeed = 21.0, weatherCode = 3),
                        hourly = emptyList(),
                        fetchedAtMillis = 1000L
                    )
                )
            )
        }

        override suspend fun refreshForecast(latitude: Double, longitude: Double): Result<Unit, DataError.Network> {
            return Result.Success(Unit)
        }

        override suspend fun performAction(
            itemId: String,
            kind: FooActionKind,
            payload: String?
        ): Result<Unit, DataError.Network> = Result.Success(Unit)
    }

    private val useCase = ObserveForecastUseCase(fakeRepository)

    @Test
    fun invoke_delegatesToRepositoryAndEmitsResultSuccess() = runTest {
        val result = useCase(latitude = 40.7143, longitude = -74.006).first()

        assertTrue(result is Result.Success)
        val forecast = (result as Result.Success).data
        assertEquals("New York", forecast.locationName)
        assertEquals(8.0, forecast.current.temperature, 0.1)
        assertEquals(21.0, forecast.current.windSpeed, 0.1)
        assertEquals(3, forecast.current.weatherCode)
    }
}
