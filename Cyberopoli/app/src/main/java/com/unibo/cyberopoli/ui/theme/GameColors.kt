package com.unibo.cyberopoli.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Colours of the game cabinet (board frame, die, bulbs) that are not part of ColorScheme. */
@Immutable
data class GameColors(
    val ink: Color,
    val bulbOn: Color,
    val bulbOff: Color,
    val dieFace: Color,
)

internal val LightGameColors =
    GameColors(
        ink = Color(0xFF14091F),
        bulbOn = Color(0xFFE0A100),
        bulbOff = LightColorScheme.onSurface.copy(alpha = 0.14f),
        dieFace = Color.White,
    )

// The dark theme draws the cabinet outlines with primary instead of ink.
internal val DarkGameColors =
    GameColors(
        ink = DarkColorScheme.primary,
        bulbOn = Color(0xFFFFE08A),
        bulbOff = DarkColorScheme.onSurface.copy(alpha = 0.14f),
        dieFace = Color.White,
    )

val LocalGameColors = staticCompositionLocalOf { LightGameColors }

val MaterialTheme.gameColors: GameColors
    @Composable
    @ReadOnlyComposable
    get() = LocalGameColors.current
