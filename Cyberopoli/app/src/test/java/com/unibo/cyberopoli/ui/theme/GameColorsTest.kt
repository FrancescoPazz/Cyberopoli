package com.unibo.cyberopoli.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GameColorsTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun eachThemeProvidesItsGameColors() {
        lateinit var light: GameColors
        lateinit var dark: GameColors
        var darkPrimary = Color.Unspecified
        var darkOnSurface = Color.Unspecified
        compose.setContent {
            CyberopoliTheme(darkTheme = false) { light = MaterialTheme.gameColors }
            CyberopoliTheme(darkTheme = true) {
                dark = MaterialTheme.gameColors
                darkPrimary = MaterialTheme.colorScheme.primary
                darkOnSurface = MaterialTheme.colorScheme.onSurface
            }
        }
        compose.waitForIdle()

        assertEquals(Color(0xFF14091F), light.ink)
        assertEquals(Color(0xFFE0A100), light.bulbOn)
        // In the dark theme the cabinet outlines are primary, and unlit bulbs are onSurface at 14%.
        assertEquals(darkPrimary, dark.ink)
        assertEquals(Color(0xFFFFE08A), dark.bulbOn)
        assertEquals(darkOnSurface.copy(alpha = 0.14f), dark.bulbOff)
        assertEquals(Color.White, dark.dieFace)
    }
}
