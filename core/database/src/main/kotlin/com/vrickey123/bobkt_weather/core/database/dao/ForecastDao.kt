package com.vrickey123.bobkt_weather.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.vrickey123.bobkt_weather.core.database.entity.ForecastEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ForecastDao {
    @Query("SELECT * FROM forecast_cache WHERE locationKey = :locationKey")
    fun get(locationKey: String): Flow<ForecastEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(forecast: ForecastEntity)
}
