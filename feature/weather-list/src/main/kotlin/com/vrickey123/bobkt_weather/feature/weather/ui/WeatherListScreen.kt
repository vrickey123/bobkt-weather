package com.vrickey123.bobkt_weather.feature.weather.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vrickey123.bobkt_weather.core.ui.card.CurrentWeatherCard
import com.vrickey123.bobkt_weather.core.ui.component.EmptyState
import com.vrickey123.bobkt_weather.core.ui.component.LastUpdatedBody
import com.vrickey123.bobkt_weather.core.ui.component.LocationHeadline
import com.vrickey123.bobkt_weather.core.ui.list.DailyItemUi
import com.vrickey123.bobkt_weather.core.ui.list.DailyWeatherRow
import com.vrickey123.bobkt_weather.core.ui.list.HourlyItemUi
import com.vrickey123.bobkt_weather.core.ui.list.HourlyWeatherRow
import com.vrickey123.bobkt_weather.feature.weather.api.model.CurrentWeather
import com.vrickey123.bobkt_weather.feature.weather.api.model.DayWeather
import com.vrickey123.bobkt_weather.feature.weather.api.model.Forecast
import com.vrickey123.bobkt_weather.feature.weather.api.model.HourWeather
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WeatherListRoute(
    modifier: Modifier = Modifier,
    viewModel: WeatherListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    WeatherListScreen(
        uiState = uiState,
        onRefresh = viewModel::onRefresh,
        onLikeClick = viewModel::onLikeClicked,
        onSnackbarMessageShown = viewModel::onSnackbarMessageShown,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherListScreen(
    uiState: WeatherUiState,
    onRefresh: () -> Unit = {},
    onLikeClick: (String) -> Unit = {},
    onSnackbarMessageShown: (Long) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val snackbarMessage = (uiState as? WeatherUiState.Offline)?.snackbarMessage
    val messageText = snackbarMessage?.let { stringResource(it.messageResId) }

    LaunchedEffect(snackbarMessage?.id) {
        if (snackbarMessage != null && messageText != null) {
            snackbarHostState.showSnackbar(messageText)
            onSnackbarMessageShown(snackbarMessage.id)
        }
    }

    val isRefreshing = (uiState as? WeatherUiState.Cached)?.refreshing == true

    Box(modifier = modifier.fillMaxSize()) {
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize()
        ) {
            when (uiState) {
                is WeatherUiState.Offline -> WeatherScrollableContent(forecast = uiState.forecast)
                is WeatherUiState.Live -> WeatherScrollableContent(forecast = uiState.forecast)
                is WeatherUiState.Cached -> WeatherScrollableContent(forecast = uiState.forecast)
                is WeatherUiState.Empty -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        contentAlignment = Alignment.Center
                    ) {
                        EmptyState(message = "Pull to refresh for your forecast")
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun WeatherScrollableContent(forecast: Forecast, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        WeatherContent(forecast = forecast)
    }
}

@Composable
fun WeatherContent(forecast: Forecast, modifier: Modifier = Modifier) {
    val dateFormatter = remember { SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()) }
    val hourFormatter = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val dayFormatter = remember { SimpleDateFormat("EEE, MMM d", Locale.getDefault()) }

    val hourlyDisplayItems = forecast.hourly.map { hour ->
        val timeLabel = hourFormatter.format(Date(hour.timeMillis))
        HourlyItemUi(
            id = "${hour.timeMillis}",
            timeText = timeLabel,
            temperatureText = "${hour.temperature}°C"
        )
    }

    val dailyDisplayItems = forecast.daily.map { day ->
        val dayLabel = dayFormatter.format(Date(day.timeMillis))
        DailyItemUi(
            id = "${day.timeMillis}",
            dayText = dayLabel,
            conditionText = weatherCodeToDescription(day.weatherCode),
            highLowTempText = "${day.temperatureMax}° / ${day.temperatureMin}°C",
            precipitationText = "${day.precipitationProbabilityMax}% • ${day.precipitationSum} mm"
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(32.dp)
    ) {
        Column {
            // Component: Location Headline
            LocationHeadline(locationName = forecast.locationName)

            // Component: Last Updated Body
            LastUpdatedBody(lastUpdatedText = dateFormatter.format(Date(forecast.fetchedAtMillis)))
        }

        // Card: Current Weather
        CurrentWeatherCard(
            temperatureText = "${forecast.current.temperature}°C",
            windSpeedText = "Wind: ${forecast.current.windSpeed} km/h"
        )

        HourlyForecastRow(hourlyItems = hourlyDisplayItems)

        DailyForecastRow(dailyItems = dailyDisplayItems)
    }
}

/**
 * Displays the hourly forecast section header and horizontal row of hourly cards.
 */
@Composable
fun HourlyForecastRow(
    hourlyItems: List<HourlyItemUi>,
    modifier: Modifier = Modifier
) {
    ForecastSection(
        title = "Hourly Forecast",
        modifier = modifier
    ) {
        HourlyWeatherRow(hourlyItems = hourlyItems)
    }
}

/**
 * Displays the daily forecast section header and horizontal row of daily cards.
 */
@Composable
fun DailyForecastRow(
    dailyItems: List<DailyItemUi>,
    modifier: Modifier = Modifier
) {
    ForecastSection(
        title = "Daily Forecast",
        modifier = modifier
    ) {
        DailyWeatherRow(dailyItems = dailyItems)
    }
}

@Composable
private fun ForecastSection(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Column(modifier = modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(modifier = Modifier.height(16.dp))
        content()
    }
}

internal fun weatherCodeToDescription(weatherCode: Int): String = when (weatherCode) {
    0 -> "Clear"
    1 -> "Mainly Clear"
    2 -> "Partly Cloudy"
    3 -> "Overcast"
    45, 48 -> "Fog"
    51, 53, 55 -> "Drizzle"
    56, 57 -> "Freezing Drizzle"
    61, 63, 65 -> "Rain"
    66, 67 -> "Freezing Rain"
    71, 73, 75, 77 -> "Snow"
    80, 81, 82 -> "Rain Showers"
    85, 86 -> "Snow Showers"
    95, 96, 99 -> "Thunderstorm"
    else -> "Unknown"
}

@Preview(showBackground = true)
@Composable
fun WeatherContentPreview() {
    MaterialTheme {
        WeatherContent(
            forecast = Forecast(
                locationName = "New York",
                current = CurrentWeather(
                    temperature = 16.3,
                    windSpeed = 9.9,
                    weatherCode = 3
                ),
                hourly = listOf(
                    HourWeather(
                        timeMillis = System.currentTimeMillis(),
                        temperature = 15.7,
                        weatherCode = 3,
                        precipitation = 0.0,
                        windSpeed = 9.6
                    )
                ),
                daily = listOf(
                    DayWeather(
                        timeMillis = System.currentTimeMillis(),
                        weatherCode = 3,
                        temperatureMax = 17.5,
                        temperatureMin = 8.2,
                        precipitationSum = 0.0,
                        precipitationProbabilityMax = 20,
                        precipitationHours = 0.0
                    ),
                    DayWeather(
                        timeMillis = System.currentTimeMillis() + 86_400_000L,
                        weatherCode = 61,
                        temperatureMax = 12.1,
                        temperatureMin = 4.5,
                        precipitationSum = 4.2,
                        precipitationProbabilityMax = 75,
                        precipitationHours = 3.0
                    )
                ),
                fetchedAtMillis = System.currentTimeMillis()
            )
        )
    }
}
