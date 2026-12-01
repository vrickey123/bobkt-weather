package com.vrickey123.bobkt_weather.core.ui.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun LocationHeadline(
    locationName: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = locationName,
        style = MaterialTheme.typography.headlineMedium,
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun LocationHeadlinePreview() {
    MaterialTheme {
        LocationHeadline(locationName = "New York")
    }
}
