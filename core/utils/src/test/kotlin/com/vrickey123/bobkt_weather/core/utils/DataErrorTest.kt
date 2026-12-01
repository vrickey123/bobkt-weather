package com.vrickey123.bobkt_weather.core.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DataErrorTest {

    @Test
    fun rootError_canBeAssignedToDataErrorNetwork() {
        val error: RootError = DataError.Network.NO_INTERNET
        assertTrue(error is DataError.Network)
    }

    @Test
    fun rootError_canBeAssignedToDataErrorLocal() {
        val error: RootError = DataError.Local.NOT_FOUND
        assertTrue(error is DataError.Local)
    }

    @Test
    fun rootError_canBeAssignedToAuthError() {
        val error: RootError = AuthError.Registration.EMAIL_TAKEN
        assertTrue(error is AuthError.Registration)
    }

    @Test
    fun resultSuccess_wrapsDataSuccessfully() {
        val successResult = Result.Success("Test Data")
        assertEquals("Test Data", successResult.data)
    }

    @Test
    fun resultError_wrapsErrorSuccessfully() {
        val errorResult = Result.Error(DataError.Network.UNAUTHORIZED)
        assertEquals(DataError.Network.UNAUTHORIZED, errorResult.error)
    }
}
