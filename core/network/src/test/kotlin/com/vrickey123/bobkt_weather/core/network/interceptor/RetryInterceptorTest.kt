package com.vrickey123.bobkt_weather.core.network.interceptor

import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import java.io.IOException

class RetryInterceptorTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var client: OkHttpClient

    @Before
    fun setUp() {
        mockWebServer = MockWebServer()
        mockWebServer.start()
        client = OkHttpClient.Builder()
            .addInterceptor(
                RetryInterceptor(
                    maxAttempts = 3,
                    baseBackoffMs = 0L,
                    maxBackoffMs = 0L,
                ),
            )
            .build()
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun get_200Response_returnsImmediatelyWithoutRetry() {
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody("ok"))

        val request = Request.Builder().url(mockWebServer.url("/forecast")).get().build()
        client.newCall(request).execute().use { response ->
            assertEquals(200, response.code)
            assertEquals("ok", response.body.string())
        }
        assertEquals(1, mockWebServer.requestCount)
    }

    @Test
    fun get_404Response_doesNotRetry() {
        mockWebServer.enqueue(MockResponse().setResponseCode(404).setBody("not found"))

        val request = Request.Builder().url(mockWebServer.url("/missing")).get().build()
        client.newCall(request).execute().use { response ->
            assertEquals(404, response.code)
        }
        assertEquals(1, mockWebServer.requestCount)
    }

    @Test
    fun get_503Then200_retriesAndSucceeds() {
        mockWebServer.enqueue(MockResponse().setResponseCode(503).setBody("unavailable"))
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody("recovered"))

        val request = Request.Builder().url(mockWebServer.url("/forecast")).get().build()
        client.newCall(request).execute().use { response ->
            assertEquals(200, response.code)
            assertEquals("recovered", response.body.string())
        }
        assertEquals(2, mockWebServer.requestCount)
    }

    @Test
    fun get_persistent500_stopsAtMaxAttemptsAndReturns500() {
        repeat(3) { index ->
            mockWebServer.enqueue(MockResponse().setResponseCode(500).setBody("fail-$index"))
        }

        val request = Request.Builder().url(mockWebServer.url("/forecast")).get().build()
        client.newCall(request).execute().use { response ->
            assertEquals(500, response.code)
            assertEquals("fail-2", response.body.string())
        }
        assertEquals(3, mockWebServer.requestCount)
    }

    @Test
    fun postWithoutIdempotencyKey_500Response_doesNotRetry() {
        mockWebServer.enqueue(MockResponse().setResponseCode(500).setBody("error"))

        val request = Request.Builder()
            .url(mockWebServer.url("/submit"))
            .post("{}".toRequestBody())
            .build()
        client.newCall(request).execute().use { response ->
            assertEquals(500, response.code)
        }
        assertEquals(1, mockWebServer.requestCount)
    }

    @Test
    fun postWithIdempotencyKey_500Then200_retriesAndSucceeds() {
        mockWebServer.enqueue(MockResponse().setResponseCode(500).setBody("transient"))
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody("created"))

        val request = Request.Builder()
            .url(mockWebServer.url("/submit"))
            .header("Idempotency-Key", "key-123")
            .post("{}".toRequestBody())
            .build()
        client.newCall(request).execute().use { response ->
            assertEquals(200, response.code)
            assertEquals("created", response.body.string())
        }
        assertEquals(2, mockWebServer.requestCount)
    }

    @Test
    fun get_ioException_retriesUpToMaxAttemptsAndRethrows() {
        var attempts = 0
        val throwingClient = OkHttpClient.Builder()
            .addInterceptor(RetryInterceptor(maxAttempts = 3, baseBackoffMs = 0L, maxBackoffMs = 0L))
            .addInterceptor {
                attempts++
                throw IOException("timeout")
            }
            .build()

        val request = Request.Builder().url("https://example.com/forecast").get().build()
        try {
            throwingClient.newCall(request).execute()
            fail("Expected IOException to be thrown")
        } catch (e: IOException) {
            assertEquals("timeout", e.message)
        }
        assertEquals(3, attempts)
    }

    @Test
    fun get_nonIoException_doesNotRetryAndPropagates() {
        var attempts = 0
        val throwingClient = OkHttpClient.Builder()
            .addInterceptor(RetryInterceptor(maxAttempts = 3, baseBackoffMs = 0L, maxBackoffMs = 0L))
            .addInterceptor {
                attempts++
                throw IllegalStateException("bug")
            }
            .build()

        val request = Request.Builder().url("https://example.com/forecast").get().build()
        try {
            throwingClient.newCall(request).execute()
            fail("Expected IllegalStateException to be thrown")
        } catch (e: IllegalStateException) {
            assertEquals("bug", e.message)
        }
        assertEquals(1, attempts)
    }
}
