package com.vrickey123.bobkt_weather.feature.weather.ui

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
import com.vrickey123.bobkt_weather.core.ui.list.HourlyItemUi
import com.vrickey123.bobkt_weather.core.ui.list.HourlyWeatherRow
import com.vrickey123.bobkt_weather.feature.weather.api.model.Forecast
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
    val dateFormatter = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
    val hourFormatter = SimpleDateFormat("HH:mm", Locale.getDefault())

    val hourlyDisplayItems = forecast.hourly.map { hour ->
        val timeLabel = hourFormatter.format(Date(hour.timeMillis))
        HourlyItemUi(
            id = "${hour.timeMillis}",
            timeText = timeLabel,
            temperatureText = "${hour.temperature}°C"
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Component: Location Headline
        LocationHeadline(locationName = forecast.locationName)

        // Component: Last Updated Body
        LastUpdatedBody(lastUpdatedText = dateFormatter.format(Date(forecast.fetchedAtMillis)))

        Spacer(modifier = Modifier.height(32.dp))

        // Card: Current Weather
        CurrentWeatherCard(
            temperatureText = "${forecast.current.temperature}°C",
            windSpeedText = "Wind: ${forecast.current.windSpeed} km/h"
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Hourly Forecast",
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(modifier = Modifier.height(16.dp))

        // List: Hourly Weather Row
        HourlyWeatherRow(hourlyItems = hourlyDisplayItems)
    }
}

@Preview(showBackground = true)
@Composable
fun WeatherContentPreview() {
    MaterialTheme {
        WeatherContent(
            forecast = Forecast(
                locationName = "New York",
                current = com.vrickey123.bobkt_weather.feature.weather.api.model.CurrentWeather(
                    temperature = 16.3,
                    windSpeed = 9.9,
                    weatherCode = 3
                ),
                hourly = listOf(
                    com.vrickey123.bobkt_weather.feature.weather.api.model.HourWeather(
                        timeMillis = System.currentTimeMillis(),
                        temperature = 15.7,
                        weatherCode = 3,
                        precipitation = 0.0,
                        windSpeed = 9.6
                    )
                ),
                fetchedAtMillis = System.currentTimeMillis()
            )
        )
    }
}
