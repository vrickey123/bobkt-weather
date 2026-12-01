package com.vrickey123.bobkt_weather.feature.weather.data.repository

import com.vrickey123.bobkt_weather.core.database.TransactionRunner
import com.vrickey123.bobkt_weather.core.database.dao.ForecastDao
import com.vrickey123.bobkt_weather.core.database.dao.OutboxActionDao
import com.vrickey123.bobkt_weather.core.database.entity.ForecastEntity
import com.vrickey123.bobkt_weather.core.database.entity.OutboxActionEntity
import com.vrickey123.bobkt_weather.core.network.client.RemoteDataSource
import com.vrickey123.bobkt_weather.core.network.model.NetworkCurrentWeather
import com.vrickey123.bobkt_weather.core.network.model.NetworkDailyWeather
import com.vrickey123.bobkt_weather.core.network.model.NetworkForecast
import com.vrickey123.bobkt_weather.core.network.model.NetworkHourlyWeather
import com.vrickey123.bobkt_weather.core.outbox.OutboxDispatcher
import com.vrickey123.bobkt_weather.core.utils.DataError
import com.vrickey123.bobkt_weather.core.utils.Result
import com.vrickey123.bobkt_weather.feature.weather.api.model.FooActionKind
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

    private val fakeOutboxDao = object : OutboxActionDao {
        val inserted = mutableListOf<OutboxActionEntity>()

        override suspend fun all(): List<OutboxActionEntity> = inserted.toList()

        override suspend fun insert(action: OutboxActionEntity) {
            inserted.add(action)
        }

        override suspend fun deleteByOpIds(opIds: List<String>) {
            inserted.removeAll { it.id in opIds }
        }

        override suspend fun count(): Int = inserted.size
    }

    private val fakeOutboxDispatcher = object : OutboxDispatcher {
        var kickCount: Int = 0
            private set

        override fun kick() {
            kickCount++
        }
    }

    private val transactionRunner = TransactionRunner { block -> block() }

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
        }
    }

    private val repository = OfflineFirstWeatherRepository(
        transactionRunner = transactionRunner,
        forecastDao = fakeDao,
        outboxActionDao = fakeOutboxDao,
        remoteDataSource = fakeRemote,
        outboxDispatcher = fakeOutboxDispatcher
    )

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
        assertEquals(1, forecast.daily.size)
        assertEquals(12.0, forecast.daily[0].temperatureMax, 0.1)
    }

    @Test
    fun refreshForecast_returnsResultSuccess() = runTest {
        val result = repository.refreshForecast(40.7143, -74.006)

        assertTrue(result is Result.Success)
    }

    @Test
    fun performAction_insertsOutboxActionAndKicksDispatcher() = runTest {
        val result = repository.performAction(itemId = "nyc", kind = FooActionKind.LIKE)

        assertEquals(Result.Success(Unit), result)
        assertEquals(1, fakeOutboxDao.inserted.size)
        assertEquals("nyc", fakeOutboxDao.inserted[0].itemId)
        assertEquals("LIKE", fakeOutboxDao.inserted[0].kind)
        assertEquals(1, fakeOutboxDispatcher.kickCount)
    }
}
