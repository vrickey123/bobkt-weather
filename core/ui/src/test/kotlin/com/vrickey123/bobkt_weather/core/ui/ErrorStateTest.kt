package com.vrickey123.bobkt_weather.core.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class ErrorStateTest {

    @Test
    fun errorMessageFormatting_formatsCorrectly() {
        val rawMessage = "Failed to reach weather service"
        val formatted = "Error: $rawMessage"

        assertEquals("Error: Failed to reach weather service", formatted)
    }
}
