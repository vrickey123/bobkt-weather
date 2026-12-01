package com.vrickey123.bobkt_weather.feature.weather.ui

import com.vrickey123.bobkt_weather.core.utils.DataError
import com.vrickey123.bobkt_weather.core.utils.Result
import com.vrickey123.bobkt_weather.feature.weather.api.model.CurrentWeather
import com.vrickey123.bobkt_weather.feature.weather.api.model.Forecast
import com.vrickey123.bobkt_weather.feature.weather.api.repository.WeatherRepository
import com.vrickey123.bobkt_weather.feature.weather.api.usecase.ObserveForecastUseCase
import com.vrickey123.bobkt_weather.feature.weather.api.usecase.RefreshForecastUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WeatherListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun uiState_initialValue_isLoading() {
        val fakeRepo = object : WeatherRepository {
            override fun observeForecast(latitude: Double, longitude: Double): Flow<Result<Forecast, DataError.Local>> = flow { }
            override suspend fun refreshForecast(latitude: Double, longitude: Double): Result<Unit, DataError.Network> = Result.Error(DataError.Network.UNKNOWN)
        }
        val viewModel = WeatherListViewModel(
            observeForecastUseCase = ObserveForecastUseCase(fakeRepo),
            refreshForecastUseCase = RefreshForecastUseCase(fakeRepo)
        )

        val initialState = viewModel.uiState.value
        assertEquals(WeatherUiState.Loading, initialState)
    }

    @Test
    fun uiState_whenUseCaseEmitsForecast_reducesSuccessState() = runTest {
        val sampleForecast = Forecast(
            locationName = "New York",
            current = CurrentWeather(temperature = 8.0, windSpeed = 21.0, weatherCode = 3),
            hourly = emptyList(),
            fetchedAtMillis = 1000L
        )
        val fakeRepo = object : WeatherRepository {
            override fun observeForecast(latitude: Double, longitude: Double): Flow<Result<Forecast, DataError.Local>> = flowOf(Result.Success(sampleForecast))
            override suspend fun refreshForecast(latitude: Double, longitude: Double): Result<Unit, DataError.Network> = Result.Success(Unit)
        }
        val viewModel = WeatherListViewModel(
            observeForecastUseCase = ObserveForecastUseCase(fakeRepo),
            refreshForecastUseCase = RefreshForecastUseCase(fakeRepo)
        )

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        val state = viewModel.uiState.value
        assertTrue(state is WeatherUiState.Success)

        val successState = state as WeatherUiState.Success
        assertEquals("New York", successState.forecast.locationName)
        assertEquals(8.0, successState.forecast.current.temperature, 0.1)
        assertFalse(successState.isRefreshing)
        assertNull(successState.syncErrorMessage)
    }

    @Test
    fun uiState_whenUseCaseEmitsLocalError_reducesErrorState() = runTest {
        val fakeRepo = object : WeatherRepository {
            override fun observeForecast(latitude: Double, longitude: Double): Flow<Result<Forecast, DataError.Local>> = flowOf(Result.Error(DataError.Local.NOT_FOUND))
            override suspend fun refreshForecast(latitude: Double, longitude: Double): Result<Unit, DataError.Network> = Result.Error(DataError.Network.NOT_FOUND)
        }
        val viewModel = WeatherListViewModel(
            observeForecastUseCase = ObserveForecastUseCase(fakeRepo),
            refreshForecastUseCase = RefreshForecastUseCase(fakeRepo)
        )

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        val state = viewModel.uiState.value
        assertTrue(state is WeatherUiState.Error)

        val errorState = state as WeatherUiState.Error
        assertEquals("NOT_FOUND", errorState.message)
    }

    @Test
    fun onRefresh_whenNetworkFails_retainsCachedForecastAndSetsSyncError() = runTest {
        val sampleForecast = Forecast(
            locationName = "New York",
            current = CurrentWeather(temperature = 8.0, windSpeed = 21.0, weatherCode = 3),
            hourly = emptyList(),
            fetchedAtMillis = 1000L
        )
        var refreshResult: Result<Unit, DataError.Network> = Result.Error(DataError.Network.NO_INTERNET)
        val fakeRepo = object : WeatherRepository {
            override fun observeForecast(latitude: Double, longitude: Double): Flow<Result<Forecast, DataError.Local>> = flowOf(Result.Success(sampleForecast))
            override suspend fun refreshForecast(latitude: Double, longitude: Double): Result<Unit, DataError.Network> = refreshResult
        }
        val viewModel = WeatherListViewModel(
            observeForecastUseCase = ObserveForecastUseCase(fakeRepo),
            refreshForecastUseCase = RefreshForecastUseCase(fakeRepo)
        )

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.onRefresh()

        val errorBannerState = viewModel.uiState.value
        assertTrue(errorBannerState is WeatherUiState.Success)
        val cachedSuccess = errorBannerState as WeatherUiState.Success
        assertEquals("New York", cachedSuccess.forecast.locationName)
        assertFalse(cachedSuccess.isRefreshing)
        assertEquals(DataError.Network.NO_INTERNET.toDisplayMessage(), cachedSuccess.syncErrorMessage)

        refreshResult = Result.Success(Unit)
        viewModel.onRefresh()

        val clearedState = viewModel.uiState.value as WeatherUiState.Success
        assertFalse(clearedState.isRefreshing)
        assertNull(clearedState.syncErrorMessage)
    }

    @Test
    fun onRefresh_whenCancelled_resetsRefreshingWithoutSettingSyncError() = runTest {
        val sampleForecast = Forecast(
            locationName = "New York",
            current = CurrentWeather(temperature = 8.0, windSpeed = 21.0, weatherCode = 3),
            hourly = emptyList(),
            fetchedAtMillis = 1000L
        )
        val fakeRepo = object : WeatherRepository {
            override fun observeForecast(latitude: Double, longitude: Double): Flow<Result<Forecast, DataError.Local>> =
                flowOf(Result.Success(sampleForecast))

            override suspend fun refreshForecast(latitude: Double, longitude: Double): Result<Unit, DataError.Network> {
                throw CancellationException("Refresh cancelled")
            }
        }
        val viewModel = WeatherListViewModel(
            observeForecastUseCase = ObserveForecastUseCase(fakeRepo),
            refreshForecastUseCase = RefreshForecastUseCase(fakeRepo)
        )

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.onRefresh()

        val state = viewModel.uiState.value as WeatherUiState.Success
        assertFalse(state.isRefreshing)
        assertNull(state.syncErrorMessage)
    }
}
