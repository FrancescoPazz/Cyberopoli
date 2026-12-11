package com.unibo.cyberopoli.ui.theme

import android.view.ContextThemeWrapper
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.unibo.cyberopoli.R
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** The launch window is painted before Compose runs: it has to match the theme's surface, or it flashes. */
@RunWith(AndroidJUnit4::class)
class WindowBackgroundTest {
    @Test
    fun lightWindowIsTheLightSurface() = assertWindowBackground(LightColorScheme.surface)

    @Test
    @Config(qualifiers = "night")
    fun darkWindowIsTheDarkSurface() = assertWindowBackground(DarkColorScheme.surface)

    private fun assertWindowBackground(surface: Color) {
        val context = ContextThemeWrapper(ApplicationProvider.getApplicationContext(), R.style.Theme_Cyberopoli)
        val attributes = context.obtainStyledAttributes(intArrayOf(android.R.attr.windowBackground))
        val background = attributes.getColor(0, 0)
        attributes.recycle()
        assertEquals(Integer.toHexString(surface.toArgb()), Integer.toHexString(background))
    }
}
