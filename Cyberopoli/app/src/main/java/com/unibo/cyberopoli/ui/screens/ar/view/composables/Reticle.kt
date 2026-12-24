package com.unibo.cyberopoli.ui.screens.ar.view.composables

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

private val RingRadius = 15.dp
private val RingWidth = 3.dp
private val DotRadius = 3.dp
private val Outline = 1.5.dp

/** Where the board will be placed. Its outline is the opposite of secondary, so one of the two stands out on any room. */
@Composable
fun Reticle(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Canvas(modifier.size(40.dp)) {
        listOf(colors.onSecondary to Outline.toPx(), colors.secondary to 0f).forEach { (color, outline) ->
            drawCircle(color, RingRadius.toPx(), style = Stroke(RingWidth.toPx() + outline * 2))
            drawCircle(color, DotRadius.toPx() + outline)
        }
    }
}
