package com.vrickey123.bobkt_weather.feature.weather.data.repository

import com.vrickey123.bobkt_weather.core.database.dao.ForecastDao
import com.vrickey123.bobkt_weather.core.database.entity.ForecastEntity
import com.vrickey123.bobkt_weather.core.network.client.RemoteDataSource
import com.vrickey123.bobkt_weather.core.network.model.NetworkCurrentWeather
import com.vrickey123.bobkt_weather.core.network.model.NetworkForecast
import com.vrickey123.bobkt_weather.core.network.model.NetworkHourlyWeather
import com.vrickey123.bobkt_weather.core.utils.DataError
import com.vrickey123.bobkt_weather.core.utils.Result
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.InternalSerializationApi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OfflineFirstWeatherRepositoryTest {

    private val fakeDao = object : ForecastDao {
        private val state = MutableStateFlow<ForecastEntity?>(null)

        override fun get(locationKey: String): Flow<ForecastEntity?> = state

        override suspend fun upsert(forecast: ForecastEntity) {
            state.value = forecast
        }
    }

    @OptIn(InternalSerializationApi::class)
    private val fakeRemote = object : RemoteDataSource {
        override suspend fun getForecast(lat: Double, long: Double): NetworkForecast {
            return NetworkForecast(
                latitude = lat,
                longitude = long,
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
        }
    }

    private val repository = OfflineFirstWeatherRepository(fakeDao, fakeRemote)

    @Test
    fun observeForecast_hydratesL1FromL2AndEmitsUpdatedForecastAfterRefresh() = runTest {
        val initialResult = repository.observeForecast(40.7143, -74.006).first()
        assertTrue(initialResult is Result.Error)
        assertEquals(DataError.Local.NOT_FOUND, (initialResult as Result.Error).error)

        val refreshResult = repository.refreshForecast(40.7143, -74.006)
        assertTrue(refreshResult is Result.Success)

        val updatedResult = repository.observeForecast(40.7143, -74.006).first { it is Result.Success }
        val forecast = (updatedResult as Result.Success).data
        assertNotNull(forecast)
        assertEquals("New York", forecast.locationName)
        assertEquals(8.0, forecast.current.temperature, 0.1)
    }

    @Test
    fun refreshForecast_returnsResultSuccess() = runTest {
        val result = repository.refreshForecast(40.7143, -74.006)

        assertTrue(result is Result.Success)
    }
}
