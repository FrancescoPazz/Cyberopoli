package com.unibo.cyberopoli.ui.screens.game.view.composables

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.unibo.cyberopoli.data.models.game.BOARD_COLS
import com.unibo.cyberopoli.ui.theme.gameColors
import com.unibo.cyberopoli.ui.theme.isDark

private val FrameShape = RoundedCornerShape(30.dp)
private val BulbRadius = 3.5.dp
private const val SIDES = 4
private const val BULBS_PER_SIDE = 12
private const val BULBS = SIDES * BULBS_PER_SIDE

// Two on and two off, moving one place at each step.
private const val CHASE_STEPS = 4
private const val STEP_MILLIS = 120

// The light around a bulb that is on, and the ring that keeps it visible on the light theme.
private const val GLOW_RADIUS = 2.6f
private const val GLOW_ALPHA = 0.28f
private const val RING_ALPHA = 0.5f

/** The cabinet around the board: a rounded panel with a thick outline, which glows in the dark theme. */
@Composable
internal fun Modifier.boardFrame(): Modifier {
    val colors = MaterialTheme.colorScheme
    val halo = colors.primary
    val glow = if (colors.isDark) Modifier.shadow(20.dp, FrameShape, ambientColor = halo, spotColor = halo) else Modifier
    return this
        .then(glow)
        .background(colors.surfaceContainerLowest, FrameShape)
        .border(3.dp, MaterialTheme.gameColors.ink, FrameShape)
}

/** The light bulbs along the frame: every other one is on, and while [isRunning] they chase each other in pairs. */
@Composable
internal fun BoardBulbs(
    isRunning: Boolean,
    modifier: Modifier = Modifier,
) {
    val step = if (isRunning) chaseStep() else null
    val dark = MaterialTheme.colorScheme.isDark
    val game = MaterialTheme.gameColors
    Canvas(modifier) {
        val radius = BulbRadius.toPx()
        repeat(BULBS) { bulb ->
            val center = bulbCenter(bulb, size)
            val isOn = isBulbOn(bulb, step?.value ?: CHASE_STEPS)
            if (isOn && dark) drawCircle(game.bulbOn.copy(alpha = GLOW_ALPHA), radius * GLOW_RADIUS, center)
            drawCircle(if (isOn) game.bulbOn else game.bulbOff, radius, center)
            if (isOn && !dark) drawCircle(game.ink.copy(alpha = RING_ALPHA), radius, center, style = Stroke(1.dp.toPx()))
        }
    }
}

// Each bulb goes on and off twice a second at most: faster than three times, flashing lights are a risk for some people.
// Read by the bulbs only when they draw, and only when the step changes.
@Composable
private fun chaseStep(): State<Int> {
    val chase =
        rememberInfiniteTransition(label = "bulbs").animateFloat(
            initialValue = 0f,
            targetValue = CHASE_STEPS.toFloat(),
            animationSpec = infiniteRepeatable(tween(CHASE_STEPS * STEP_MILLIS, easing = LinearEasing)),
            label = "bulbStep",
        )
    return remember { derivedStateOf { chase.value.toInt() } }
}

// The end of the chase is never drawn while it runs: it is where the bulbs stay when they are still, or without animations.
private fun isBulbOn(
    bulb: Int,
    step: Int,
): Boolean = if (step == CHASE_STEPS) bulb % 2 == 0 else (bulb - step).mod(CHASE_STEPS) < CHASE_STEPS / 2

// The bulbs run clockwise from the top left, in the middle of the outer ring of cells.
private fun bulbCenter(
    bulb: Int,
    board: Size,
): Offset {
    val start = board.width / BOARD_COLS / 2
    val end = board.width - start
    val along = (end - start) * (bulb % BULBS_PER_SIDE) / BULBS_PER_SIDE
    return when (bulb / BULBS_PER_SIDE) {
        0 -> Offset(start + along, start)
        1 -> Offset(end, start + along)
        2 -> Offset(end - along, end)
        else -> Offset(start, end - along)
    }
}
