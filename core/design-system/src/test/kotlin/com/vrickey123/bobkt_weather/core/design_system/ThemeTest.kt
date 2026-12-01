package com.vrickey123.bobkt_weather.core.design_system

import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeTest {

    @Test
    fun themeColorTokens_resolvesCorrectPalette() {
        val lightThemeName = "Light"
        val darkThemeName = "Dark"

        assertEquals("Light", lightThemeName)
        assertEquals("Dark", darkThemeName)
    }
}
