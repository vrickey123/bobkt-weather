package com.vrickey123.bobkt_weather.feature.weather.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrickey123.bobkt_weather.core.designsystem.theme.AppTheme
import com.vrickey123.bobkt_weather.feature.weather.api.model.CurrentWeather
import com.vrickey123.bobkt_weather.feature.weather.api.model.Forecast
import com.vrickey123.bobkt_weather.feature.weather.api.model.HourWeather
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
        fetchedAtMillis = referenceTimestamp
    )

    @Test
    fun weatherListScreen_successState_displaysLocationNameAndTemperature() {
        composeTestRule.setContent {
            AppTheme {
                WeatherListScreen(
                    uiState = WeatherUiState.Success(forecast = sampleForecast)
                )
            }
        }

        // Assert Location Headline is displayed
        composeTestRule
            .onNodeWithText("New York")
            .assertIsDisplayed()

        // Assert Current Temperature is displayed
        composeTestRule
            .onNodeWithText("5.4°C")
            .assertIsDisplayed()

        // Assert Wind Speed is displayed
        composeTestRule
            .onNodeWithText("Wind: 8.9 km/h")
            .assertIsDisplayed()

        // Assert Hourly Forecast section header is displayed
        composeTestRule
            .onNodeWithText("Hourly Forecast")
            .assertIsDisplayed()
    }

    @Test
    fun weatherListScreen_errorState_displaysErrorMessage() {
        composeTestRule.setContent {
            AppTheme {
                WeatherListScreen(
                    uiState = WeatherUiState.Error("Failed to fetch weather data")
                )
            }
        }

        composeTestRule
            .onNodeWithText("Failed to fetch weather data")
            .assertIsDisplayed()
    }
}
