package com.vrickey123.bobkt_weather.core.network.client

import com.vrickey123.bobkt_weather.core.network.model.NetworkForecast
import retrofit2.Retrofit
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Relative paths omit a leading `/` so they resolve against the versioned `baseUrl`
 * (e.g., `https://api.open-meteo.com/v1/` + `forecast` -> `https://api.open-meteo.com/v1/forecast`).
 */
private interface RetrofitApi {
    @GET("forecast")
    suspend fun getForecast(
        @Query("latitude") lat: Double,
        @Query("longitude") long: Double,
        @Query("daily") daily: String = "weather_code,temperature_2m_max,temperature_2m_min,precipitation_sum,precipitation_probability_max,precipitation_hours",
        @Query("hourly") hourly: String = "temperature_2m,weather_code,precipitation,wind_speed_10m",
        @Query("current") current: String = "temperature_2m,precipitation,weather_code,wind_speed_10m",
        @Query("timezone") timezone: String = "America/New_York"
    ): NetworkForecast
}

class RetrofitRemoteDataSource(
    retrofit: Retrofit,
) : RemoteDataSource {
    private val api = retrofit.create(RetrofitApi::class.java)

    override suspend fun getForecast(lat: Double, long: Double): NetworkForecast =
        api.getForecast(lat, long)
}
