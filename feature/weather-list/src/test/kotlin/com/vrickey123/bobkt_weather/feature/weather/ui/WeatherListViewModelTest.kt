package com.vrickey123.bobkt_weather.feature.weather.ui

import com.vrickey123.bobkt_weather.feature.weather.api.model.CurrentWeather
import com.vrickey123.bobkt_weather.feature.weather.api.model.Forecast
import com.vrickey123.bobkt_weather.feature.weather.api.repository.WeathersRepository
import com.vrickey123.bobkt_weather.feature.weather.api.usecase.ObserveForecastUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class WeatherListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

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

    private val observeForecastUseCase = ObserveForecastUseCase(fakeRepository)

    @Test
    fun uiState_initializesWithSuccessForecast() = runTest {
        val viewModel = WeatherListViewModel(observeForecastUseCase)

        // Observe StateFlow using backgroundScope & UnconfinedTestDispatcher (WhileSubscribed 5000ms rule)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        val state = viewModel.uiState.value
        assertTrue(state is WeatherUiState.Success)

        val successState = state as WeatherUiState.Success
        assertEquals("New York", successState.forecast.locationName)
        assertEquals(8.0, successState.forecast.current.temperature, 0.1)
    }
}
