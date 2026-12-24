package com.unibo.cyberopoli.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity

@Composable
fun CyberopoliTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalGameColors provides if (darkTheme) DarkGameColors else LightGameColors) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            motionScheme = MotionScheme.expressive(),
            shapes = CyberopoliShapes,
            typography = CyberopoliTypography,
            content = content,
        )
    }
}

// From this text scale, what fits on one row at the normal size no longer does.
private const val LARGE_TEXT_SCALE = 1.3f

/** Whether the system text is so large that rows have to stack, scroll or drop something. */
val isLargeText: Boolean
    @Composable
    @ReadOnlyComposable
    get() = LocalDensity.current.fontScale >= LARGE_TEXT_SCALE

/** The dark scheme, which adds the neon halos; read from the colours so previews and tests follow the theme they use. */
val ColorScheme.isDark: Boolean get() = surface.luminance() < 0.5f
