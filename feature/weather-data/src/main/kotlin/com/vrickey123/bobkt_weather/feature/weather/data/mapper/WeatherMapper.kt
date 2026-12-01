package com.vrickey123.bobkt_weather.feature.weather.data.mapper

import com.vrickey123.bobkt_weather.core.database.entity.ForecastEntity
import com.vrickey123.bobkt_weather.core.network.model.NetworkForecast
import com.vrickey123.bobkt_weather.feature.weather.api.model.CurrentWeather
import com.vrickey123.bobkt_weather.feature.weather.api.model.Forecast
import com.vrickey123.bobkt_weather.feature.weather.api.model.HourWeather
import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(InternalSerializationApi::class)
fun NetworkForecast.toDomain(locationName: String = "New York"): Forecast {
    val hourFormatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US)
    return Forecast(
        locationName = locationName,
        current = CurrentWeather(
            temperature = current.temperature2m,
            windSpeed = current.windSpeed10m,
            weatherCode = current.weatherCode
        ),
        hourly = hourly.time.indices.map { index ->
            val timeStr = hourly.time[index]
            val timeMillis = hourFormatter.parse(timeStr)?.time ?: 0L
            HourWeather(
                timeMillis = timeMillis,
                temperature = hourly.temperature2m[index],
                weatherCode = hourly.weatherCode[index],
                precipitation = hourly.precipitation[index],
                windSpeed = hourly.windSpeed10m[index]
            )
        },
        fetchedAtMillis = System.currentTimeMillis()
    )
}

@OptIn(InternalSerializationApi::class)
fun NetworkForecast.toEntity(locationKey: String, locationName: String = "New York"): ForecastEntity {
    val domainModel = this.toDomain(locationName)
    return ForecastEntity(
        locationKey = locationKey,
        payloadJson = Json.encodeToString(domainModel),
        fetchedAt = System.currentTimeMillis()
    )
}

@OptIn(InternalSerializationApi::class)
fun ForecastEntity.toDomain(): Forecast {
    return Json.decodeFromString<Forecast>(payloadJson)
}
