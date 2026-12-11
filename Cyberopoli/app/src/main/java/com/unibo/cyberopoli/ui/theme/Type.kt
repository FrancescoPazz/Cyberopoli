package com.unibo.cyberopoli.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.unibo.cyberopoli.R

/** Sign lettering, all capitals: only for texts of up to three words. */
val Bungee = FontFamily(Font(R.font.bungee_regular))

val Rubik =
    FontFamily(
        Font(R.font.rubik_regular, FontWeight.Normal),
        Font(R.font.rubik_medium, FontWeight.Medium),
        Font(R.font.rubik_semibold, FontWeight.SemiBold),
        Font(R.font.rubik_bold, FontWeight.Bold),
    )

// The type scale table in docs/design/design-system.md, on top of the Material 3 defaults.
val CyberopoliTypography =
    Typography().run {
        Typography(
            displayLarge = displayLarge.bungee(size = 46, lineHeight = 51),
            displayMedium = displayMedium.bungee(size = 36, lineHeight = 42),
            displaySmall = displaySmall.bungee(size = 29, lineHeight = 35),
            headlineLarge = headlineLarge.bungee(size = 26, lineHeight = 32),
            headlineMedium = headlineMedium.bungee(size = 22, lineHeight = 29),
            headlineSmall = headlineSmall.bungee(size = 19, lineHeight = 26),
            titleLarge = titleLarge.rubik(FontWeight.SemiBold, size = 22, lineHeight = 28, tracking = 0.0),
            titleMedium = titleMedium.rubik(FontWeight.SemiBold, size = 16, lineHeight = 24, tracking = 0.15),
            titleSmall = titleSmall.rubik(FontWeight.SemiBold, size = 14, lineHeight = 20, tracking = 0.1),
            bodyLarge = bodyLarge.rubik(FontWeight.Normal, size = 16, lineHeight = 24, tracking = 0.5),
            bodyMedium = bodyMedium.rubik(FontWeight.Normal, size = 14, lineHeight = 20, tracking = 0.25),
            bodySmall = bodySmall.rubik(FontWeight.Normal, size = 12, lineHeight = 16, tracking = 0.4),
            labelLarge = labelLarge.rubik(FontWeight.Bold, size = 14, lineHeight = 20, tracking = 0.1),
            labelMedium = labelMedium.rubik(FontWeight.Medium, size = 12, lineHeight = 16, tracking = 0.5),
            labelSmall = labelSmall.rubik(FontWeight.Medium, size = 11, lineHeight = 16, tracking = 0.5),
        )
    }

private fun TextStyle.bungee(
    size: Int,
    lineHeight: Int,
) = copy(
    fontFamily = Bungee,
    fontWeight = FontWeight.Normal,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = 0.02.em,
)

private fun TextStyle.rubik(
    weight: FontWeight,
    size: Int,
    lineHeight: Int,
    tracking: Double,
) = copy(
    fontFamily = Rubik,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = tracking.sp,
)

// In the dark theme neon text is secondary lit towards white, with a secondary glow around it.
private const val NEON_LIGHT = 0.25f
private const val NEON_BLUR = 24f

/** This style in secondary, which glows like a neon sign in the dark theme. */
@Composable
@ReadOnlyComposable
fun TextStyle.neon(): TextStyle {
    val colors = MaterialTheme.colorScheme
    return if (colors.isDark) {
        copy(color = lerp(colors.secondary, Color.White, NEON_LIGHT), shadow = Shadow(colors.secondary, blurRadius = NEON_BLUR))
    } else {
        copy(color = colors.secondary)
    }
}
