package com.vrickey123.bobkt_weather.feature.weather.api.usecase

import com.vrickey123.bobkt_weather.core.utils.DataError
import com.vrickey123.bobkt_weather.core.utils.Result
import com.vrickey123.bobkt_weather.feature.weather.api.model.CurrentWeather
import com.vrickey123.bobkt_weather.feature.weather.api.model.FooActionKind
import com.vrickey123.bobkt_weather.feature.weather.api.model.Forecast
import com.vrickey123.bobkt_weather.feature.weather.api.repository.WeatherRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ObserveForecastStaleWhileRevalidateUseCaseTest {

    private var observeCalls = 0
    private var refreshCalls = 0
    private val cachedState = MutableStateFlow<Result<Forecast, DataError.Local>?>(null)
    private var onRefreshAction: suspend () -> Result<Unit, DataError.Network> = {
        Result.Success(Unit)
    }

    private val fakeRepository = object : WeatherRepository {
        override fun observeForecast(): Flow<Result<Forecast, DataError.Local>> {
            observeCalls++
            return cachedState.filterNotNull()
        }

        override suspend fun refreshForecast(): Result<Unit, DataError.Network> {
            refreshCalls++
            return onRefreshAction()
        }

        override suspend fun performAction(
            itemId: String,
            kind: FooActionKind,
            payload: String?
        ): Result<Unit, DataError.Network> = Result.Success(Unit)
    }

    private val useCase = ObserveForecastStaleWhileRevalidateUseCase(fakeRepository)

    @Test
    fun invoke_whenStaleAndOnline_emitsStaleImmediatelyThenRevalidatesAndEmitsFresh() = runTest {
        val staleForecast = Forecast(
            locationName = "New York",
            current = CurrentWeather(temperature = 8.0, windSpeed = 21.0, weatherCode = 3),
            hourly = emptyList(),
            fetchedAtMillis = 1_000L
        )
        val freshForecast = staleForecast.copy(
            current = staleForecast.current.copy(temperature = 11.5),
            fetchedAtMillis = 100_000L
        )
        cachedState.value = Result.Success(staleForecast)
        onRefreshAction = {
            cachedState.value = Result.Success(freshForecast)
            Result.Success(Unit)
        }

        val results = useCase(
            isOnline = true,
            ttlMillis = 10_000L,
            nowMillis = { 100_000L }
        ).take(2).toList()

        assertEquals(2, results.size)
        assertEquals(8.0, (results[0] as Result.Success).data.current.temperature, 0.1)
        assertEquals(11.5, (results[1] as Result.Success).data.current.temperature, 0.1)
        assertEquals(1, observeCalls)
        assertEquals(1, refreshCalls)
    }

    @Test
    fun invoke_whenFreshAndOnline_emitsCachedWithoutRefreshing() = runTest {
        val freshForecast = Forecast(
            locationName = "New York",
            current = CurrentWeather(temperature = 8.0, windSpeed = 21.0, weatherCode = 3),
            hourly = emptyList(),
            fetchedAtMillis = 95_000L
        )
        cachedState.value = Result.Success(freshForecast)

        val results = useCase(
            isOnline = true,
            ttlMillis = 10_000L,
            nowMillis = { 100_000L }
        ).take(1).toList()

        assertEquals(1, results.size)
        assertEquals(freshForecast, (results[0] as Result.Success).data)
        assertEquals(0, refreshCalls)
    }

    @Test
    fun invoke_whenStaleAndOffline_emitsStaleAndSkipsRefresh() = runTest {
        val staleForecast = Forecast(
            locationName = "New York",
            current = CurrentWeather(temperature = 8.0, windSpeed = 21.0, weatherCode = 3),
            hourly = emptyList(),
            fetchedAtMillis = 1_000L
        )
        cachedState.value = Result.Success(staleForecast)

        val results = useCase(
            isOnline = false,
            ttlMillis = 10_000L,
            nowMillis = { 100_000L }
        ).take(1).toList()

        assertEquals(1, results.size)
        assertEquals(staleForecast, (results[0] as Result.Success).data)
        assertEquals(0, refreshCalls)
    }

    @Test
    fun invoke_whenCacheNotFoundAndOnline_triggersRefresh() = runTest {
        val freshForecast = Forecast(
            locationName = "New York",
            current = CurrentWeather(temperature = 9.0, windSpeed = 15.0, weatherCode = 0),
            hourly = emptyList(),
            fetchedAtMillis = 100_000L
        )
        cachedState.value = Result.Error(DataError.Local.NOT_FOUND)
        onRefreshAction = {
            cachedState.value = Result.Success(freshForecast)
            Result.Success(Unit)
        }

        val results = useCase(
            isOnline = true,
            ttlMillis = 10_000L,
            nowMillis = { 100_000L }
        ).take(2).toList()

        assertTrue(results[0] is Result.Error)
        assertEquals(freshForecast, (results[1] as Result.Success).data)
        assertEquals(1, refreshCalls)
    }
}
