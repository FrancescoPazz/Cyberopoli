package com.unibo.cyberopoli.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.luminance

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

/** The dark scheme, which adds the neon halos; read from the colours so previews and tests follow the theme they use. */
val ColorScheme.isDark: Boolean get() = surface.luminance() < 0.5f
