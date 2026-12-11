package com.unibo.cyberopoli.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale
import kotlin.reflect.KProperty1

/** WCAG contrast of the colour pairs listed in docs/design/design-system.md, in both themes. */
class ContrastTest {
    @Test
    fun textReachesAa() = assertContrast(TEXT_MIN_RATIO, textPairs)

    @Test
    fun graphicsReachThreeToOne() = assertContrast(GRAPHIC_MIN_RATIO, graphicPairs)

    private fun assertContrast(
        min: Double,
        pairs: List<Pair<Role, Role>>,
    ) {
        val failures =
            listOf("light" to LightColorScheme, "dark" to DarkColorScheme).flatMap { (theme, scheme) ->
                pairs
                    .map { (fg, bg) -> "$theme ${fg.name} on ${bg.name}" to contrast(fg.get(scheme), bg.get(scheme)) }
                    .filter { (_, ratio) -> ratio < min }
            }
        assertTrue(
            failures.joinToString("\n", "Below $min:1\n") { (pair, ratio) -> "$pair: %.2f".format(Locale.ROOT, ratio) },
            failures.isEmpty(),
        )
    }
}

private typealias Role = KProperty1<ColorScheme, Color>

private const val TEXT_MIN_RATIO = 4.5
private const val GRAPHIC_MIN_RATIO = 3.0

private fun contrast(
    a: Color,
    b: Color,
): Double {
    val (lighter, darker) = listOf(a.luminance(), b.luminance()).sortedDescending()
    return (lighter + 0.05) / (darker + 0.05)
}

// Foreground role to background role.
private val textPairs: List<Pair<Role, Role>> =
    listOf(
        ColorScheme::onPrimary to ColorScheme::primary,
        ColorScheme::onPrimaryContainer to ColorScheme::primaryContainer,
        ColorScheme::onSecondary to ColorScheme::secondary,
        ColorScheme::onSecondaryContainer to ColorScheme::secondaryContainer,
        ColorScheme::onTertiary to ColorScheme::tertiary,
        ColorScheme::onTertiaryContainer to ColorScheme::tertiaryContainer,
        ColorScheme::onError to ColorScheme::error,
        ColorScheme::onErrorContainer to ColorScheme::errorContainer,
        ColorScheme::onBackground to ColorScheme::background,
        ColorScheme::onSurface to ColorScheme::surface,
        ColorScheme::onSurface to ColorScheme::surfaceContainerHighest,
        ColorScheme::onSurfaceVariant to ColorScheme::surface,
        ColorScheme::onSurfaceVariant to ColorScheme::surfaceContainerHighest,
        ColorScheme::onSurfaceVariant to ColorScheme::surfaceVariant,
        ColorScheme::inverseOnSurface to ColorScheme::inverseSurface,
        ColorScheme::inversePrimary to ColorScheme::inverseSurface,
        ColorScheme::primary to ColorScheme::surface,
        ColorScheme::primary to ColorScheme::surfaceContainerHigh,
        ColorScheme::secondary to ColorScheme::surface,
        ColorScheme::tertiary to ColorScheme::surface,
        ColorScheme::error to ColorScheme::surface,
        ColorScheme::error to ColorScheme::surfaceContainerHigh,
        ColorScheme::onPrimaryFixed to ColorScheme::primaryFixed,
        ColorScheme::onPrimaryFixedVariant to ColorScheme::primaryFixed,
        ColorScheme::onSecondaryFixed to ColorScheme::secondaryFixed,
        ColorScheme::onTertiaryFixed to ColorScheme::tertiaryFixed,
    )

private val graphicPairs: List<Pair<Role, Role>> =
    listOf(
        ColorScheme::outline to ColorScheme::surface,
        ColorScheme::outline to ColorScheme::surfaceContainerHigh,
        ColorScheme::primary to ColorScheme::surfaceContainerHighest,
    )
