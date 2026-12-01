package com.vrickey123.bobkt_weather.feature.weather.data.mapper

import com.vrickey123.bobkt_weather.core.database.entity.ForecastEntity
import com.vrickey123.bobkt_weather.core.network.model.NetworkCurrentWeather
import com.vrickey123.bobkt_weather.core.network.model.NetworkForecast
import com.vrickey123.bobkt_weather.core.network.model.NetworkHourlyWeather
import kotlinx.serialization.InternalSerializationApi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class WeatherMapperTest {

    @OptIn(InternalSerializationApi::class)
    @Test
    fun networkForecast_toDomain_mapsCoordinatesAndHourlyValues() {
        val networkModel = NetworkForecast(
            latitude = 40.7143,
            longitude = -74.006,
            current = NetworkCurrentWeather(
                temperature2m = 8.0,
                windSpeed10m = 21.0,
                weatherCode = 3,
                precipitation = 0.0
            ),
            hourly = NetworkHourlyWeather(
                time = listOf("2026-11-30T00:00", "2026-11-30T01:00"),
                temperature2m = listOf(9.4, 9.1),
                weatherCode = listOf(3, 3),
                precipitation = listOf(0.0, 0.0),
                windSpeed10m = listOf(18.5, 19.2)
            )
        )

        val domain = networkModel.toDomain("New York")

        assertEquals("New York", domain.locationName)
        assertEquals(8.0, domain.current.temperature, 0.1)
        assertEquals(21.0, domain.current.windSpeed, 0.1)
        assertEquals(3, domain.current.weatherCode)
        assertEquals(2, domain.hourly.size)
        assertEquals(9.4, domain.hourly[0].temperature, 0.1)
    }

    @OptIn(InternalSerializationApi::class)
    @Test
    fun forecastEntity_toDomain_deserializesPayloadJson() {
        val networkModel = NetworkForecast(
            latitude = 40.7143,
            longitude = -74.006,
            current = NetworkCurrentWeather(
                temperature2m = 8.0,
                windSpeed10m = 21.0,
                weatherCode = 3,
                precipitation = 0.0
            ),
            hourly = NetworkHourlyWeather(
                time = listOf("2026-11-30T00:00"),
                temperature2m = listOf(9.4),
                weatherCode = listOf(3),
                precipitation = listOf(0.0),
                windSpeed10m = listOf(18.5)
            )
        )

        val entity = networkModel.toEntity(locationKey = "nyc", locationName = "New York")
        val domainFromEntity = entity.toDomain()

        assertNotNull(domainFromEntity)
        assertEquals("New York", domainFromEntity.locationName)
        assertEquals(8.0, domainFromEntity.current.temperature, 0.1)
    }
}
