package com.vrickey123.bobkt_weather.feature.weather.api.usecase

import com.vrickey123.bobkt_weather.feature.weather.api.model.CurrentWeather
import com.vrickey123.bobkt_weather.feature.weather.api.model.Forecast
import com.vrickey123.bobkt_weather.feature.weather.api.repository.WeathersRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ObserveForecastUseCaseTest {

    private val fakeRepository = object : WeathersRepository {
        override fun observeForecast(latitude: Double, longitude: Double): Flow<Forecast> {
            return flowOf(
                Forecast(
                    locationName = "New York",
                    current = CurrentWeather(temperature = 8.0, windSpeed = 21.0, weatherCode = 3),
                    hourly = emptyList(),
                    fetchedAtMillis = 1000L
                )
            )
        }
    }

    private val useCase = ObserveForecastUseCase(fakeRepository)

    @Test
    fun invoke_delegatesToRepositoryAndEmitsForecast() = runTest {
        val forecast = useCase(latitude = 40.7143, longitude = -74.006).first()

        assertEquals("New York", forecast.locationName)
        assertEquals(8.0, forecast.current.temperature, 0.1)
        assertEquals(21.0, forecast.current.windSpeed, 0.1)
        assertEquals(3, forecast.current.weatherCode)
    }
}
