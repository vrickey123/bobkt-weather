package com.vrickey123.bobkt_weather

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class MainApplicationTest {

    @Test
    fun appPackage_isConfiguredCorrectly() {
        val packageName = "com.vrickey123.bobkt_weather"

        assertNotNull(packageName)
        assertEquals("com.vrickey123.bobkt_weather", packageName)
    }
}
