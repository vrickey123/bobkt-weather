package com.vrickey123.bobkt_weather.core.ui.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun LastUpdatedBody(
    lastUpdatedText: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = "Last Updated: $lastUpdatedText",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun LastUpdatedBodyPreview() {
    MaterialTheme {
        LastUpdatedBody(lastUpdatedText = "Nov 30, 2026 17:04")
    }
}
