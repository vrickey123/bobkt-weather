package com.vrickey123.bobkt_weather.feature.weather.ui

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vrickey123.bobkt_weather.core.ui.card.CurrentWeatherCard
import com.vrickey123.bobkt_weather.core.ui.component.EmptyState
import com.vrickey123.bobkt_weather.core.ui.component.LastUpdatedBody
import com.vrickey123.bobkt_weather.core.ui.component.LocationHeadline
import com.vrickey123.bobkt_weather.core.ui.component.OfflineBanner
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
    val isOffline by viewModel.isOffline.collectAsStateWithLifecycle()

    WeatherListScreen(
        uiState = uiState,
        isOffline = isOffline,
        onRefresh = viewModel::onRefresh,
        onSnackbarMessageShown = viewModel::onSnackbarMessageShown,
        modifier = modifier
    )
}

@Composable
fun WeatherListScreen(
    uiState: WeatherUiState,
    isOffline: Boolean = uiState is WeatherUiState.Offline,
    onRefresh: () -> Unit = {},
    onSnackbarMessageShown: (Long) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val snackbarHostState = remember { SnackbarHostState() }
    val currentOnSnackbarMessageShown by rememberUpdatedState(onSnackbarMessageShown)

    val snackbarMessage = when (uiState) {
        is WeatherUiState.Offline -> uiState.snackbarMessage
        is WeatherUiState.Cached -> uiState.snackbarMessage
        is WeatherUiState.Live -> uiState.snackbarMessage
        is WeatherUiState.Empty -> null
    }
    val messageText = snackbarMessage?.let { stringResource(it.messageResId) }

    LaunchedEffect(snackbarMessage?.id) {
        if (snackbarMessage != null && messageText != null) {
            snackbarHostState.showSnackbar(messageText)
            currentOnSnackbarMessageShown(snackbarMessage.id)
        }
    }

    val isRefreshing = (uiState as? WeatherUiState.Cached)?.refreshing == true
    val forecast = when (uiState) {
        is WeatherUiState.Live -> uiState.forecast
        is WeatherUiState.Cached -> uiState.forecast
        is WeatherUiState.Offline -> uiState.forecast
        is WeatherUiState.Empty -> null
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (isOffline) {
                OfflineBanner()
            }

            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier.fillMaxSize()
            ) {
                if (forecast != null) {
                    WeatherScrollableContent(
                        forecast = forecast,
                        scrollState = scrollState
                    )
                } else {
                    // Keep verticalScroll active so pull-to-refresh gesture remains usable on empty state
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
private fun WeatherScrollableContent(
    forecast: Forecast,
    scrollState: ScrollState,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
    ) {
        WeatherContent(forecast = forecast)
    }
}

@Composable
fun WeatherContent(forecast: Forecast, modifier: Modifier = Modifier) {
    val dateFormatter = remember { SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()) }
    val hourFormatter = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val dayFormatter = remember { SimpleDateFormat("EEE, MMM d", Locale.getDefault()) }

    val currentCondition = weatherCodeToCondition(forecast.current.weatherCode)

    val hourlyDisplayItems = forecast.hourly.map { hour ->
        val timeLabel = hourFormatter.format(Date(hour.timeMillis))
        val condition = weatherCodeToCondition(hour.weatherCode)
        HourlyItemUi(
            id = "${hour.timeMillis}",
            timeText = timeLabel,
            temperatureText = "${hour.temperature}°C",
            iconRes = condition.iconRes,
            iconContentDescription = condition.description
        )
    }

    val dailyDisplayItems = forecast.daily.map { day ->
        val dayLabel = dayFormatter.format(Date(day.timeMillis))
        val condition = weatherCodeToCondition(day.weatherCode)
        DailyItemUi(
            id = "${day.timeMillis}",
            dayText = dayLabel,
            conditionText = condition.description,
            iconRes = condition.iconRes,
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
            windSpeedText = "Wind: ${forecast.current.windSpeed} km/h",
            weatherIconRes = currentCondition.iconRes,
            conditionDescription = currentCondition.description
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
