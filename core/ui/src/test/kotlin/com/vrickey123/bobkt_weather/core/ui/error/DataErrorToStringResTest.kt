package com.vrickey123.bobkt_weather.core.ui.error

import com.vrickey123.bobkt_weather.core.ui.R
import com.vrickey123.bobkt_weather.core.utils.AuthError
import com.vrickey123.bobkt_weather.core.utils.DataError
import com.vrickey123.bobkt_weather.core.utils.RootError
import org.junit.Assert.assertEquals
import org.junit.Test

class DataErrorToStringResTest {

    @Test
    fun networkError_toStringRes_mapsEveryVariant() {
        assertEquals(R.string.error_no_internet, DataError.Network.NO_INTERNET.toStringRes())
        assertEquals(R.string.error_timeout, DataError.Network.REQUEST_TIMEOUT.toStringRes())
        assertEquals(R.string.error_invalid_credentials, DataError.Network.UNAUTHORIZED.toStringRes())
        assertEquals(R.string.error_rate_limited, DataError.Network.TOO_MANY_REQUESTS.toStringRes())
        assertEquals(R.string.error_server, DataError.Network.SERVER_ERROR.toStringRes())
        assertEquals(R.string.error_invalid_input, DataError.Network.BAD_INPUT.toStringRes())
        assertEquals(R.string.error_unknown, DataError.Network.FORBIDDEN.toStringRes())
        assertEquals(R.string.error_unknown, DataError.Network.NOT_FOUND.toStringRes())
        assertEquals(R.string.error_unknown, DataError.Network.SERIALIZATION.toStringRes())
        assertEquals(R.string.error_unknown, DataError.Network.UNKNOWN.toStringRes())
    }

    @Test
    fun localError_toStringRes_mapsEveryVariant() {
        assertEquals(R.string.error_disk_full, DataError.Local.DISK_FULL.toStringRes())
        assertEquals(R.string.error_not_found, DataError.Local.NOT_FOUND.toStringRes())
        assertEquals(R.string.error_local_corrupted, DataError.Local.CORRUPTED.toStringRes())
    }

    @Test
    fun rootError_toStringRes_delegatesAllSubtypes() {
        val networkError: RootError = DataError.Network.SERVER_ERROR
        val localError: RootError = DataError.Local.CORRUPTED
        val emailTaken: RootError = AuthError.Registration.EMAIL_TAKEN
        val weakPassword: RootError = AuthError.Registration.PASSWORD_TOO_WEAK

        assertEquals(R.string.error_server, networkError.toStringRes())
        assertEquals(R.string.error_local_corrupted, localError.toStringRes())
        assertEquals(R.string.error_email_taken, emailTaken.toStringRes())
        assertEquals(R.string.error_password_too_weak, weakPassword.toStringRes())
    }
}
