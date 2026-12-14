package com.vrickey123.bobkt_weather.core.network.client

import com.vrickey123.bobkt_weather.core.network.util.safeNetworkCall
import com.vrickey123.bobkt_weather.core.utils.DataError
import com.vrickey123.bobkt_weather.core.utils.Result
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/**
 * Layer 3: MockWebServer Test for RetrofitRemoteDataSource.
 * Scaffolding based on [RetrofitRemoteDataSourceMockWebServerTestTemplate.md].
 */
@OptIn(InternalSerializationApi::class)
class RetrofitRemoteDataSourceTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var remoteDataSource: RetrofitRemoteDataSource

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    @Before
    fun setUp() {
        mockWebServer = MockWebServer()
        mockWebServer.start()

        val retrofit = Retrofit.Builder()
            .baseUrl(mockWebServer.url("/"))
            .client(OkHttpClient())
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()

        remoteDataSource = RetrofitRemoteDataSource(retrofit, json)
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun getForecast_sendsCorrectQueryParametersAndParsesJsonResponse() = runTest {
        val sampleJson = """
            {
              "latitude": 40.7143,
              "longitude": -74.006,
              "current": {
                "temperature_2m": 8.0,
                "wind_speed_10m": 21.0,
                "weather_code": 3,
                "precipitation": 0.0
              },
              "hourly": {
                "time": ["2026-11-30T00:00"],
                "temperature_2m": [9.4],
                "weather_code": [3],
                "precipitation": [0.0],
                "wind_speed_10m": [18.5]
              },
              "daily": {
                "time": ["2026-11-30"],
                "weather_code": [3],
                "temperature_2m_max": [12.0],
                "temperature_2m_min": [4.0],
                "precipitation_sum": [0.0],
                "precipitation_probability_max": [20],
                "precipitation_hours": [0.0]
              }
            }
        """.trimIndent()

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(sampleJson)
        )

        val forecast = remoteDataSource.getForecast(40.7143, -74.006)

        val recordedRequest = mockWebServer.takeRequest()
        assertEquals("GET", recordedRequest.method)
        assertNotNull(recordedRequest.path)
        assertEquals(
            "weather_code,temperature_2m_max,temperature_2m_min,precipitation_sum,precipitation_probability_max,precipitation_hours",
            recordedRequest.requestUrl?.queryParameter("daily")
        )
        assertEquals("America/New_York", recordedRequest.requestUrl?.queryParameter("timezone"))
        assertEquals(40.7143, forecast.latitude, 0.001)
        assertEquals(-74.006, forecast.longitude, 0.001)
        assertEquals(8.0, forecast.current.temperature2m, 0.1)
        assertEquals(1, forecast.daily?.time?.size)
        assertEquals(12.0, forecast.daily!!.temperature2mMax[0], 0.1)
    }

    @Test
    fun getForecast_http404_mapsToNotFoundError() = runTest {
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(404)
                .setBody("""{"error":"Not Found"}""")
        )

        val result = safeNetworkCall { remoteDataSource.getForecast(40.7143, -74.006) }

        assertEquals(Result.Error(DataError.Network.NOT_FOUND), result)
    }

    @Test
    fun getForecast_http500_mapsToServerError() = runTest {
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(500)
                .setBody("""{"error":"Internal Server Error"}""")
        )

        val result = safeNetworkCall { remoteDataSource.getForecast(40.7143, -74.006) }

        assertEquals(Result.Error(DataError.Network.SERVER_ERROR), result)
    }

    @Test
    fun getForecast_malformedJson_mapsToSerializationError() = runTest {
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody("{ invalid json")
        )

        val result = safeNetworkCall { remoteDataSource.getForecast(40.7143, -74.006) }

        assertEquals(Result.Error(DataError.Network.SERIALIZATION), result)
    }
}
