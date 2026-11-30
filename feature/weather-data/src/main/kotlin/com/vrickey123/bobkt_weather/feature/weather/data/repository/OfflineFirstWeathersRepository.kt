package com.vrickey123.bobkt_weather.feature.weather.data.repository

import com.example.core.database.dao.ForecastDao
import com.example.core.database.entity.ForecastEntity
import com.example.core.network.client.RemoteDataSource
import com.vrickey123.bobkt_weather.feature.weather.api.model.CurrentWeather
import com.vrickey123.bobkt_weather.feature.weather.api.model.Forecast
import com.vrickey123.bobkt_weather.feature.weather.api.model.HourWeather
import com.vrickey123.bobkt_weather.feature.weather.api.repository.WeathersRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Locale
import javax.inject.Inject

class OfflineFirstWeathersRepository @Inject constructor(
    private val forecastDao: ForecastDao,
    private val remoteDataSource: RemoteDataSource
) : WeathersRepository {

    @OptIn(InternalSerializationApi::class)
    override fun observeForecast(latitude: Double, longitude: Double): Flow<Forecast> = flow {
        val lat = 40.7143
        val long = -74.006
        val locationKey = "nyc"

        emitAll(
            forecastDao.get(locationKey)
                .onStart {
                    try {
                        val fresh = remoteDataSource.getForecast(lat, long)

                        val domainForecast = Forecast(
                            locationName = "New York",
                            current = CurrentWeather(
                                temperature = fresh.current.temperature2m,
                                windSpeed = fresh.current.windSpeed10m,
                                weatherCode = fresh.current.weatherCode
                            ),
                            hourly = fresh.hourly.time.indices.map { index ->
                                val timeStr = fresh.hourly.time[index]
                                val format = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US)
                                val timeMillis = format.parse(timeStr)?.time ?: 0L

                                HourWeather(
                                    timeMillis = timeMillis,
                                    temperature = fresh.hourly.temperature2m[index],
                                    weatherCode = fresh.hourly.weatherCode[index],
                                    precipitation = fresh.hourly.precipitation[index],
                                    windSpeed = fresh.hourly.windSpeed10m[index]
                                )
                            },
                            fetchedAtMillis = System.currentTimeMillis()
                        )

                        val entity = ForecastEntity(
                            locationKey = locationKey,
                            payloadJson = Json.encodeToString(domainForecast),
                            fetchedAt = System.currentTimeMillis()
                        )
                        forecastDao.upsert(entity)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                .map { entity ->
                    if (entity == null) null
                    else Json.decodeFromString<Forecast>(entity.payloadJson)
                }
                .filterNotNull()
        )
    }
}
