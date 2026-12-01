package com.vrickey123.bobkt_weather.feature.weather.data.repository

import com.vrickey123.bobkt_weather.core.database.TransactionRunner
import com.vrickey123.bobkt_weather.core.database.dao.ForecastDao
import com.vrickey123.bobkt_weather.core.database.dao.OutboxActionDao
import com.vrickey123.bobkt_weather.core.database.entity.OutboxActionEntity
import com.vrickey123.bobkt_weather.core.network.client.RemoteDataSource
import com.vrickey123.bobkt_weather.core.network.util.safeNetworkCall
import com.vrickey123.bobkt_weather.core.outbox.OutboxDispatcher
import com.vrickey123.bobkt_weather.core.utils.DataError
import com.vrickey123.bobkt_weather.core.utils.Result
import com.vrickey123.bobkt_weather.feature.weather.api.model.Coordinates
import com.vrickey123.bobkt_weather.feature.weather.api.model.FooActionKind
import com.vrickey123.bobkt_weather.feature.weather.api.model.Forecast
import com.vrickey123.bobkt_weather.feature.weather.api.repository.WeatherRepository
import com.vrickey123.bobkt_weather.feature.weather.data.mapper.toDomain
import com.vrickey123.bobkt_weather.feature.weather.data.mapper.toEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.withContext
import kotlinx.serialization.InternalSerializationApi
import java.util.UUID
import javax.inject.Inject

class OfflineFirstWeatherRepository @Inject constructor(
    private val transactionRunner: TransactionRunner,
    private val forecastDao: ForecastDao,
    private val outboxActionDao: OutboxActionDao,
    private val remoteDataSource: RemoteDataSource,
    private val outboxDispatcher: OutboxDispatcher
) : WeatherRepository {

    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    // L1 in-memory StateFlow: hot mirror of L2 Room cache for <100ms cold start
    private val l1 = MutableStateFlow<Result<Forecast, DataError.Local>?>(null)

    init {
        // Room's reactive Flow continuously hydrates the L1 in-memory mirror
        forecastDao.get(DEFAULT_COORDINATES.locationKey)
            .map { entity ->
                if (entity != null) {
                    Result.Success(entity.toDomain())
                } else {
                    Result.Error(DataError.Local.NOT_FOUND)
                }
            }
            .catch { emit(Result.Error(DataError.Local.CORRUPTED)) }
            .onEach { result -> l1.value = result }
            .launchIn(repositoryScope)
    }

    override fun observeForecast(): Flow<Result<Forecast, DataError.Local>> =
        l1.filterNotNull()

    @OptIn(InternalSerializationApi::class)
    override suspend fun refreshForecast(): Result<Unit, DataError.Network> =
        withContext(Dispatchers.IO) {
            val response = safeNetworkCall {
                remoteDataSource.getForecast(
                    DEFAULT_COORDINATES.latitude,
                    DEFAULT_COORDINATES.longitude
                )
            }
            when (response) {
                is Result.Success -> {
                    val entity = response.data.toEntity(
                        locationKey = DEFAULT_COORDINATES.locationKey,
                        locationName = "New York"
                    )
                    forecastDao.upsert(entity)
                    Result.Success(Unit)
                }
                is Result.Error -> Result.Error(response.error)
            }
        }

    override suspend fun performAction(
        itemId: String,
        kind: FooActionKind,
        payload: String?
    ): Result<Unit, DataError.Network> = withContext(Dispatchers.IO) {
        try {
            val actionId = UUID.randomUUID().toString()
            transactionRunner {
                outboxActionDao.insert(
                    OutboxActionEntity(
                        id = actionId,
                        itemId = itemId,
                        kind = kind.name,
                        payload = payload
                    )
                )
            }
            outboxDispatcher.kick()
            Result.Success(Unit)
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            Result.Error(DataError.Network.UNKNOWN)
        }
    }


    companion object {
        /**
         * TODO: Support forecasts for any location.
         * For a sample app highlighting architecture, a single hard-coded location is acceptable.
         * For a real app with dynamic locations:
         *  - l1 can be `val l1 = MutableStateFlow<Result<Map<String, Forecast>, DataError.Local>?>(null)`
         *  to hold `Map` of users Forecasts for their favorite locations.
         *  - Persist current `locationKey: String = longitude + latidue` in User Preferences
         *  - `ObserveForecastUseCase.invoke(coordinates: Coordinates)`
         * */
        private val DEFAULT_COORDINATES = Coordinates(
            latitude = 40.7143,
            longitude = -74.006,
            locationKey = "nyc"
        )
    }
}
