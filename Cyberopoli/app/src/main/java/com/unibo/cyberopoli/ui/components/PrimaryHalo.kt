package com.unibo.cyberopoli.ui.components

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.unibo.cyberopoli.ui.theme.isDark

private const val DARK_GLOW = 0.22f
private const val LIGHT_GLOW = 0.10f

/** The background of the cabinet's screens: the surface, lit in primary from the top. */
fun Modifier.primaryHalo(colors: ColorScheme): Modifier =
    drawWithCache {
        val glow = colors.primary.copy(alpha = if (colors.isDark) DARK_GLOW else LIGHT_GLOW)
        val light = Brush.radialGradient(listOf(glow, Color.Transparent), center = Offset(size.width / 2, 0f), radius = size.width)
        onDrawBehind {
            drawRect(colors.surface)
            drawRect(light)
        }
    }
