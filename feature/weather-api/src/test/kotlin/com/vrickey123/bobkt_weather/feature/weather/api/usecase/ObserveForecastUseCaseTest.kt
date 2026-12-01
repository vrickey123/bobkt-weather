package com.vrickey123.bobkt_weather.feature.weather.api.usecase

import com.vrickey123.bobkt_weather.core.utils.DataError
import com.vrickey123.bobkt_weather.core.utils.Result
import com.vrickey123.bobkt_weather.feature.weather.api.model.CurrentWeather
import com.vrickey123.bobkt_weather.feature.weather.api.model.FooActionKind
import com.vrickey123.bobkt_weather.feature.weather.api.model.Forecast
import com.vrickey123.bobkt_weather.feature.weather.api.repository.WeatherRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ObserveForecastUseCaseTest {

    private var repositoryResult: Result<Forecast, DataError.Local> = Result.Success(
        Forecast(
            locationName = "New York",
            current = CurrentWeather(temperature = 8.0, windSpeed = 21.0, weatherCode = 3),
            hourly = emptyList(),
            fetchedAtMillis = 1_000L
        )
    )

    private val fakeRepository = object : WeatherRepository {
        override fun observeForecast(): Flow<Result<Forecast, DataError.Local>> =
            flowOf(repositoryResult)

        override suspend fun refreshForecast(): Result<Unit, DataError.Network> =
            Result.Success(Unit)

        override suspend fun performAction(
            itemId: String,
            kind: FooActionKind,
            payload: String?
        ): Result<Unit, DataError.Network> = Result.Success(Unit)
    }

    private val useCase = ObserveForecastUseCase(fakeRepository)

    @Test
    fun invoke_delegatesToRepositoryAndEmitsResultSuccess() = runTest {
        val results = useCase().toList()

        assertEquals(1, results.size)
        assertTrue(results[0] is Result.Success)
        val forecast = (results[0] as Result.Success).data
        assertEquals("New York", forecast.locationName)
        assertEquals(8.0, forecast.current.temperature, 0.1)
    }

    @Test
    fun invoke_whenCacheMissing_propagatesLocalError() = runTest {
        repositoryResult = Result.Error(DataError.Local.NOT_FOUND)

        val results = useCase().toList()

        assertEquals(listOf(Result.Error(DataError.Local.NOT_FOUND)), results)
    }
}
