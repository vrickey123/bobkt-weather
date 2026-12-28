package com.vrickey123.bobkt_weather.feature.weather.ui

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrickey123.bobkt_weather.core.design_system.theme.AppTheme
import com.vrickey123.bobkt_weather.core.ui.R
import com.vrickey123.bobkt_weather.feature.weather.api.model.CurrentWeather
import com.vrickey123.bobkt_weather.feature.weather.api.model.DayWeather
import com.vrickey123.bobkt_weather.feature.weather.api.model.Forecast
import com.vrickey123.bobkt_weather.feature.weather.api.model.HourWeather
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Layer 4: Instrumented Compose UI & Semantics Test for WeatherListScreen (src/androidTest).
 * Follows official Android Compose UI Testing documentation:
 * https://developer.android.com/develop/ui/compose/testing
 */
@RunWith(AndroidJUnit4::class)
class WeatherListScreenComposeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val referenceTimestamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        .parse("2026-11-30 20:58")?.time ?: 1796072280000L

    private val hour00 = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        .parse("2026-11-30 00:00")?.time ?: 0L

    private val sampleForecast = Forecast(
        locationName = "New York",
        current = CurrentWeather(
            temperature = 5.4,
            windSpeed = 8.9,
            weatherCode = 3
        ),
        hourly = listOf(
            HourWeather(timeMillis = hour00, temperature = 8.4, weatherCode = 3, precipitation = 0.0, windSpeed = 10.0)
        ),
        daily = listOf(
            DayWeather(
                timeMillis = hour00,
                weatherCode = 3,
                temperatureMax = 12.0,
                temperatureMin = 4.0,
                precipitationSum = 0.0,
                precipitationProbabilityMax = 20,
                precipitationHours = 0.0
            )
        ),
        fetchedAtMillis = referenceTimestamp
    )

    @Test
    fun weatherListScreen_liveState_displaysLocationNameTemperatureWindAndForecastSections() {
        composeTestRule.setContent {
            AppTheme {
                WeatherListScreen(
                    uiState = WeatherUiState.Live(forecast = sampleForecast)
                )
            }
        }

        composeTestRule.onNodeWithText("New York").assertIsDisplayed()
        composeTestRule.onNodeWithText("5.4°C").assertIsDisplayed()
        composeTestRule.onNodeWithText("Wind: 8.9 km/h").assertIsDisplayed()
        composeTestRule.onNodeWithText("Hourly Forecast").assertIsDisplayed()
        assertEquals(2, composeTestRule.onAllNodesWithContentDescription("Overcast").fetchSemanticsNodes().size)
        composeTestRule.onRoot().performTouchInput { swipeUp() }
        composeTestRule.onNodeWithText("Daily Forecast").assertIsDisplayed()
        assertEquals(2, composeTestRule.onAllNodesWithText("Overcast").fetchSemanticsNodes().size)
        composeTestRule.onNodeWithText("12.0° / 4.0°C").assertIsDisplayed()
        composeTestRule.onNodeWithText("20% • 0.0 mm").assertIsDisplayed()
    }

    @Test
    fun weatherListScreen_offlineState_displaysOfflineBannerAndShortDurationSnackbar() {
        val shownMessageIds = mutableListOf<Long>()
        val message = UserMessage(id = 99L, messageResId = R.string.error_no_internet)
        var isOffline by mutableStateOf(true)
        var uiState by mutableStateOf<WeatherUiState>(
            WeatherUiState.Offline(
                forecast = sampleForecast,
                snackbarMessage = message
            )
        )

        composeTestRule.setContent {
            AppTheme {
                WeatherListScreen(
                    uiState = uiState,
                    isOffline = isOffline,
                    onSnackbarMessageShown = { shownMessageIds.add(it) }
                )
            }
        }

        composeTestRule.onNodeWithText("New York").assertIsDisplayed()
        composeTestRule
            .onNodeWithText("No internet connection. Browsing cached content.")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("Offline. Please reconnect.").assertIsDisplayed()

        // Short-duration snackbar auto-dismisses and notifies callback while OfflineBanner persists
        composeTestRule.mainClock.advanceTimeBy(5_000)
        composeTestRule.waitForIdle()
        assertEquals(listOf(99L), shownMessageIds)
        composeTestRule
            .onNodeWithText("No internet connection. Browsing cached content.")
            .assertIsDisplayed()

        // Banner disappears once back online
        isOffline = false
        uiState = WeatherUiState.Live(forecast = sampleForecast)
        composeTestRule.waitForIdle()
        composeTestRule
            .onNodeWithText("No internet connection. Browsing cached content.")
            .assertDoesNotExist()
    }

    @Test
    fun weatherListScreen_liveStateWithSnackbar_displaysSnackbarAndInvokesShownCallback() {
        val shownMessageIds = mutableListOf<Long>()
        val message = UserMessage(id = 101L, messageResId = R.string.error_server)

        composeTestRule.setContent {
            AppTheme {
                WeatherListScreen(
                    uiState = WeatherUiState.Live(
                        forecast = sampleForecast,
                        snackbarMessage = message
                    ),
                    onSnackbarMessageShown = { shownMessageIds.add(it) }
                )
            }
        }

        composeTestRule.onNodeWithText("New York").assertIsDisplayed()
        composeTestRule.onNodeWithText("Weather service is temporarily unavailable.").assertIsDisplayed()
        composeTestRule.mainClock.advanceTimeBy(5_000)
        composeTestRule.waitForIdle()
        assertEquals(listOf(101L), shownMessageIds)
    }

    @Test
    fun weatherListScreen_cachedStateWithSnackbar_displaysSnackbarAndInvokesShownCallback() {
        val shownMessageIds = mutableListOf<Long>()
        val message = UserMessage(id = 102L, messageResId = R.string.error_timeout)

        composeTestRule.setContent {
            AppTheme {
                WeatherListScreen(
                    uiState = WeatherUiState.Cached(
                        forecast = sampleForecast,
                        refreshing = true,
                        snackbarMessage = message
                    ),
                    onSnackbarMessageShown = { shownMessageIds.add(it) }
                )
            }
        }

        composeTestRule.onNodeWithText("New York").assertIsDisplayed()
        composeTestRule.onNodeWithText("Request timed out. Please try again.").assertIsDisplayed()
        composeTestRule.mainClock.advanceTimeBy(5_000)
        composeTestRule.waitForIdle()
        assertEquals(listOf(102L), shownMessageIds)
    }

    @Test
    fun weatherListScreen_emptyState_displaysPullToRefreshPrompt() {
        composeTestRule.setContent {
            AppTheme {
                WeatherListScreen(
                    uiState = WeatherUiState.Empty
                )
            }
        }

        composeTestRule
            .onNodeWithText("Pull to refresh for your forecast")
            .assertIsDisplayed()
    }

    @Test
    fun weatherListScreen_emptyOfflineState_displaysOfflineBannerAndPullToRefreshPrompt() {
        composeTestRule.setContent {
            AppTheme {
                WeatherListScreen(
                    uiState = WeatherUiState.Empty,
                    isOffline = true
                )
            }
        }

        composeTestRule
            .onNodeWithText("No internet connection. Browsing cached content.")
            .assertIsDisplayed()
        composeTestRule
            .onNodeWithText("Pull to refresh for your forecast")
            .assertIsDisplayed()
    }

    @Test
    fun weatherListScreen_stateTransitionsAcrossLiveCachedAndOffline_preserveScrollPosition() {
        var isOffline by mutableStateOf(false)
        var uiState by mutableStateOf<WeatherUiState>(
            WeatherUiState.Live(forecast = sampleForecast)
        )

        composeTestRule.setContent {
            AppTheme {
                WeatherListScreen(
                    uiState = uiState,
                    isOffline = isOffline,
                    modifier = Modifier.height(400.dp)
                )
            }
        }

        composeTestRule.onNodeWithText("New York").assertIsDisplayed()
        composeTestRule.onNodeWithText("Daily Forecast").assertIsNotDisplayed()

        // Scroll to bottom so Daily Forecast sits well inside the viewport and top headline is off-screen
        composeTestRule.onNodeWithText("Daily Forecast").performScrollTo()
        composeTestRule.onRoot().performTouchInput { swipeUp() }
        composeTestRule.onNodeWithText("Daily Forecast").assertIsDisplayed()
        composeTestRule.onNodeWithText("New York").assertIsNotDisplayed()

        // Transition Live -> Cached(refreshing = true) -> Live -> Offline -> Live without resetting scroll
        uiState = WeatherUiState.Cached(forecast = sampleForecast, refreshing = true)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Daily Forecast").assertIsDisplayed()
        composeTestRule.onNodeWithText("New York").assertIsNotDisplayed()

        uiState = WeatherUiState.Live(forecast = sampleForecast)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Daily Forecast").assertIsDisplayed()
        composeTestRule.onNodeWithText("New York").assertIsNotDisplayed()

        isOffline = true
        uiState = WeatherUiState.Offline(forecast = sampleForecast)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Daily Forecast").assertIsDisplayed()
        composeTestRule.onNodeWithText("New York").assertIsNotDisplayed()

        isOffline = false
        uiState = WeatherUiState.Live(forecast = sampleForecast)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Daily Forecast").assertIsDisplayed()
        composeTestRule.onNodeWithText("New York").assertIsNotDisplayed()
    }

    @Test
    fun weatherListScreen_updatedSnackbarCallback_isInvokedWhenSnackbarDismisses() {
        val firstCallbackIds = mutableListOf<Long>()
        val secondCallbackIds = mutableListOf<Long>()
        var currentCallback by mutableStateOf<(Long) -> Unit>({ firstCallbackIds.add(it) })
        val message = UserMessage(id = 202L, messageResId = R.string.error_server)

        composeTestRule.setContent {
            AppTheme {
                WeatherListScreen(
                    uiState = WeatherUiState.Live(
                        forecast = sampleForecast,
                        snackbarMessage = message
                    ),
                    onSnackbarMessageShown = currentCallback
                )
            }
        }

        composeTestRule.onNodeWithText("Weather service is temporarily unavailable.").assertIsDisplayed()

        // Swap callback while snackbar is still displayed; rememberUpdatedState must dispatch to latest
        currentCallback = { secondCallbackIds.add(it) }
        composeTestRule.waitForIdle()

        composeTestRule.mainClock.advanceTimeBy(5_000)
        composeTestRule.waitForIdle()

        assertEquals(emptyList<Long>(), firstCallbackIds)
        assertEquals(listOf(202L), secondCallbackIds)
    }
}
