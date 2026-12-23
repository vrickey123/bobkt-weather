package com.vrickey123.bobkt_weather.core.ui.list

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vrickey123.bobkt_weather.core.design_system.theme.AppTheme
import com.vrickey123.bobkt_weather.core.ui.R

@Immutable
data class DailyItemUi(
    val id: String,
    val dayText: String,
    val conditionText: String,
    @DrawableRes val iconRes: Int,
    val highLowTempText: String,
    val precipitationText: String
)

/**
 * Stateless horizontal lazy list displaying daily weather summary cards.
 */
@Composable
fun DailyWeatherRow(
    dailyItems: List<DailyItemUi>,
    modifier: Modifier = Modifier
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
    ) {
        items(
            items = dailyItems,
            key = { it.id }
        ) { day ->
            Card(
                modifier = Modifier.width(140.dp),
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
                        text = day.dayText,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Icon(
                        painter = painterResource(id = day.iconRes),
                        contentDescription = null,
                        modifier = Modifier.size(32.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = day.conditionText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = day.highLowTempText,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = day.precipitationText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DailyWeatherRowLightPreview() {
    AppTheme(darkTheme = false) {
        DailyWeatherRow(
            dailyItems = listOf(
                DailyItemUi(
                    id = "1",
                    dayText = "Tue, Dec 1",
                    conditionText = "Overcast",
                    iconRes = R.drawable.wi_cloudy,
                    highLowTempText = "12.0° / 4.0°C",
                    precipitationText = "20% • 0.0 mm"
                ),
                DailyItemUi(
                    id = "2",
                    dayText = "Wed, Dec 2",
                    conditionText = "Rain",
                    iconRes = R.drawable.wi_rain,
                    highLowTempText = "9.5° / 3.2°C",
                    precipitationText = "80% • 6.4 mm"
                )
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DailyWeatherRowDarkPreview() {
    AppTheme(darkTheme = true) {
        DailyWeatherRow(
            dailyItems = listOf(
                DailyItemUi(
                    id = "1",
                    dayText = "Tue, Dec 1",
                    conditionText = "Clear",
                    iconRes = R.drawable.wi_day_sunny,
                    highLowTempText = "14.2° / 5.1°C",
                    precipitationText = "0% • 0.0 mm"
                )
            )
        )
    }
}
