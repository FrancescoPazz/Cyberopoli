package com.unibo.cyberopoli.ui.theme

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.core.view.WindowCompat
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** The app has its own theme setting: the clock and the battery have to be readable on it, whatever the phone's theme. */
@RunWith(AndroidJUnit4::class)
class SystemBarsTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun barIconsFollowTheAppTheme() {
        var darkTheme by mutableStateOf(true)
        rule.setContent { SystemBars(darkTheme) }
        assertDarkIcons(false)

        darkTheme = false
        rule.waitForIdle()
        assertDarkIcons(true)

        darkTheme = true
        rule.waitForIdle()
        assertDarkIcons(false)
    }

    private fun assertDarkIcons(expected: Boolean) {
        val window = rule.activity.window
        val bars = WindowCompat.getInsetsController(window, window.decorView)
        assertEquals(expected, bars.isAppearanceLightStatusBars)
        assertEquals(expected, bars.isAppearanceLightNavigationBars)
    }
}
