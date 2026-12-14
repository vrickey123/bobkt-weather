package com.vrickey123.bobkt_weather.feature.weather.ui

import com.vrickey123.bobkt_weather.core.network.observer.NetworkObserver
import com.vrickey123.bobkt_weather.core.ui.R
import com.vrickey123.bobkt_weather.core.utils.DataError
import com.vrickey123.bobkt_weather.core.utils.Result
import com.vrickey123.bobkt_weather.feature.weather.api.model.CurrentWeather
import com.vrickey123.bobkt_weather.feature.weather.api.model.FooActionKind
import com.vrickey123.bobkt_weather.feature.weather.api.model.Forecast
import com.vrickey123.bobkt_weather.feature.weather.api.repository.WeatherRepository
import com.vrickey123.bobkt_weather.feature.weather.api.usecase.ObserveForecastUseCase
import com.vrickey123.bobkt_weather.feature.weather.api.usecase.PerformFooActionUseCase
import com.vrickey123.bobkt_weather.feature.weather.api.usecase.RefreshForecastUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WeatherListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val sampleForecast = Forecast(
        locationName = "New York",
        current = CurrentWeather(temperature = 8.0, windSpeed = 21.0, weatherCode = 3),
        hourly = emptyList(),
        fetchedAtMillis = 1000L
    )

    @Test
    fun uiState_initialValue_isEmpty() {
        val fakeRepo = FakeWeatherRepository(observeFlow = flow { })
        val viewModel = createViewModel(fakeRepo, FakeNetworkObserver(initiallyOnline = true))

        assertEquals(WeatherUiState.Empty, viewModel.uiState.value)
    }

    @Test
    fun uiState_whenObserveEmitsLocalNotFoundError_emitsEmpty() = runTest {
        val fakeRepo = FakeWeatherRepository(
            observeFlow = flowOf(Result.Error(DataError.Local.NOT_FOUND))
        )
        val viewModel = createViewModel(fakeRepo, FakeNetworkObserver(initiallyOnline = true))

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        assertEquals(WeatherUiState.Empty, viewModel.uiState.value)
    }

    @Test
    fun uiState_whenObserveEmitsSuccessAndOnline_emitsLive() = runTest {
        val fakeRepo = FakeWeatherRepository(
            observeFlow = flowOf(Result.Success(sampleForecast))
        )
        val viewModel = createViewModel(fakeRepo, FakeNetworkObserver(initiallyOnline = true))

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        assertEquals(WeatherUiState.Live(sampleForecast), viewModel.uiState.value)
    }

    @Test
    fun onRefresh_emitsCachedRefreshingTrue_thenReturnsToLiveInFinally() = runTest {
        var refreshCalls = 0
        val refreshGate = CompletableDeferred<Result<Unit, DataError.Network>>()
        val fakeRepo = FakeWeatherRepository(
            observeFlow = flowOf(Result.Success(sampleForecast)),
            onRefresh = {
                refreshCalls++
                if (refreshCalls >= 2) refreshGate.await() else Result.Success(Unit)
            }
        )
        val viewModel = createViewModel(fakeRepo, FakeNetworkObserver(initiallyOnline = true))

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        assertEquals(1, refreshCalls)
        assertEquals(WeatherUiState.Live(sampleForecast), viewModel.uiState.value)

        viewModel.onRefresh()
        assertEquals(
            WeatherUiState.Cached(forecast = sampleForecast, refreshing = true),
            viewModel.uiState.value
        )

        refreshGate.complete(Result.Success(Unit))
        assertEquals(WeatherUiState.Live(sampleForecast), viewModel.uiState.value)
    }

    @Test
    fun isOffline_transitionsUiStateToOfflineWithSnackbar_andClearsOnMessageShown() = runTest {
        val fakeRepo = FakeWeatherRepository(
            observeFlow = flowOf(Result.Success(sampleForecast))
        )
        val networkObserver = FakeNetworkObserver(initiallyOnline = true)
        val viewModel = createViewModel(fakeRepo, networkObserver)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.isOffline.collect()
        }

        assertFalse(viewModel.isOffline.value)
        assertEquals(WeatherUiState.Live(sampleForecast), viewModel.uiState.value)

        networkObserver.setOnline(false)
        assertTrue(viewModel.isOffline.value)

        val offlineState = viewModel.uiState.value
        assertTrue(offlineState is WeatherUiState.Offline)
        val offline = offlineState as WeatherUiState.Offline
        assertEquals(sampleForecast, offline.forecast)
        assertNotNull(offline.snackbarMessage)
        assertEquals(R.string.error_no_internet, offline.snackbarMessage?.messageResId)

        val messageId = offline.snackbarMessage!!.id
        viewModel.onSnackbarMessageShown(messageId)

        val clearedOffline = viewModel.uiState.value as WeatherUiState.Offline
        assertNull(clearedOffline.snackbarMessage)
    }

    @Test
    fun onLikeClicked_delegatesToPerformFooActionUseCase_andMapsErrorViaToStringRes() = runTest {
        var actionResult: Result<Unit, DataError.Network> = Result.Success(Unit)
        val fakeRepo = FakeWeatherRepository(
            observeFlow = flowOf(Result.Success(sampleForecast)),
            onPerformAction = { actionResult }
        )
        val networkObserver = FakeNetworkObserver(initiallyOnline = true)
        val viewModel = createViewModel(fakeRepo, networkObserver)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        actionResult = Result.Error(DataError.Network.REQUEST_TIMEOUT)
        viewModel.onLikeClicked("nyc")

        assertEquals(listOf(Triple("nyc", FooActionKind.LIKE, null)), fakeRepo.performedActions)
        val liveAfterLike = viewModel.uiState.value as WeatherUiState.Live
        assertEquals(sampleForecast, liveAfterLike.forecast)
        assertEquals(R.string.error_timeout, liveAfterLike.snackbarMessage?.messageResId)
    }

    @Test
    fun onRefresh_whenNetworkErrorOrCancelled_resetsRefreshingInFinallyAndHandlesNoInternet() = runTest {
        var refreshResult: Result<Unit, DataError.Network> = Result.Error(DataError.Network.NO_INTERNET)
        var shouldCancel = false
        val fakeRepo = FakeWeatherRepository(
            observeFlow = flowOf(Result.Success(sampleForecast)),
            onRefresh = {
                if (shouldCancel) throw CancellationException("Refresh cancelled")
                refreshResult
            }
        )
        val networkObserver = FakeNetworkObserver(initiallyOnline = false)
        val viewModel = createViewModel(fakeRepo, networkObserver)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        // Clear initial offline snackbar before testing onRefresh NO_INTERNET
        val initialOffline = viewModel.uiState.value as WeatherUiState.Offline
        initialOffline.snackbarMessage?.let { viewModel.onSnackbarMessageShown(it.id) }

        viewModel.onRefresh()
        val offlineAfterError = viewModel.uiState.value as WeatherUiState.Offline
        assertEquals(R.string.error_no_internet, offlineAfterError.snackbarMessage?.messageResId)

        // Coming back online clears error_no_internet; verify cancellation resets refreshing cleanly
        networkObserver.setOnline(true)
        shouldCancel = true
        viewModel.onRefresh()

        assertEquals(WeatherUiState.Live(sampleForecast), viewModel.uiState.value)
    }

    @Test
    fun onRefresh_whenOnlineFailsWithServerError_keepsLiveForecastWithSnackbar() = runTest {
        var refreshCalls = 0
        val fakeRepo = FakeWeatherRepository(
            observeFlow = flowOf(Result.Success(sampleForecast)),
            onRefresh = {
                refreshCalls++
                if (refreshCalls >= 2) {
                    Result.Error(DataError.Network.SERVER_ERROR)
                } else {
                    Result.Success(Unit)
                }
            }
        )
        val viewModel = createViewModel(fakeRepo, FakeNetworkObserver(initiallyOnline = true))

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.onRefresh()

        val liveState = viewModel.uiState.value as WeatherUiState.Live
        assertEquals(sampleForecast, liveState.forecast)
        assertEquals(R.string.error_server, liveState.snackbarMessage?.messageResId)
    }

    @Test
    fun onRefresh_whileSnackbarActive_preservesSnackbarInCachedState() = runTest {
        var refreshCalls = 0
        val refreshGate = CompletableDeferred<Result<Unit, DataError.Network>>()
        val fakeRepo = FakeWeatherRepository(
            observeFlow = flowOf(Result.Success(sampleForecast)),
            onRefresh = {
                refreshCalls++
                when (refreshCalls) {
                    1 -> Result.Success(Unit)
                    2 -> Result.Error(DataError.Network.SERVER_ERROR)
                    else -> refreshGate.await()
                }
            }
        )
        val viewModel = createViewModel(fakeRepo, FakeNetworkObserver(initiallyOnline = true))

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.onRefresh()
        val activeMessage = (viewModel.uiState.value as WeatherUiState.Live).snackbarMessage
        assertNotNull(activeMessage)
        assertEquals(R.string.error_server, activeMessage?.messageResId)

        viewModel.onRefresh()
        val cachedState = viewModel.uiState.value as WeatherUiState.Cached
        assertTrue(cachedState.refreshing)
        assertEquals(activeMessage, cachedState.snackbarMessage)

        refreshGate.complete(Result.Success(Unit))
        assertEquals(activeMessage, (viewModel.uiState.value as WeatherUiState.Live).snackbarMessage)
    }

    @Test
    fun onSnackbarMessageShown_withStaleId_preservesNewerMessage() = runTest {
        var refreshResult: Result<Unit, DataError.Network> = Result.Success(Unit)
        val fakeRepo = FakeWeatherRepository(
            observeFlow = flowOf(Result.Success(sampleForecast)),
            onRefresh = { refreshResult }
        )
        val viewModel = createViewModel(fakeRepo, FakeNetworkObserver(initiallyOnline = true))

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        refreshResult = Result.Error(DataError.Network.SERVER_ERROR)
        viewModel.onRefresh()
        val firstMessage = (viewModel.uiState.value as WeatherUiState.Live).snackbarMessage!!

        refreshResult = Result.Error(DataError.Network.REQUEST_TIMEOUT)
        viewModel.onRefresh()
        val secondMessage = (viewModel.uiState.value as WeatherUiState.Live).snackbarMessage!!
        assertNotEquals(firstMessage.id, secondMessage.id)

        // Dismissing the superseded message must not wipe the newer message
        viewModel.onSnackbarMessageShown(firstMessage.id)
        assertEquals(secondMessage, (viewModel.uiState.value as WeatherUiState.Live).snackbarMessage)

        viewModel.onSnackbarMessageShown(secondMessage.id)
        assertNull((viewModel.uiState.value as WeatherUiState.Live).snackbarMessage)
    }

    @Test
    fun onRefresh_consecutiveIdenticalErrors_emitDistinctMessageIds() = runTest {
        var refreshResult: Result<Unit, DataError.Network> = Result.Success(Unit)
        val fakeRepo = FakeWeatherRepository(
            observeFlow = flowOf(Result.Success(sampleForecast)),
            onRefresh = { refreshResult }
        )
        val viewModel = createViewModel(fakeRepo, FakeNetworkObserver(initiallyOnline = true))

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        refreshResult = Result.Error(DataError.Network.SERVER_ERROR)
        viewModel.onRefresh()
        val firstMessage = (viewModel.uiState.value as WeatherUiState.Live).snackbarMessage!!

        viewModel.onRefresh()
        val secondMessage = (viewModel.uiState.value as WeatherUiState.Live).snackbarMessage!!

        assertEquals(R.string.error_server, firstMessage.messageResId)
        assertEquals(R.string.error_server, secondMessage.messageResId)
        assertNotEquals(firstMessage.id, secondMessage.id)
    }

    @Test
    fun networkObserver_subscribesLazily_andReconnectPreservesNonOfflineError() = runTest {
        var refreshResult: Result<Unit, DataError.Network> = Result.Success(Unit)
        val fakeRepo = FakeWeatherRepository(
            observeFlow = flowOf(Result.Success(sampleForecast)),
            onRefresh = { refreshResult }
        )
        val networkObserver = FakeNetworkObserver(initiallyOnline = false)
        val viewModel = createViewModel(fakeRepo, networkObserver)

        // No eager init {} collection of networkObserver before UI subscribes
        assertEquals(0, networkObserver.subscriptionCount)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        assertEquals(R.string.error_no_internet, (viewModel.uiState.value as WeatherUiState.Offline).snackbarMessage?.messageResId)

        // Trigger a non-offline error while offline, then reconnect: server error must be preserved
        refreshResult = Result.Error(DataError.Network.SERVER_ERROR)
        viewModel.onRefresh()
        assertEquals(R.string.error_server, (viewModel.uiState.value as WeatherUiState.Offline).snackbarMessage?.messageResId)

        networkObserver.setOnline(true)
        val liveAfterReconnect = viewModel.uiState.value as WeatherUiState.Live
        assertEquals(R.string.error_server, liveAfterReconnect.snackbarMessage?.messageResId)
    }

    @Test
    fun uiState_whenNetworkObserverSuspends_stillEmitsCachedForecastImmediately() = runTest {
        val fakeRepo = FakeWeatherRepository(
            observeFlow = flowOf(Result.Success(sampleForecast))
        )
        val suspendingObserver = object : NetworkObserver {
            override val isOnline: Flow<Boolean> = flow { awaitCancellation() }
        }
        val viewModel = createViewModel(fakeRepo, suspendingObserver)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        // Non-blocking .onStart must not stall cached Room/L1 emission while awaiting isOnline.first()
        assertEquals(WeatherUiState.Live(sampleForecast), viewModel.uiState.value)
    }

    @Test
    fun uiState_whenInitiallyOffline_skipsInitialRefresh() = runTest {
        var refreshCount = 0
        val fakeRepo = FakeWeatherRepository(
            observeFlow = flowOf(Result.Success(sampleForecast)),
            onRefresh = {
                refreshCount++
                Result.Success(Unit)
            }
        )
        val networkObserver = FakeNetworkObserver(initiallyOnline = false)
        val viewModel = createViewModel(fakeRepo, networkObserver)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        val initialState = viewModel.uiState.value
        assertTrue(initialState is WeatherUiState.Offline)
        assertEquals(sampleForecast, (initialState as WeatherUiState.Offline).forecast)
        assertEquals(0, refreshCount)

        networkObserver.setOnline(true)
        assertEquals(WeatherUiState.Live(sampleForecast), viewModel.uiState.value)
        assertEquals(0, refreshCount)
    }

    private fun createViewModel(
        repo: FakeWeatherRepository,
        networkObserver: NetworkObserver
    ): WeatherListViewModel = WeatherListViewModel(
        observeForecastUseCase = ObserveForecastUseCase(repo),
        refreshForecastUseCase = RefreshForecastUseCase(repo),
        performFooActionUseCase = PerformFooActionUseCase(repo),
        networkObserver = networkObserver
    )

    private class FakeWeatherRepository(
        private val observeFlow: Flow<Result<Forecast, DataError.Local>>,
        private val onRefresh: suspend () -> Result<Unit, DataError.Network> = { Result.Success(Unit) },
        private val onPerformAction: suspend () -> Result<Unit, DataError.Network> = { Result.Success(Unit) }
    ) : WeatherRepository {

        val performedActions = mutableListOf<Triple<String, FooActionKind, String?>>()

        override fun observeForecast(): Flow<Result<Forecast, DataError.Local>> =
            observeFlow

        override suspend fun refreshForecast(): Result<Unit, DataError.Network> =
            onRefresh()

        override suspend fun performAction(
            itemId: String,
            kind: FooActionKind,
            payload: String?
        ): Result<Unit, DataError.Network> {
            performedActions.add(Triple(itemId, kind, payload))
            return onPerformAction()
        }
    }

    private class FakeNetworkObserver(initiallyOnline: Boolean) : NetworkObserver {
        private val onlineFlow = MutableStateFlow(initiallyOnline)
        var subscriptionCount: Int = 0
            private set

        override val isOnline: Flow<Boolean> = onlineFlow.onStart { subscriptionCount++ }

        fun setOnline(online: Boolean) {
            onlineFlow.value = online
        }
    }
}
