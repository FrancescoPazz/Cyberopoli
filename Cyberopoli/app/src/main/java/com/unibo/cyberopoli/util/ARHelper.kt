package com.unibo.cyberopoli.util

import com.unibo.cyberopoli.data.models.game.BOARD_COLS
import com.unibo.cyberopoli.data.models.game.BOARD_ROWS
import com.unibo.cyberopoli.data.models.game.GamePlayer

// Distances on the AR board are in cells, x to the right and z towards the bottom row: in the model a cell is one unit wide.

/** How big the pawns are: one unit of their models becomes 20 mm on a board of 200 mm. */
const val PAWN_SCALE = 0.7f

private const val SLOT_OFFSET = 0.25f
private val Slots =
    listOf(
        Pair(-SLOT_OFFSET, -SLOT_OFFSET),
        Pair(SLOT_OFFSET, -SLOT_OFFSET),
        Pair(-SLOT_OFFSET, SLOT_OFFSET),
        Pair(SLOT_OFFSET, SLOT_OFFSET),
    )

/** The middle of a cell (x, z), starting from the middle of the board. */
fun cellCenter(cellIndex: Int): Pair<Float, Float> =
    Pair(
        (cellIndex % BOARD_COLS - BOARD_COLS / 2).toFloat(),
        (cellIndex / BOARD_COLS - BOARD_ROWS / 2).toFloat(),
    )

/** Where the pawn of [player] stands (x, z): in the middle of its cell, or in one of the slots if there are other pawns. */
fun pawnPosition(
    player: GamePlayer,
    players: List<GamePlayer>,
): Pair<Float, Float> {
    val (x, z) = cellCenter(player.cellPosition)
    val cellmates = players.filter { it.cellPosition == player.cellPosition }.map { it.userId }.sorted()
    if (cellmates.size < 2) return Pair(x, z)
    val (dx, dz) = Slots.getOrElse(cellmates.indexOf(player.userId)) { Pair(0f, 0f) }
    return Pair(x + dx, z + dz)
}
