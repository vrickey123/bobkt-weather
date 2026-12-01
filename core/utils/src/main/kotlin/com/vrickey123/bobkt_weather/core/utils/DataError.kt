package com.vrickey123.bobkt_weather.core.utils

sealed interface RootError

sealed interface DataError : RootError {

    enum class Network : DataError {
        NO_INTERNET,
        REQUEST_TIMEOUT,
        UNAUTHORIZED,
        FORBIDDEN,
        NOT_FOUND,
        TOO_MANY_REQUESTS,
        SERVER_ERROR,
        SERIALIZATION,
        BAD_INPUT,
        UNKNOWN
    }

    enum class Local : DataError {
        DISK_FULL,
        NOT_FOUND,
        CORRUPTED
    }
}

sealed interface AuthError : RootError {
    enum class Registration : AuthError {
        EMAIL_TAKEN,
        PASSWORD_TOO_WEAK
    }
}
