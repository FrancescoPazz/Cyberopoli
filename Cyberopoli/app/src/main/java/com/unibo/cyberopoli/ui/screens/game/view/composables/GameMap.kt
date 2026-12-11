package com.unibo.cyberopoli.ui.screens.game.view.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.data.models.game.BOARD_COLS
import com.unibo.cyberopoli.data.models.game.DICE_FACES
import com.unibo.cyberopoli.data.models.game.GameCell
import com.unibo.cyberopoli.data.models.game.GamePlayer
import com.unibo.cyberopoli.data.models.game.GameTypeCell
import com.unibo.cyberopoli.data.models.game.PERIMETER_PATH
import com.unibo.cyberopoli.data.models.game.getAssetPositionFromPerimeterPosition
import com.unibo.cyberopoli.ui.screens.game.viewmodel.GameParams
import com.unibo.cyberopoli.ui.theme.neon

// The middle of the board: 3 × 3 cells, with the die 1.25 cells wide.
private const val CENTRE_START = 2
private const val CENTRE_CELLS = 3
private const val DIE_CELLS = 1.25f
private const val ROLL_DICE = "roll_dice"
private const val TURN_LINE_HEIGHT = 1.35f

// What is published next to a cell is read between that cell and the next.
private const val PUBLISHED_AFTER = 0.5f

/** The board: the cells around the frame, the die and whose turn it is in the middle, and the pawns above everything. */
@Composable
internal fun GameMap(
    gameParams: GameParams,
    motion: BoardMotion,
    modifier: Modifier = Modifier,
) {
    val players = gameParams.players.value.orEmpty()
    val currentPlayerId = gameParams.game.value?.turn
    val isMyTurn = currentPlayerId != null && currentPlayerId == gameParams.player.value?.userId
    BoxWithConstraints(
        modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .boardFrame()
            .semantics { isTraversalGroup = true },
    ) {
        val side = maxWidth / BOARD_COLS
        // They run while it is up to this player to roll the die.
        val isRolling = isMyTurn && gameParams.gameAction.value?.any { it.id == ROLL_DICE } == true
        BoardBulbs(isRunning = isRolling, Modifier.fillMaxSize())
        gameParams.cells.value.orEmpty().forEachIndexed { index, cell ->
            if (cell.type != GameTypeCell.COMMON) {
                val description = cellDescription(cell, players.filter { it.cellPosition == index })
                GameCell(
                    cell = cell,
                    side = side,
                    modifier =
                        Modifier
                            .offset(side * (index % BOARD_COLS), side * (index / BOARD_COLS))
                            .clearAndSetSemantics {
                                contentDescription = description
                                traversalIndex = traversalOrder(index)
                            },
                    state = motion.cellState(index),
                )
            }
        }
        BoardCentre(
            isMyTurn = isMyTurn,
            turn = if (isMyTurn) stringResource(R.string.your_turn) else players.firstOrNull { it.userId == currentPlayerId }.turn(),
            diceRoll = gameParams.diceRoll.value,
            motion = motion,
            side = side,
            modifier = Modifier.offset(side * CENTRE_START, side * CENTRE_START).size(side * CENTRE_CELLS),
        )
        BoardPawns(players, currentPlayerId, side, motion::positionOf, Modifier.fillMaxSize())
    }
}

@Composable
private fun BoardCentre(
    isMyTurn: Boolean,
    turn: String,
    diceRoll: Int?,
    motion: BoardMotion,
    side: Dp,
    modifier: Modifier = Modifier,
) {
    Column(
        // Whose turn it is comes before the cells.
        modifier
            .semantics {
                isTraversalGroup = true
                traversalIndex = -1f
            }.padding(4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val style = MaterialTheme.typography.headlineSmall
        Die(diceRoll, Modifier.size(side * DIE_CELLS), motion::spin)
        Text(
            turn,
            modifier = Modifier.weight(1f, fill = false).semantics { liveRegion = LiveRegionMode.Polite },
            style = style.neon().copy(lineHeight = TURN_LINE_HEIGHT.em),
            textAlign = TextAlign.Center,
            autoSize = TextAutoSize.StepBased(minFontSize = with(LocalDensity.current) { 12.dp.toSp() }, maxFontSize = style.fontSize),
            overflow = TextOverflow.Ellipsis,
            maxLines = 3,
        )
        if (isMyTurn) {
            // Its line is there before the number is, so the die does not jump when it comes out.
            Text(
                motion.landedRoll?.let { stringResource(R.string.you_rolled, it) }.orEmpty(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun GamePlayer?.turn(): String = if (this == null) "" else stringResource(R.string.turn_of, name())

@Composable
private fun cellDescription(
    cell: GameCell,
    playersHere: List<GamePlayer>,
): String {
    val name = cellName(cell)
    if (playersHere.isEmpty()) return name
    val names = playersHere.map { it.name() }
    return stringResource(R.string.cell_with_players, name, names.joinToString())
}

@Composable
internal fun GamePlayer.name(): String = user?.username ?: stringResource(R.string.unknown_player)

// TalkBack goes round the board as the pawns do.
private fun traversalOrder(index: Int): Float {
    val step = PERIMETER_PATH.indexOf(index)
    if (step >= 0) return step.toFloat()
    return PERIMETER_PATH.indexOfFirst { getAssetPositionFromPerimeterPosition(it) == index } + PUBLISHED_AFTER
}

/** The cells a pawn goes through along [borderPath] to get from [from] to [to]; a move no die can make is a single jump. */
internal fun stepsBetween(
    borderPath: List<Int>,
    from: Int,
    to: Int,
): List<Int> {
    val start = borderPath.indexOf(from)
    val end = borderPath.indexOf(to)
    val distance = (end - start).mod(borderPath.size)
    return when {
        from == to -> emptyList()
        start < 0 || end < 0 || distance > DICE_FACES -> listOf(to)
        else -> List(distance) { borderPath[(start + 1 + it) % borderPath.size] }
    }
}
