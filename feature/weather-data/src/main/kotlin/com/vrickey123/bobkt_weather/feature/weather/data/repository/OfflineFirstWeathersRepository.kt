package com.vrickey123.bobkt_weather.feature.weather.data.repository

import com.vrickey123.bobkt_weather.core.database.dao.ForecastDao
import com.vrickey123.bobkt_weather.core.network.client.RemoteDataSource
import com.vrickey123.bobkt_weather.feature.weather.api.model.Forecast
import com.vrickey123.bobkt_weather.feature.weather.api.repository.WeathersRepository
import com.vrickey123.bobkt_weather.feature.weather.data.mapper.toDomain
import com.vrickey123.bobkt_weather.feature.weather.data.mapper.toEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.withContext
import kotlinx.serialization.InternalSerializationApi
import javax.inject.Inject

class OfflineFirstWeathersRepository @Inject constructor(
    private val forecastDao: ForecastDao,
    private val remoteDataSource: RemoteDataSource
) : WeathersRepository {

    private val locationKey = "nyc"
    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    // L1 in-memory StateFlow: hot mirror of L2 Room cache for <100ms cold start
    private val l1 = MutableStateFlow<Forecast?>(null)

    init {
        // Room's reactive L2 Flow continuously hydrates the L1 in-memory mirror
        forecastDao.get(locationKey)
            .onEach { entity ->
                if (entity != null) {
                    try {
                        l1.value = entity.toDomain()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
            .launchIn(repositoryScope)
    }

    override fun observeForecast(latitude: Double, longitude: Double): Flow<Forecast> {
        return l1.filterNotNull().onStart {
            refresh(latitude, longitude)
        }
    }

    @OptIn(InternalSerializationApi::class)
    suspend fun refresh(latitude: Double = 40.7143, longitude: Double = -74.006) = withContext(Dispatchers.IO) {
        try {
            val fresh = remoteDataSource.getForecast(latitude, longitude)

            // Map Network item -> Local Room Entity using toEntity() mapper
            val entity = fresh.toEntity(locationKey = locationKey, locationName = "New York")

            // Write to L2 Room database; L1 automatically hydrates via reactive observer
            forecastDao.upsert(entity)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
