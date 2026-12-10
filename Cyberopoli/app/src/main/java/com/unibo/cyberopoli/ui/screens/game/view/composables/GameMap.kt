package com.unibo.cyberopoli.ui.screens.game.view.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.unibo.cyberopoli.data.models.game.DICE_FACES
import com.unibo.cyberopoli.data.models.game.GameCell
import com.unibo.cyberopoli.data.models.game.GamePlayer

@Composable
fun GameMap(
    gameCells: List<GameCell>,
    rows: Int,
    cols: Int,
    borderPath: List<Int>,
    players: List<GamePlayer>,
) {
    val posMap =
        remember(players) {
            players.groupBy { it.cellPosition }
        }
    LazyVerticalGrid(
        columns = GridCells.Fixed(cols),
        modifier =
            Modifier
                .fillMaxWidth()
                .aspectRatio(cols / rows.toFloat())
                .padding(12.dp)
                .background(MaterialTheme.colorScheme.secondaryContainer),
        userScrollEnabled = false,
    ) {
        items(gameCells.size) { idx ->
            GameCell(
                gameCell = gameCells[idx],
                isBorder = idx in borderPath,
                occupants = posMap[idx].orEmpty().take(MAX_CELL_OCCUPANTS),
                players = players,
            )
        }
    }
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
