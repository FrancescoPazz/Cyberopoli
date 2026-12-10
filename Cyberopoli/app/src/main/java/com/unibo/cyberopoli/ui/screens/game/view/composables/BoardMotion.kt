package com.unibo.cyberopoli.ui.screens.game.view.composables

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.lerp
import com.unibo.cyberopoli.data.models.game.BOARD_COLS
import com.unibo.cyberopoli.data.models.game.GamePlayer
import com.unibo.cyberopoli.data.models.game.PERIMETER_PATH
import com.unibo.cyberopoli.ui.screens.game.viewmodel.GameParams
import kotlin.math.PI
import kotlin.math.sin

// The spin of the die, in quarter turns: it goes round evenly, then a spring stops it.
internal const val DIE_SETTLING = 7.5f
internal const val DIE_LANDED = 8f
private const val SPIN_MILLIS = 600

// The cells before the last one are short hops, so that the longest move stays under a second and a half.
private const val HOP_MILLIS = 150
private const val HOP_HEIGHT = 0.25f

/**
 * The die and the pawns on their way to what the game says, which changes at once.
 * It runs also when the board is not on screen (in AR), so what waits for it is never stuck.
 */
@Stable
internal class BoardMotion(
    private val diceRoll: State<Int?>,
    private val player: State<GamePlayer?>,
    private val players: State<List<GamePlayer>?>,
    private val isActionInProgress: State<Boolean>,
) {
    private val spinning = Animatable(0f)
    private val pawns = mutableMapOf<String, PawnMotion>()

    /** The number the die shows once it has landed. */
    var landedRoll by mutableStateOf(diceRoll.value)
        private set

    /** The cells crossed in this turn, in order. */
    private var trail by mutableStateOf(emptyList<Int>())
    private var hasArrived by mutableStateOf(false)

    /** Whether the die or the player's own pawn still has to get where the game already is. */
    val isMoving by derivedStateOf {
        val me = players.value?.firstOrNull { it.userId == player.value?.userId }
        diceRoll.value != landedRoll || (me != null && pawnOf(me).cell != me.cellPosition)
    }

    /** Nothing can be tapped while the game is busy, nor while a dialog is being held back. */
    val isBusy = derivedStateOf { isActionInProgress.value || isMoving }

    /** The turn of the die in quarters, from 0 to [DIE_LANDED]. */
    fun spin(): Float = if (diceRoll.value == landedRoll) DIE_LANDED else spinning.value

    /** Where the pawn of [player] is, in columns and rows. */
    fun positionOf(player: GamePlayer): Offset = pawnOf(player).position

    fun cellState(cell: Int): CellState =
        when {
            cell !in trail -> CellState.Idle
            hasArrived && cell == trail.last() -> CellState.Reached
            else -> CellState.Crossed
        }

    fun startTurn() {
        trail = emptyList()
    }

    suspend fun roll(
        value: Int?,
        landing: AnimationSpec<Float>,
    ) {
        if (value != null && value != landedRoll) {
            val velocity = DIE_SETTLING * MILLIS_PER_SECOND / SPIN_MILLIS
            spinning.animateTo(DIE_SETTLING, tween(SPIN_MILLIS, easing = LinearEasing))
            spinning.animateTo(DIE_LANDED, landing, initialVelocity = velocity)
        }
        landedRoll = value
        spinning.snapTo(0f)
    }

    suspend fun walk(
        player: GamePlayer,
        isCurrent: Boolean,
        landing: AnimationSpec<Float>,
    ) {
        val pawn = pawnOf(player)
        val steps = stepsBetween(PERIMETER_PATH, pawn.cell, player.cellPosition)
        if (steps.isEmpty()) return
        if (isCurrent) hasArrived = false
        steps.forEachIndexed { i, cell ->
            if (isCurrent) trail = trail - cell + cell
            pawn.hopTo(cell, if (i == steps.lastIndex) landing else tween(HOP_MILLIS))
        }
        if (isCurrent) hasArrived = true
    }

    private fun pawnOf(player: GamePlayer) = pawns.getOrPut(player.userId) { PawnMotion(player.cellPosition) }
}

private const val MILLIS_PER_SECOND = 1000f

/** One pawn: the cell it last stopped on, and where it is on its way to the next. */
@Stable
private class PawnMotion(
    start: Int,
) {
    private val hop = Animatable(1f)
    private var from by mutableStateOf(corner(start))
    private var to by mutableStateOf(corner(start))

    var cell by mutableIntStateOf(start)
        private set

    val position: Offset
        get() = lerp(from, to, hop.value) - Offset(0f, HOP_HEIGHT * sin(PI.toFloat() * hop.value.coerceIn(0f, 1f)))

    suspend fun hopTo(
        next: Int,
        spec: AnimationSpec<Float>,
    ) {
        from = position
        to = corner(next)
        hop.snapTo(0f)
        hop.animateTo(1f, spec)
        cell = next
    }

    private fun corner(cell: Int) = Offset((cell % BOARD_COLS).toFloat(), (cell / BOARD_COLS).toFloat())
}

/** Follows the game's die, pawns and turn. */
@Composable
internal fun rememberBoardMotion(gameParams: GameParams): BoardMotion {
    val motion =
        remember(gameParams.diceRoll, gameParams.player, gameParams.players, gameParams.isActionInProgress) {
            BoardMotion(gameParams.diceRoll, gameParams.player, gameParams.players, gameParams.isActionInProgress)
        }
    val dieLanding = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val pawnLanding = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    val roll = gameParams.diceRoll.value
    val turn = gameParams.game.value?.turn

    LaunchedEffect(motion, turn) { motion.startTurn() }
    LaunchedEffect(motion, roll) { motion.roll(roll, dieLanding) }
    gameParams.players.value.orEmpty().forEach { player ->
        key(player.userId) {
            LaunchedEffect(motion, player.cellPosition) { motion.walk(player, isCurrent = player.userId == turn, pawnLanding) }
        }
    }
    return motion
}
