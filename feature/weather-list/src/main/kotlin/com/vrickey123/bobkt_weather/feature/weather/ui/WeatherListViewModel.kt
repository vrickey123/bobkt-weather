package com.vrickey123.bobkt_weather.feature.weather.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vrickey123.bobkt_weather.core.utils.DataError
import com.vrickey123.bobkt_weather.core.utils.Result
import com.vrickey123.bobkt_weather.feature.weather.api.model.Forecast
import com.vrickey123.bobkt_weather.feature.weather.api.usecase.ObserveForecastUseCase
import com.vrickey123.bobkt_weather.feature.weather.api.usecase.RefreshForecastUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface WeatherUiState {
    data object Loading : WeatherUiState
    data class Success(
        val forecast: Forecast,
        val isRefreshing: Boolean = false,
        val syncErrorMessage: String? = null
    ) : WeatherUiState
    data class Error(
        val message: String,
        val isRefreshing: Boolean = false
    ) : WeatherUiState
}

@HiltViewModel
class WeatherListViewModel @Inject constructor(
    observeForecastUseCase: ObserveForecastUseCase,
    private val refreshForecastUseCase: RefreshForecastUseCase
) : ViewModel() {

    private val _isRefreshing = MutableStateFlow(false)
    private val _syncError = MutableStateFlow<DataError.Network?>(null)

    val uiState: StateFlow<WeatherUiState> = combine(
        observeForecastUseCase(),
        _isRefreshing,
        _syncError
    ) { result, isRefreshing, syncError ->
        when (result) {
            is Result.Success -> WeatherUiState.Success(
                forecast = result.data,
                isRefreshing = isRefreshing,
                syncErrorMessage = syncError?.toDisplayMessage()
            )
            is Result.Error -> WeatherUiState.Error(
                message = syncError?.toDisplayMessage() ?: result.error.name,
                isRefreshing = isRefreshing
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = WeatherUiState.Loading
    )

    fun onRefresh(latitude: Double = 40.7143, longitude: Double = -74.006) {
        viewModelScope.launch {
            _isRefreshing.value = true
            _syncError.value = null
            try {
                when (val result = refreshForecastUseCase(latitude, longitude)) {
                    is Result.Success -> _syncError.value = null
                    is Result.Error -> _syncError.value = result.error
                }
            } finally {
                _isRefreshing.value = false
            }
        }
    }
}

fun DataError.Network.toDisplayMessage(): String = when (this) {
    DataError.Network.NO_INTERNET -> "No internet connection. Showing cached forecast."
    DataError.Network.REQUEST_TIMEOUT -> "Request timed out. Please try again."
    DataError.Network.UNAUTHORIZED -> "Authentication required."
    DataError.Network.FORBIDDEN -> "Access denied."
    DataError.Network.NOT_FOUND -> "Forecast not found."
    DataError.Network.TOO_MANY_REQUESTS -> "Too many requests. Please try again later."
    DataError.Network.SERVER_ERROR -> "Server error. Please try again later."
    DataError.Network.SERIALIZATION -> "Unable to parse weather data."
    DataError.Network.BAD_INPUT -> "Invalid location coordinates."
    DataError.Network.UNKNOWN -> "Unable to refresh forecast."
}
