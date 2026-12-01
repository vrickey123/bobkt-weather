package com.vrickey123.bobkt_weather.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "forecast_cache")
data class ForecastEntity(
    @PrimaryKey val locationKey: String, // rounded latitude and longitude
    val payloadJson: String, // serialized Forecast
    val fetchedAt: Long, // epoch millis
)
