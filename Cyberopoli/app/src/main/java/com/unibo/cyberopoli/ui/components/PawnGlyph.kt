package com.unibo.cyberopoli.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.unibo.cyberopoli.ui.theme.CyberopoliTheme
import com.unibo.cyberopoli.util.PawnShape
import com.unibo.cyberopoli.util.PlayerColorUtils
import kotlin.math.cos
import kotlin.math.sin

private val RingWidth = 2.5.dp

// Proportions of the mockup's pawns: the halo is 7 rings wide, the highlight sits up and to the left.
private const val HALO_RINGS = 7
private const val HIGHLIGHT_X = 0.4f
private const val HIGHLIGHT_Y = 0.38f
private const val SQUARE_CORNER = 0.22f
private const val TRIANGLE_LIFT = 0.08f
private const val HEXAGON_SIDES = 6
private const val HEXAGON_STEP = 360.0 / HEXAGON_SIDES

/** A player's pawn in 2D: their colour in their shape, ringed in onSurface so every colour stands out on both themes. */
@Composable
fun PawnGlyph(
    color: Color,
    shape: PawnShape,
    modifier: Modifier = Modifier,
    isCurrent: Boolean = false,
) {
    val ring = MaterialTheme.colorScheme.onSurface
    Canvas(modifier) {
        val ringWidth = RingWidth.toPx()
        val path = pawnPath(shape, size, inset = ringWidth)
        if (isCurrent) drawPath(path, color.copy(alpha = 0.30f), style = Stroke(ringWidth * HALO_RINGS, join = StrokeJoin.Round))
        drawPath(path, ring, style = Stroke(ringWidth * 2, join = StrokeJoin.Round))
        drawPath(path, color)
        drawCircle(
            Color.White.copy(alpha = 0.6f),
            radius = size.minDimension * 0.09f,
            center = Offset(size.width * HIGHLIGHT_X, size.height * HIGHLIGHT_Y),
        )
    }
}

private fun pawnPath(
    shape: PawnShape,
    size: Size,
    inset: Float,
): Path {
    val left = inset
    val top = inset
    val right = size.width - inset
    val bottom = size.height - inset
    val cx = size.width / 2
    val cy = size.height / 2
    val radius = (right - left) / 2
    return Path().apply {
        when (shape) {
            PawnShape.Circle -> addOval(Rect(left, top, right, bottom))
            PawnShape.Square -> {
                val k = radius * 0.12f
                addRoundRect(RoundRect(left + k, top + k, right - k, bottom - k, CornerRadius(radius * SQUARE_CORNER)))
            }
            PawnShape.Diamond -> {
                moveTo(cx, top)
                lineTo(right, cy)
                lineTo(cx, bottom)
                lineTo(left, cy)
                close()
            }
            PawnShape.Triangle -> {
                moveTo(cx, top)
                val base = bottom - radius * TRIANGLE_LIFT
                lineTo(right, base)
                lineTo(left, base)
                close()
            }
            PawnShape.Hexagon -> {
                repeat(HEXAGON_SIDES) { i ->
                    val angle = Math.toRadians(-90.0 + HEXAGON_STEP * i)
                    val x = cx + radius * cos(angle).toFloat()
                    val y = cy + radius * sin(angle).toFloat()
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
            }
        }
    }
}

@PreviewLightDark
@Composable
internal fun PawnGlyphPreview() {
    CyberopoliTheme {
        Surface {
            Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                val ids = listOf("a", "b", "c", "d", "e")
                ids.forEach { id ->
                    val look = PlayerColorUtils.lookFor(id, ids)
                    PawnGlyph(look.color, look.shape, Modifier.size(32.dp), isCurrent = id == "a")
                }
            }
        }
    }
}
