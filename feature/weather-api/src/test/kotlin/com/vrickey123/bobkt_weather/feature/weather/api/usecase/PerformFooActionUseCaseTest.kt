package com.vrickey123.bobkt_weather.feature.weather.api.usecase

import com.vrickey123.bobkt_weather.core.utils.DataError
import com.vrickey123.bobkt_weather.core.utils.Result
import com.vrickey123.bobkt_weather.feature.weather.api.model.FooActionKind
import com.vrickey123.bobkt_weather.feature.weather.api.model.Forecast
import com.vrickey123.bobkt_weather.feature.weather.api.repository.WeatherRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class PerformFooActionUseCaseTest {

    private val recordedActions = mutableListOf<Triple<String, FooActionKind, String?>>()
    private var nextActionResult: Result<Unit, DataError.Network> = Result.Success(Unit)

    private val fakeRepository = object : WeatherRepository {
        override fun observeForecast(latitude: Double, longitude: Double): Flow<Result<Forecast, DataError.Local>> =
            emptyFlow()

        override suspend fun refreshForecast(latitude: Double, longitude: Double): Result<Unit, DataError.Network> =
            Result.Success(Unit)

        override suspend fun performAction(
            itemId: String,
            kind: FooActionKind,
            payload: String?
        ): Result<Unit, DataError.Network> {
            recordedActions.add(Triple(itemId, kind, payload))
            return nextActionResult
        }
    }

    private val useCase = PerformFooActionUseCase(fakeRepository)

    @Test
    fun comment_withBlankPayload_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException::class.java) {
            kotlinx.coroutines.runBlocking {
                useCase(itemId = "nyc", kind = FooActionKind.COMMENT, payload = "   ")
            }
        }
        assertTrue(recordedActions.isEmpty())
    }

    @Test
    fun comment_withExceedingPayload_throwsIllegalArgumentException() {
        val longPayload = "a".repeat(501)
        assertThrows(IllegalArgumentException::class.java) {
            kotlinx.coroutines.runBlocking {
                useCase(itemId = "nyc", kind = FooActionKind.COMMENT, payload = longPayload)
            }
        }
        assertTrue(recordedActions.isEmpty())
    }

    @Test
    fun likeAction_delegatesToRepositoryAndReturnsResult() = runTest {
        val result = useCase(itemId = "nyc", kind = FooActionKind.LIKE)

        assertEquals(Result.Success(Unit), result)
        assertEquals(listOf(Triple("nyc", FooActionKind.LIKE, null)), recordedActions)
    }

    @Test
    fun likeAction_whenRepositoryReturnsError_propagatesError() = runTest {
        nextActionResult = Result.Error(DataError.Network.NO_INTERNET)

        val result = useCase(itemId = "nyc", kind = FooActionKind.LIKE)

        assertEquals(Result.Error(DataError.Network.NO_INTERNET), result)
    }
}
