package com.vrickey123.bobkt_weather.feature.weather.ui

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vrickey123.bobkt_weather.core.network.observer.NetworkObserver
import com.vrickey123.bobkt_weather.core.utils.DataError
import com.vrickey123.bobkt_weather.core.utils.Result
import com.vrickey123.bobkt_weather.feature.weather.api.model.FooActionKind
import com.vrickey123.bobkt_weather.feature.weather.api.model.Forecast
import com.vrickey123.bobkt_weather.feature.weather.api.usecase.ObserveForecastUseCase
import com.vrickey123.bobkt_weather.feature.weather.api.usecase.PerformFooActionUseCase
import com.vrickey123.bobkt_weather.feature.weather.api.usecase.RefreshForecastUseCase
import com.vrickey123.bobkt_weather.feature.weather.list.R
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class UserMessage(
    val id: Long = UUID.randomUUID().mostSignificantBits,
    @StringRes val messageResId: Int
)

sealed interface WeatherUiState {
    data class Live(val forecast: Forecast) : WeatherUiState // fresh, online
    data class Cached(val forecast: Forecast, val refreshing: Boolean) : WeatherUiState
    data class Offline(
        val forecast: Forecast,
        val snackbarMessage: UserMessage? = null
    ) : WeatherUiState // cached, no network
    data object Empty : WeatherUiState // no cache, no network
}

@HiltViewModel
class WeatherListViewModel @Inject constructor(
    observeForecastUseCase: ObserveForecastUseCase,
    private val refreshForecastUseCase: RefreshForecastUseCase,
    private val performFooActionUseCase: PerformFooActionUseCase,
    private val networkObserver: NetworkObserver
) : ViewModel() {

    private var initialRefresh = true
    private val isRefreshing = MutableStateFlow(false)
    private val offlineMessage = MutableStateFlow<UserMessage?>(null)

    // Drives offline handling (Return Zero DD4)
    val isOffline: StateFlow<Boolean> = networkObserver.isOnline
        .map { isOnline -> !isOnline }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false
        )

    init {
        // Emit a new UserMessage when transitioning offline; clear it when back online
        networkObserver.isOnline
            .map { isOnline -> !isOnline }
            .onEach { offline ->
                offlineMessage.value = if (offline) {
                    UserMessage(messageResId = R.string.offline_reconnect_message)
                } else {
                    null
                }
            }
            .launchIn(viewModelScope)
    }

    /**
     * Hot StateFlow holding the screen state.
     * Triggers a one-shot initial refresh lazily on first UI subscription via [onStart]
     * when online, and uses SharingStarted.WhileSubscribed(5_000) to keep upstream Room
     * collection alive across rotation/config changes for 5 seconds.
     */
    val uiState: StateFlow<WeatherUiState> = combine(
        observeForecastUseCase(),
        isRefreshing,
        isOffline,
        offlineMessage
    ) { result, refreshing, offline, message ->
        when (result) {
            is Result.Success -> when {
                offline -> WeatherUiState.Offline(
                    forecast = result.data,
                    snackbarMessage = message
                )
                refreshing -> WeatherUiState.Cached(
                    forecast = result.data,
                    refreshing = true
                )
                else -> WeatherUiState.Live(forecast = result.data)
            }
            is Result.Error -> WeatherUiState.Empty
        }
    }
        .onStart {
            if (initialRefresh) {
                initialRefresh = false
                if (networkObserver.isOnline.first()) {
                    onRefresh()
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = WeatherUiState.Empty
        )

    fun onRefresh() {
        viewModelScope.launch {
            isRefreshing.value = true
            try {
                // Returns typed Result; network errors are handled at the repository boundary
                val result = refreshForecastUseCase()
                if (result is Result.Error && result.error == DataError.Network.NO_INTERNET) {
                    offlineMessage.value = UserMessage(
                        messageResId = R.string.offline_reconnect_message
                    )
                }
            } finally {
                // Always reset refreshing state while letting CancellationException propagate
                isRefreshing.value = false
            }
        }
    }

    fun onLikeClicked(itemId: String) {
        viewModelScope.launch {
            // Optimistic update executes in <16ms via Repository + Outbox (DD3)
            when (val result = performFooActionUseCase(itemId = itemId, kind = FooActionKind.LIKE)) {
                is Result.Success -> Unit
                is Result.Error -> {
                    if (result.error == DataError.Network.NO_INTERNET) {
                        offlineMessage.value = UserMessage(
                            messageResId = R.string.offline_reconnect_message
                        )
                    }
                }
            }
        }
    }

    // Called by the UI after SnackbarHostState.showSnackbar() completes
    fun onSnackbarMessageShown(messageId: Long) {
        offlineMessage.update { current ->
            if (current?.id == messageId) null else current
        }
    }
}
