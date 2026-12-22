package com.vrickey123.bobkt_weather.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.vrickey123.bobkt_weather.core.database.dao.ForecastDao
import com.vrickey123.bobkt_weather.core.database.entity.ForecastEntity

@Database(
    entities = [ForecastEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun forecastDao(): ForecastDao
}
