package com.vrickey123.bobkt_weather.core.network.util

import com.vrickey123.bobkt_weather.core.utils.DomainError
import com.vrickey123.bobkt_weather.core.utils.DomainException
import retrofit2.HttpException

/**
 * Extension function for the Repository layer to map network responses.
 */
inline fun <T> runNetworkCatching(block: () -> T): Result<T> {
    return runCatching {
        block()
    }.recoverCatching { error ->
        when (error) {
            is retrofit2.HttpException -> {
                when (error.code()) {
                    400 -> throw DomainException(DomainError.BadInput)
                    403 -> throw DomainException(DomainError.Forbidden)
                    404 -> throw DomainException(DomainError.NotFound)
                    in 400..499 -> throw DomainException(DomainError.Unknown(error.code()))
                    else -> throw error
                }
            }
            else -> throw error
        }
    }
}