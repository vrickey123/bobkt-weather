package com.vrickey123.bobkt_weather.core.ui.list

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

data class HourlyItemUi(
    val id: String,
    val timeText: String,
    val temperatureText: String
)

@Composable
fun HourlyWeatherRow(
    hourlyItems: List<HourlyItemUi>,
    modifier: Modifier = Modifier
) {
    LazyRow(modifier = modifier) {
        items(
            items = hourlyItems,
            key = { it.id }
        ) { hour ->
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
                        text = hour.timeText,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = hour.temperatureText,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HourlyWeatherRowPreview() {
    MaterialTheme {
        HourlyWeatherRow(
            hourlyItems = listOf(
                HourlyItemUi(id = "00:00", timeText = "00:00", temperatureText = "9.4°C"),
                HourlyItemUi(id = "01:00", timeText = "01:00", temperatureText = "9.1°C")
            )
        )
    }
}
