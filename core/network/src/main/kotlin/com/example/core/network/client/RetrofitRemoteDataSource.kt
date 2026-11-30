package com.example.core.network.client

import com.example.core.network.model.NetworkDetail
import com.example.core.network.model.NetworkForecast
import com.example.core.network.model.NetworkItem
import com.example.core.network.model.NetworkItemsPage
import com.example.core.network.model.NetworkOutboxActionRequest
import com.example.core.network.model.NetworkOutboxActionResponse
import kotlinx.serialization.json.Json
import retrofit2.Retrofit
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

private interface RetrofitApi {
    @GET("items")
    suspend fun getItems(@Query("cursor") cursor: String?, @Query("limit") limit: Int): NetworkItemsPage

    @GET("items/{id}")
    suspend fun getItemDetail(@Path("id") itemId: String): NetworkItem

    @GET("details/{id}")
    suspend fun getDetail(@Path("id") itemId: String): NetworkDetail

    @POST("items/{id}/actions")
    suspend fun performAction(
        @Path("id") itemId: String,
        @Query("actionId") actionId: String,
        @Body action: NetworkOutboxActionRequest
    ): NetworkOutboxActionResponse

    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") lat: Double,
        @Query("longitude") long: Double,
        @Query("hourly") hourly: String = "temperature_2m,weather_code,precipitation,wind_speed_10m",
        @Query("current") current: String = "temperature_2m,precipitation,weather_code,wind_speed_10m"
    ): NetworkForecast
}

class RetrofitRemoteDataSource(
    retrofit: Retrofit,
    private val networkJson: Json
) : RemoteDataSource {
    private val api = retrofit.create(RetrofitApi::class.java)

    override suspend fun getItems(cursor: String?, limit: Int): NetworkItemsPage = api.getItems(cursor, limit)
    override suspend fun getItemDetail(itemId: String): NetworkItem = api.getItemDetail(itemId)
    override suspend fun getDetail(itemId: String): NetworkDetail = api.getDetail(itemId)
    override suspend fun performAction(
        itemId: String,
        actionId: String,
        action: NetworkOutboxActionRequest
    ): NetworkOutboxActionResponse = api.performAction(itemId, actionId, action)

    override suspend fun getForecast(lat: Double, long: Double): NetworkForecast = api.getForecast(lat, long)
}
