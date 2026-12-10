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
import androidx.compose.ui.unit.sp
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.data.models.game.BOARD_COLS
import com.unibo.cyberopoli.data.models.game.DICE_FACES
import com.unibo.cyberopoli.data.models.game.GameCell
import com.unibo.cyberopoli.data.models.game.GamePlayer
import com.unibo.cyberopoli.data.models.game.GameTypeCell
import com.unibo.cyberopoli.data.models.game.PERIMETER_PATH
import com.unibo.cyberopoli.data.models.game.getAssetPositionFromPerimeterPosition
import com.unibo.cyberopoli.ui.theme.neon

// The middle of the board: 3 × 3 cells, with the die 1.25 cells wide.
private const val CENTRE_START = 2
private const val CENTRE_CELLS = 3
private const val DIE_CELLS = 1.25f

// What is published next to a cell is read between that cell and the next.
private const val PUBLISHED_AFTER = 0.5f

/** The board: the cells around the frame, the die and whose turn it is in the middle, and the pawns above everything. */
@Composable
fun GameMap(
    cells: List<GameCell>,
    players: List<GamePlayer>,
    currentPlayerId: String?,
    myId: String?,
    diceRoll: Int?,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .boardFrame()
            .semantics { isTraversalGroup = true },
    ) {
        val side = maxWidth / BOARD_COLS
        BoardBulbs(Modifier.fillMaxSize())
        cells.forEachIndexed { index, cell ->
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
                )
            }
        }
        BoardCentre(
            turn = turnText(players, currentPlayerId, myId),
            diceRoll = diceRoll,
            side = side,
            modifier = Modifier.offset(side * CENTRE_START, side * CENTRE_START).size(side * CENTRE_CELLS),
        )
        BoardPawns(players, currentPlayerId, side, Modifier.fillMaxSize())
    }
}

@Composable
private fun BoardCentre(
    turn: String,
    diceRoll: Int?,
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
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val style = MaterialTheme.typography.headlineSmall
        Die(diceRoll, Modifier.size(side * DIE_CELLS))
        Text(
            turn,
            modifier = Modifier.weight(1f, fill = false).semantics { liveRegion = LiveRegionMode.Polite },
            style = style.neon(),
            textAlign = TextAlign.Center,
            autoSize = TextAutoSize.StepBased(minFontSize = 12.sp, maxFontSize = style.fontSize),
            overflow = TextOverflow.Ellipsis,
            maxLines = 2,
        )
        if (diceRoll != null) {
            Text(
                stringResource(R.string.you_rolled, diceRoll),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun turnText(
    players: List<GamePlayer>,
    currentPlayerId: String?,
    myId: String?,
): String {
    val current = players.firstOrNull { it.userId == currentPlayerId }
    return when {
        current == null -> ""
        current.userId == myId -> stringResource(R.string.your_turn)
        else -> stringResource(R.string.turn_of, current.name())
    }
}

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
