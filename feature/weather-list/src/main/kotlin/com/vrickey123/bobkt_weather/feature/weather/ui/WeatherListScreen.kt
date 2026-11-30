package com.vrickey123.bobkt_weather.feature.weather.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
        modifier = modifier
    )
}

@Composable
fun WeatherListScreen(
    uiState: WeatherUiState,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        when (uiState) {
            is WeatherUiState.Loading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
            is WeatherUiState.Success -> {
                WeatherContent(forecast = uiState.forecast)
            }
            is WeatherUiState.Error -> {
                Text(
                    text = uiState.message,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}

@Composable
fun WeatherContent(forecast: Forecast, modifier: Modifier = Modifier) {
    val formatter = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Location and Last Updated
        Text(
            text = forecast.locationName,
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = "Last Updated: ${formatter.format(Date(forecast.fetchedAtMillis))}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Current Weather Box
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "${forecast.current.temperature}°C",
                    style = MaterialTheme.typography.displayLarge
                )
                Text(
                    text = "Wind: ${forecast.current.windSpeed} km/h",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Hourly Forecast",
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Hourly Weather horizontal list
        val hourFormatter = SimpleDateFormat("HH:mm", Locale.getDefault())
        LazyRow {
            items(forecast.hourly) { hour ->
                Card(
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .width(100.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = hourFormatter.format(Date(hour.timeMillis)),
                            style = MaterialTheme.typography.labelLarge
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${hour.temperature}°C",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }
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
