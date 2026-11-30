package com.vrickey123.bobkt_weather.feature.weather.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vrickey123.bobkt_weather.feature.weather.api.model.Forecast
import com.vrickey123.bobkt_weather.feature.weather.api.repository.WeathersRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.catch
import javax.inject.Inject

sealed interface WeatherUiState {
    data object Loading : WeatherUiState
    data class Success(val forecast: Forecast) : WeatherUiState
    data class Error(val message: String) : WeatherUiState
}

@HiltViewModel
class WeatherListViewModel @Inject constructor(
    private val weathersRepository: WeathersRepository
) : ViewModel() {

    val uiState: StateFlow<WeatherUiState> = weathersRepository.observeForecast(40.7143, -74.006)
        .map { forecast -> WeatherUiState.Success(forecast) as WeatherUiState }
        .catch { emit(WeatherUiState.Error(it.message ?: "Unknown error")) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = WeatherUiState.Loading
        )
}
