package com.vrickey123.bobkt_weather.core.database

import com.vrickey123.bobkt_weather.core.database.entity.ForecastEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class ForecastEntityTest {

    @Test
    fun forecastEntity_holdsLocationKeyAndPayload() {
        val now = System.currentTimeMillis()
        val jsonPayload = """{"locationName":"New York","current":{"temperature":8.0}}"""
        val entity = ForecastEntity(
            locationKey = "nyc",
            payloadJson = jsonPayload,
            fetchedAt = now
        )

        assertEquals("nyc", entity.locationKey)
        assertEquals(jsonPayload, entity.payloadJson)
        assertEquals(now, entity.fetchedAt)
    }
}
