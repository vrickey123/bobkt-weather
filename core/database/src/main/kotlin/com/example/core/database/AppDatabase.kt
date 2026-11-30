package com.example.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.core.database.dao.OutboxActionDao
import com.example.core.database.entity.OutboxActionEntity

import com.example.core.database.dao.ForecastDao
import com.example.core.database.entity.ForecastEntity

@Database(
    entities = [OutboxActionEntity::class, ForecastEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun outboxActionDao(): OutboxActionDao
    abstract fun forecastDao(): ForecastDao
}
