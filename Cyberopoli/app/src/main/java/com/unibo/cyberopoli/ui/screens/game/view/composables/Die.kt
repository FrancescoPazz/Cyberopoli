package com.unibo.cyberopoli.ui.screens.game.view.composables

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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.data.models.game.DICE_FACES
import com.unibo.cyberopoli.ui.theme.CyberopoliTheme
import com.unibo.cyberopoli.ui.theme.gameColors
import com.unibo.cyberopoli.ui.theme.isDark

private val PlinthHeight = 4.dp
private val BorderWidth = 2.5.dp
private const val TILT = -8f
private const val CORNER = 0.22f
private const val PIP_RADIUS = 0.085f

private const val LOW = 0.27f
private const val MID = 0.5f
private const val HIGH = 0.73f

// Where the pips sit on each face, blank first, as fractions of its side.
private val Faces =
    listOf(
        emptyList(),
        listOf(Offset(MID, MID)),
        listOf(Offset(LOW, LOW), Offset(HIGH, HIGH)),
        listOf(Offset(LOW, LOW), Offset(MID, MID), Offset(HIGH, HIGH)),
        listOf(Offset(LOW, LOW), Offset(HIGH, LOW), Offset(LOW, HIGH), Offset(HIGH, HIGH)),
        listOf(Offset(LOW, LOW), Offset(HIGH, LOW), Offset(MID, MID), Offset(LOW, HIGH), Offset(HIGH, HIGH)),
        listOf(Offset(LOW, LOW), Offset(HIGH, LOW), Offset(LOW, MID), Offset(HIGH, MID), Offset(LOW, HIGH), Offset(HIGH, HIGH)),
    )

/** The die of the board, tilted on its plinth. Its face is blank until it is rolled. */
@Composable
fun Die(
    value: Int?,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val game = MaterialTheme.gameColors
    val pip = if (colors.isDark) colors.primaryContainer else colors.primary
    val description = if (value != null) stringResource(R.string.die_shows, value) else stringResource(R.string.die_blank)
    Canvas(modifier.semantics { contentDescription = description }) {
        rotate(TILT) { drawDie(Faces[value ?: 0], game.dieFace, game.ink, pip, plinth = lerp(colors.primary, Color.Black, PLINTH_SHADE)) }
    }
}

private fun DrawScope.drawDie(
    pips: List<Offset>,
    face: Color,
    border: Color,
    pip: Color,
    plinth: Color,
) {
    val drop = PlinthHeight.toPx()
    val side = Size(size.width, size.height - drop)
    val corner = CornerRadius(size.width * CORNER)
    val line = BorderWidth.toPx()
    drawRoundRect(plinth, Offset(0f, drop), side, corner)
    drawRoundRect(face, Offset.Zero, side, corner)
    drawRoundRect(border, Offset(line / 2, line / 2), Size(side.width - line, side.height - line), corner, Stroke(line))
    pips.forEach { drawCircle(pip, size.width * PIP_RADIUS, Offset(it.x * side.width, it.y * side.height)) }
}

@PreviewLightDark
@Composable
internal fun DiePreview() {
    CyberopoliTheme {
        Surface {
            Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                (listOf(null) + (1..DICE_FACES)).forEach { Die(it, Modifier.size(68.dp)) }
            }
        }
    }
}
