package com.vrickey123.bobkt_weather.feature.weather.data.mapper

import com.vrickey123.bobkt_weather.core.database.entity.ForecastEntity
import com.vrickey123.bobkt_weather.core.network.model.NetworkCurrentWeather
import com.vrickey123.bobkt_weather.core.network.model.NetworkDailyWeather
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
            ),
            daily = NetworkDailyWeather(
                time = listOf("2026-11-30", "2026-12-01"),
                weatherCode = listOf(3, 61),
                temperature2mMax = listOf(12.0, 9.5),
                temperature2mMin = listOf(4.0, 3.2),
                precipitationSum = listOf(0.0, 6.4),
                precipitationProbabilityMax = listOf(20, 80),
                precipitationHours = listOf(0.0, 4.0)
            )
        )

        val domain = networkModel.toDomain("New York")

        assertEquals("New York", domain.locationName)
        assertEquals(8.0, domain.current.temperature, 0.1)
        assertEquals(21.0, domain.current.windSpeed, 0.1)
        assertEquals(3, domain.current.weatherCode)
        assertEquals(2, domain.hourly.size)
        assertEquals(9.4, domain.hourly[0].temperature, 0.1)
        assertEquals(2, domain.daily.size)
        assertEquals(3, domain.daily[0].weatherCode)
        assertEquals(12.0, domain.daily[0].temperatureMax, 0.1)
        assertEquals(4.0, domain.daily[0].temperatureMin, 0.1)
        assertEquals(80, domain.daily[1].precipitationProbabilityMax)
        assertEquals(6.4, domain.daily[1].precipitationSum, 0.1)
        assertEquals(4.0, domain.daily[1].precipitationHours, 0.1)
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
            ),
            daily = NetworkDailyWeather(
                time = listOf("2026-11-30"),
                weatherCode = listOf(3),
                temperature2mMax = listOf(12.0),
                temperature2mMin = listOf(4.0),
                precipitationSum = listOf(0.0),
                precipitationProbabilityMax = listOf(20),
                precipitationHours = listOf(0.0)
            )
        )

        val entity = networkModel.toEntity(locationKey = "nyc", locationName = "New York")
        val domainFromEntity = entity.toDomain()

        assertNotNull(domainFromEntity)
        assertEquals("New York", domainFromEntity.locationName)
        assertEquals(8.0, domainFromEntity.current.temperature, 0.1)
        assertEquals(1, domainFromEntity.daily.size)
        assertEquals(12.0, domainFromEntity.daily[0].temperatureMax, 0.1)
    }

    @OptIn(InternalSerializationApi::class)
    @Test
    fun forecastEntity_toDomain_withoutDailyField_defaultsToEmptyList() {
        val legacyEntity = ForecastEntity(
            locationKey = "nyc",
            payloadJson = """{"locationName":"New York","current":{"temperature":8.0,"windSpeed":21.0,"weatherCode":3},"hourly":[],"fetchedAtMillis":1000}""",
            fetchedAt = 1000L
        )

        val domain = legacyEntity.toDomain()

        assertEquals("New York", domain.locationName)
        assertEquals(0, domain.daily.size)
    }
}
