package com.vrickey123.bobkt_weather.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.vrickey123.bobkt_weather.core.database.dao.OutboxActionDao
import com.vrickey123.bobkt_weather.core.database.entity.OutboxActionEntity

import com.vrickey123.bobkt_weather.core.database.dao.ForecastDao
import com.vrickey123.bobkt_weather.core.database.entity.ForecastEntity

@Database(
    entities = [OutboxActionEntity::class, ForecastEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun outboxActionDao(): OutboxActionDao
    abstract fun forecastDao(): ForecastDao
}
