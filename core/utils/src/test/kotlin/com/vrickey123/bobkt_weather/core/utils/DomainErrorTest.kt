package com.vrickey123.bobkt_weather.core.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DomainErrorTest {

    @Test
    fun notFound_isDomainError() {
        val error: DomainError = DomainError.NotFound
        assertTrue(error is DomainError)
    }

    @Test
    fun forbidden_isDomainError() {
        val error: DomainError = DomainError.Forbidden
        assertTrue(error is DomainError)
    }

    @Test
    fun badInput_isDomainError() {
        val error: DomainError = DomainError.BadInput
        assertTrue(error is DomainError)
    }

    @Test
    fun unknownError_holdsErrorCode() {
        val error = DomainError.Unknown(code = 500)
        assertEquals(500, error.code)
    }

    @Test
    fun domainException_wrapsDomainError() {
        val exception = DomainException(DomainError.NotFound)
        assertEquals(DomainError.NotFound, exception.error)
    }
}
