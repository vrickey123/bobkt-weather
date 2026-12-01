# Feature Plan: Pull-to-Refresh & Discriminated `WeatherUiState` in Weather List

This document outlines the architectural plan to add Material 3 Pull-to-Refresh, `NetworkObserver`-backed offline detection (`isRefreshing` / `isOffline`), state-driven offline snackbar messages, optimistic like actions (`onLikeClicked` + `PerformFooActionUseCase`), and a discriminated `WeatherUiState` (`Live`, `Cached`, `Offline`, `Empty`) to `WeatherListViewModel` and `WeatherListScreen`.

References:
- Discriminated `WeatherUiState` pattern: `agents/skills/bobkt-compose-agent-skills/data-repository/references/error_modeling.md` (Section 3: *"Discriminated `UiState` (Honest Freshness & Offline Handling)"*)
- ViewModel `isRefreshing`, `isOffline`, and `onLikeClicked` pattern: `agents/skills/bobkt-compose-agent-skills/ui-viewmodel/assets/FooListViewModelTemplate.md`
- Optimistic action UseCase pattern: `agents/skills/bobkt-compose-agent-skills/domain-usecase/assets/PerformFooActionUseCaseTemplate.md`
- State-driven UI events / snackbars: [Android UI Layer — UI events](https://developer.android.com/topic/architecture/ui-layer/events)

---

## 1. Domain UseCases & Model (`:feature:weather-api` & `:feature:weather-data`)
**`RefreshForecastUseCase.kt`** (existing)
- Injects `WeatherRepository`.
- `suspend operator fun invoke(latitude: Double = 40.7143, longitude: Double = -74.006): Result<Unit, DataError.Network>`
- Delegates directly to `weatherRepository.refreshForecast(latitude, longitude)`.

**`ObserveForecastUseCase.kt`** (existing)
- Continues exposing `Flow<Result<Forecast, DataError.Local>>` from `WeatherRepository` as the single source of truth.

**`PerformFooActionUseCase.kt`** (new, following `PerformFooActionUseCaseTemplate.md`)
- Add `FooActionKind` (`LIKE`, `UNLIKE`, `COMMENT`) in `:feature:weather-api` (`model/FooActionKind.kt`).
- Add `suspend fun performAction(itemId: String, kind: FooActionKind, payload: String? = null): Result<Unit, DataError.Network>` to `WeatherRepository` (and implement in `OfflineFirstWeatherRepository` with atomic local cache + `OutboxActionDao` write and `OutboxDispatcher.kick()`).
- Create `PerformFooActionUseCase` in `:feature:weather-api` injecting `WeatherRepository`:
  - `suspend operator fun invoke(itemId: String, kind: FooActionKind, payload: String? = null): Result<Unit, DataError.Network>`
  - Validates `COMMENT` payloads and delegates to `weatherRepository.performAction(itemId = itemId, kind = kind, payload = payload)`.

---

## 2. String Resources (`:feature:weather-list`)
**`feature/weather-list/src/main/res/values/strings.xml`**
- Add the offline snackbar string resource so `WeatherListViewModel` remains free of `Context`:
  ```xml
  <resources>
      <string name="offline_reconnect_message">Offline. Please reconnect.</string>
  </resources>
  ```

---

## 3. Discriminated `WeatherUiState` & ViewModel (`:feature:weather-list`)
**`WeatherListViewModel.kt`**

### Design Notes
- **Discriminated `WeatherUiState` (`error_modeling.md`):** Updates `WeatherUiState` from (`Loading`, `Success`, `Error`) to (`Live`, `Cached`, `Offline`, `Empty`).
  - **`Live`**: Forecast is available and online without an active refresh.
  - **`Cached`**: Cached forecast is shown while refreshing/revalidating (`refreshing: Boolean`).
  - **`Offline`**: Cached forecast is shown when offline (`isOffline == true`). Avoids showing a loading spinner (*"a spinner is a promise that data is coming — offline it's a broken one"*), and carries an optional `snackbarMessage: UserMessage?`.
  - **`Empty`**: No cached forecast exists (e.g., `Result.Error(DataError.Local.NOT_FOUND)` on first run).
- **State-Driven Snackbar Message:** Uses `UserMessage(id, @StringRes messageResId)` backed by `R.string.offline_reconnect_message`. A new `UserMessage` is emitted when transitioning offline (or when `onRefresh()` / `onLikeClicked()` fails with `DataError.Network.NO_INTERNET`) and cleared via `onSnackbarMessageShown(messageId)` after the UI shows the snackbar, preventing duplicate snackbars on rotation or forecast updates.
- **`isRefreshing`, `isOffline`, and `onLikeClicked` (`FooListViewModelTemplate.md`):**
  - Injects `ObserveForecastUseCase`, `RefreshForecastUseCase`, `PerformFooActionUseCase`, and `NetworkObserver` (from `:core:network`).
  - Tracks `private val isRefreshing = MutableStateFlow(false)` and exposes `val isOffline: StateFlow<Boolean>` via `networkObserver.isOnline.map { isOnline -> !isOnline }` with `SharingStarted.WhileSubscribed(5_000)`.
  - Combines `observeForecastUseCase()`, `isRefreshing`, `isOffline`, and `offlineMessage` into `uiState` using `SharingStarted.WhileSubscribed(5_000)`.
  - Uses `try / finally` in `onRefresh()` so `CancellationException` propagates naturally while `isRefreshing` resets cleanly.
  - Adds `onLikeClicked(itemId: String)` delegating to `performFooActionUseCase(itemId = itemId, kind = FooActionKind.LIKE)` per `FooListViewModelTemplate.md`.

### Complete `WeatherListViewModel.kt` Implementation
```kotlin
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
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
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
    networkObserver: NetworkObserver
) : ViewModel() {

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
     * SharingStarted.WhileSubscribed(5_000) keeps upstream cold Room Flow active across
     * rotation/config changes for 5 seconds before cancelling to conserve battery.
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
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = WeatherUiState.Empty
    )

    fun onRefresh(latitude: Double = 40.7143, longitude: Double = -74.006) {
        viewModelScope.launch {
            isRefreshing.value = true
            try {
                // Returns typed Result; network errors are handled at the repository boundary
                val result = refreshForecastUseCase(latitude, longitude)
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
```

---

## 4. UI Composition (`:feature:weather-list`)
**`WeatherListScreen.kt`**

### Route & Screen Signature
- In `WeatherListRoute`, collect `uiState` via `collectAsStateWithLifecycle()`.
- Pass `uiState: WeatherUiState`, `onRefresh: () -> Unit`, `onLikeClick: (String) -> Unit`, and `onSnackbarMessageShown: (Long) -> Unit` into `WeatherListScreen` (wiring `viewModel::onRefresh`, `viewModel::onLikeClicked`, and `viewModel::onSnackbarMessageShown`).
  - When `uiState is WeatherUiState.Offline`, ensure `PullToRefreshBox` `isRefreshing` is `false` so no spinner is shown while offline.

### Pull-to-Refresh Container & State-Driven Snackbar
- Host a `val snackbarHostState = remember { SnackbarHostState() }` inside `WeatherListScreen` (using a root `Box(modifier = modifier.fillMaxSize())` with `SnackbarHost(hostState = snackbarHostState, modifier = Modifier.align(Alignment.BottomCenter))`, avoiding a nested `Scaffold` since `MainActivity` owns the top-level `Scaffold`).
- Resolve and consume `UserMessage` via `stringResource`:
  ```kotlin
  val snackbarMessage = (uiState as? WeatherUiState.Offline)?.snackbarMessage
  val messageText = snackbarMessage?.let { stringResource(it.messageResId) }
  LaunchedEffect(snackbarMessage?.id) {
      if (snackbarMessage != null && messageText != null) {
          snackbarHostState.showSnackbar(messageText)
          onSnackbarMessageShown(snackbarMessage.id)
      }
  }
  ```
- Wrap screen content in `androidx.compose.material3.pulltorefresh.PullToRefreshBox`:
  - `isRefreshing = (uiState as? WeatherUiState.Cached)?.refreshing == true` (and `false` for `WeatherUiState.Offline` / `WeatherUiState.Live`).
  - `onRefresh = onRefresh`.

### State Rendering
- **`WeatherUiState.Offline`**:
  - Displays the cached `WeatherContent(forecast = uiState.forecast)` inside a vertically scrollable `Column` so cached data and `fetchedAt` timestamp remain visible while `snackbarMessage` drives the `"Offline. Please reconnect."` snackbar.
- **`WeatherUiState.Live`**:
  - Render `WeatherContent(forecast = uiState.forecast)` inside a vertically scrollable `Column`.
- **`WeatherUiState.Cached`**:
  - Render `WeatherContent(forecast = uiState.forecast)` inside a vertically scrollable `Column` while `PullToRefreshBox` reflects `uiState.refreshing`.
- **`WeatherUiState.Empty`**:
  - Render a vertically scrollable full-size container (`Modifier.fillMaxSize().verticalScroll(rememberScrollState())`) so the pull-to-refresh gesture remains active on an empty screen.
  - Display a centered message saying `"Pull to refresh for your forecast"` (e.g., via `Box(..., contentAlignment = Alignment.Center)` or `EmptyState(message = "Pull to refresh for your forecast")`).

---

## 5. Tests (`:feature:weather-list`)

**`WeatherListViewModelTest.kt`**
- Verify `uiState` emits `WeatherUiState.Empty` when `observeForecastUseCase` emits `Result.Error(DataError.Local.NOT_FOUND)`.
- Verify `uiState` emits `WeatherUiState.Live(forecast)` when `observeForecastUseCase` emits `Result.Success` and `networkObserver.isOnline` is `true`.
- Verify `uiState` emits `WeatherUiState.Cached(forecast, refreshing = true)` while `onRefresh()` is in flight and transitions back to `WeatherUiState.Live(forecast)` in `finally`.
- Verify `isOffline` becomes `true` and `uiState` transitions to `WeatherUiState.Offline(forecast, snackbarMessage)` with `R.string.offline_reconnect_message` when `networkObserver.isOnline` emits `false` with cached data.
- Verify `onSnackbarMessageShown(messageId)` clears `snackbarMessage` on `WeatherUiState.Offline` so it is not re-emitted on subsequent state updates.
- Verify `onLikeClicked(itemId)` delegates to `PerformFooActionUseCase(itemId, FooActionKind.LIKE)` and emits `offlineMessage` when returning `DataError.Network.NO_INTERNET`.
- Verify `Result.Error` during `onRefresh()` reliably resets `isRefreshing` to `false` (and sets `offlineMessage` on `NO_INTERNET`), and coroutine cancellation resets `isRefreshing` in `finally` without swallowing `CancellationException`.

**`WeatherListScreenComposeTest.kt`**
- Verify `WeatherUiState.Live` displays location name, temperature, wind speed, and hourly forecast.
- Verify `WeatherUiState.Offline` with a `UserMessage(messageResId = R.string.offline_reconnect_message)` displays cached forecast content, shows the `"Offline. Please reconnect."` snackbar, and invokes `onSnackbarMessageShown(id)`.
- Verify `WeatherUiState.Empty` displays the centered message `"Pull to refresh for your forecast"`.
