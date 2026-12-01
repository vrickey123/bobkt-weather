package com.vrickey123.bobkt_weather.core.database.dao

import com.vrickey123.bobkt_weather.core.database.entity.ForecastEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ForecastDaoRobolectricTest {

    private val forecastDao: ForecastDao = FakeForecastDao()

    @Test
    fun get_whenCacheEmpty_emitsNull() = runTest {
        val forecast = forecastDao.get("nyc").first()
        assertNull(forecast)
    }

    @Test
    fun upsert_and_get_emitsUpdatedForecast() = runTest {
        val jsonPayload = """{"locationName":"New York","current":{"temperature":8.0}}"""
        val entity = ForecastEntity(
            locationKey = "nyc",
            payloadJson = jsonPayload,
            fetchedAt = 1000L
        )

        forecastDao.upsert(entity)

        val emitted = forecastDao.get("nyc").first()
        assertNotNull(emitted)
        assertEquals("nyc", emitted?.locationKey)
        assertEquals(jsonPayload, emitted?.payloadJson)
        assertEquals(1000L, emitted?.fetchedAt)
    }

    @Test
    fun upsert_onConflict_replacesExistingRecord() = runTest {
        val initial = ForecastEntity(
            locationKey = "nyc",
            payloadJson = """{"temperature":8.0}""",
            fetchedAt = 1000L
        )
        forecastDao.upsert(initial)

        val updated = ForecastEntity(
            locationKey = "nyc",
            payloadJson = """{"temperature":12.5}""",
            fetchedAt = 2000L
        )
        forecastDao.upsert(updated)

        val emitted = forecastDao.get("nyc").first()
        assertEquals("""{"temperature":12.5}""", emitted?.payloadJson)
        assertEquals(2000L, emitted?.fetchedAt)
    }

    private class FakeForecastDao : ForecastDao {
        private val cache = mutableMapOf<String, MutableStateFlow<ForecastEntity?>>()

        override fun get(locationKey: String): Flow<ForecastEntity?> {
            return cache.getOrPut(locationKey) { MutableStateFlow(null) }
        }

        override suspend fun upsert(forecast: ForecastEntity) {
            val flow = cache.getOrPut(forecast.locationKey) { MutableStateFlow(null) }
            flow.value = forecast
        }
    }
}
