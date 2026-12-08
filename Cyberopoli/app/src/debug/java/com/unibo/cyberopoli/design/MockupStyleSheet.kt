package com.unibo.cyberopoli.design

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.unibo.cyberopoli.R

/** Tokens of one direction, light and dark side by side. */
@Composable
internal fun MockStyleSheet(direction: Direction) {
    DirectionTheme(direction, dark = true) {
        Column(
            Modifier
                .fillMaxSize()
                .background(Color(0xFF0E0F12))
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(stringResource(direction.nameRes), style = MaterialTheme.typography.headlineMedium, color = Color.White)
            Text(stringResource(direction.conceptRes), style = MaterialTheme.typography.bodyMedium, color = Color(0xFFC8CCD2))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DirectionTheme(direction, dark = false) { SchemeColumn(stringResource(R.string.mock_light), Modifier.weight(1f)) }
                DirectionTheme(direction, dark = true) { SchemeColumn(stringResource(R.string.mock_dark), Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun SchemeColumn(
    title: String,
    modifier: Modifier = Modifier,
) {
    val s = MaterialTheme.colorScheme
    val t = MaterialTheme.typography
    Surface(modifier, color = s.surface, shape = MaterialTheme.shapes.large) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = t.titleSmall, color = s.onSurface)
            Swatch("primary", s.primary, s.onPrimary)
            Swatch("primaryContainer", s.primaryContainer, s.onPrimaryContainer)
            Swatch("secondary", s.secondary, s.onSecondary)
            Swatch("secondaryContainer", s.secondaryContainer, s.onSecondaryContainer)
            Swatch("tertiary", s.tertiary, s.onTertiary)
            Swatch("tertiaryContainer", s.tertiaryContainer, s.onTertiaryContainer)
            Swatch("error", s.error, s.onError)
            Swatch("surface", s.surface, s.onSurface, outline = s.outlineVariant)
            Swatch("surfaceContainer", s.surfaceContainer, s.onSurface)
            Swatch("surfaceContainerHighest", s.surfaceContainerHighest, s.onSurfaceVariant)
            Swatch("inverseSurface", s.inverseSurface, s.inverseOnSurface)
            Swatch("outline", s.outline, s.surface)
            Text(stringResource(R.string.app_name), style = t.headlineSmall, color = s.onSurface)
            Text(stringResource(R.string.mock_your_turn), style = t.titleMedium, color = s.primary)
            Text(stringResource(R.string.mock_sample_body), style = t.bodyMedium, color = s.onSurfaceVariant)
            PrimaryAction(stringResource(R.string.roll_dice), icon = null, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                // "Rifiuta" is the longer label: in a half-width column it needs the bigger share
                SecondaryAction(stringResource(R.string.decline), Modifier.weight(1.4f))
                DestructiveAction(stringResource(R.string.exit), Modifier.weight(1f))
            }
            Row(
                Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                mockPalette.forEach { (color, token) -> TokenGlyph(token, color, 24.dp) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(MaterialTheme.shapes.small, MaterialTheme.shapes.medium, MaterialTheme.shapes.large).forEach { shape ->
                    Box(
                        Modifier
                            .weight(1f)
                            .height(34.dp)
                            .background(s.surfaceContainerHigh, shape)
                            .border(1.dp, s.outline, shape),
                    )
                }
            }
        }
    }
}

@Composable
private fun Swatch(
    role: String,
    color: Color,
    on: Color,
    outline: Color? = null,
) {
    val shape = MaterialTheme.shapes.extraSmall
    Box(
        Modifier
            .fillMaxWidth()
            .height(26.dp)
            .background(color, shape)
            .then(if (outline != null) Modifier.border(1.dp, outline, shape) else Modifier)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                role,
                style = MaterialTheme.typography.labelSmall,
                color = on,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                "#${Integer.toHexString(color.toArgb()).takeLast(6).uppercase()}",
                style = MaterialTheme.typography.labelSmall,
                color = on,
            )
        }
    }
}
