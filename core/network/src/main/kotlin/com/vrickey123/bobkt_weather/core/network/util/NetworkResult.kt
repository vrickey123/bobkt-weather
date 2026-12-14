package com.vrickey123.bobkt_weather.core.network.util

import com.vrickey123.bobkt_weather.core.utils.DataError
import com.vrickey123.bobkt_weather.core.utils.Result
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.nio.channels.UnresolvedAddressException

/**
 * Executes a DTO-returning network call and translates transport, serialization,
 * and HTTP status failures into typed [DataError.Network] values inside [Result].
 *
 * Intentionally non-`inline` so [HttpException] remains encapsulated inside `:core:network`
 * and callers in `:feature:*-data` do not need Retrofit on their compile classpath.
 */
suspend fun <T> safeNetworkCall(
    execute: suspend () -> T
): Result<T, DataError.Network> {
    return try {
        val result = execute()
        Result.Success(result)
    } catch (e: UnresolvedAddressException) {
        Result.Error(DataError.Network.NO_INTERNET)
    } catch (e: UnknownHostException) {
        Result.Error(DataError.Network.NO_INTERNET)
    } catch (e: SocketTimeoutException) {
        Result.Error(DataError.Network.REQUEST_TIMEOUT)
    } catch (e: SerializationException) {
        Result.Error(DataError.Network.SERIALIZATION)
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        val mappedError = when (e.code()) {
            400 -> DataError.Network.BAD_INPUT
            401 -> DataError.Network.UNAUTHORIZED
            403 -> DataError.Network.FORBIDDEN
            404 -> DataError.Network.NOT_FOUND
            408 -> DataError.Network.REQUEST_TIMEOUT
            429 -> DataError.Network.TOO_MANY_REQUESTS
            in 500..599 -> DataError.Network.SERVER_ERROR
            else -> DataError.Network.UNKNOWN
        }
        Result.Error(mappedError)
    } catch (e: Exception) {
        Result.Error(DataError.Network.UNKNOWN)
    }
}
