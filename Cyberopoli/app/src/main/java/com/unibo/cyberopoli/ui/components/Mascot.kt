package com.unibo.cyberopoli.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.ui.theme.CyberopoliTheme
import com.unibo.cyberopoli.ui.theme.isDark
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val OutlineWidth = 2.5.dp
private val HaloWidth = 7.5.dp

/** The masked gentleman as a sticker: full colour, with a primary outline and, in the dark theme, a faint halo. */
@Composable
fun MascotSticker(
    size: Dp,
    modifier: Modifier = Modifier,
) {
    val painter = painterResource(R.drawable.logo)
    val outline = MaterialTheme.colorScheme.primary
    val dark = MaterialTheme.colorScheme.isDark
    Spacer(
        modifier
            .size(size)
            .drawWithCache {
                // The outline is the picture stamped in primary around itself; it is recorded once and replayed.
                val inset = HaloWidth.toPx()
                val art = Size(this.size.width - 2 * inset, this.size.height - 2 * inset)
                val layer = obtainGraphicsLayer()
                layer.record {
                    translate(inset, inset) {
                        if (dark) stamp(painter, art, HaloWidth.toPx(), outline, alpha = 0.10f)
                        stamp(painter, art, OutlineWidth.toPx(), outline, alpha = 1f)
                        with(painter) { draw(art) }
                    }
                }
                onDrawBehind { drawLayer(layer) }
            },
    )
}

private fun DrawScope.stamp(
    painter: Painter,
    art: Size,
    radius: Float,
    color: Color,
    alpha: Float,
) {
    val tint = ColorFilter.tint(color, BlendMode.SrcIn)
    repeat(STAMPS) { i ->
        val angle = i * 2 * PI / STAMPS
        translate((cos(angle) * radius).toFloat(), (sin(angle) * radius).toFloat()) {
            with(painter) { draw(art, alpha, tint) }
        }
    }
}

private const val STAMPS = 16

// In the dark theme the letters are primary lit towards white, so the glow around them reads as neon.
private const val NEON_LIGHT = 0.55f

/** “Cyberopoli” as lettering on a sign: lit primary, and glowing in the dark theme. */
@Composable
fun Wordmark(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val dark = colors.isDark
    Text(
        stringResource(R.string.app_name),
        modifier = modifier,
        style =
            MaterialTheme.typography.headlineSmall.copy(
                color = if (dark) lerp(colors.primary, Color.White, NEON_LIGHT) else colors.primary,
                shadow = Shadow(colors.primary.copy(alpha = if (dark) 0.95f else 0.35f), blurRadius = if (dark) 26f else 8f),
            ),
    )
}

@PreviewLightDark
@Composable
internal fun MascotPreview() {
    CyberopoliTheme {
        Surface {
            Column(
                Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                MascotSticker(size = 132.dp)
                Wordmark()
            }
        }
    }
}
