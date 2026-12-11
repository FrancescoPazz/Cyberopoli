package com.unibo.cyberopoli.data.models.game

import kotlin.random.Random

const val BOARD_ROWS = 7
const val BOARD_COLS = 7
const val BOARD_SIZE = BOARD_ROWS * BOARD_COLS

val PERIMETER_PATH: List<Int> =
    buildList {
        for (c in 1 until BOARD_COLS - 1) {
            add(1 * BOARD_COLS + c)
        }
        for (r in 2 until BOARD_ROWS - 2) {
            add(r * BOARD_COLS + (BOARD_COLS - 2))
        }
        for (c in BOARD_COLS - 2 downTo 1) {
            add((BOARD_ROWS - 2) * BOARD_COLS + c)
        }
        for (r in BOARD_ROWS - 3 downTo 2) {
            add(r * BOARD_COLS + 1)
        }
    }

fun getAssetPositionFromPerimeterPosition(perimeterPosition: Int): Int? {
    if (perimeterPosition !in PERIMETER_PATH) return null
    val row = perimeterPosition / BOARD_COLS
    val col = perimeterPosition % BOARD_COLS
    return when {
        row == 1 -> perimeterPosition - BOARD_COLS // first line (top): asset above
        row == BOARD_ROWS - 2 -> perimeterPosition + BOARD_COLS // last line (bottom): asset below
        col == 1 -> perimeterPosition - 1 // left side: asset on the left
        col == BOARD_COLS - 2 -> perimeterPosition + 1 // right side: asset on the right
        else -> null
    }
}

val PERIMETER_CELLS: Map<Int, GameCell> =
    listOf(
        // First line
        8 to GameCell("8", GameTypeCell.START, "Start", 50),
        9 to GameCell("9", GameTypeCell.TIKTOK, "TikTok"),
        10 to GameCell("26", GameTypeCell.CHANCE, "Chance"),
        11 to GameCell("10", GameTypeCell.VPN, "VPN"),
        12 to GameCell("12", GameTypeCell.HACKER, "Hacker"),
        // Left board
        15 to GameCell("15", GameTypeCell.BLOCK_PLAYER, "Block Player"),
        22 to GameCell("22", GameTypeCell.CHANCE, "Chance"),
        29 to GameCell("29", GameTypeCell.YOUTUBE, "YouTube"),
        // Right board
        19 to GameCell("19", GameTypeCell.FACEBOOK, "Facebook"),
        26 to GameCell("26", GameTypeCell.CHANCE, "Chance"),
        33 to GameCell("38", GameTypeCell.BLOCK_CONTENT, "Block"),
        // Last line
        36 to GameCell("36", GameTypeCell.HACKER, "Hacker"),
        37 to GameCell("40", GameTypeCell.BROKEN_ROUTER, "Broken Router"),
        38 to GameCell("26", GameTypeCell.CHANCE, "Chance"),
        39 to GameCell("39", GameTypeCell.WHATSAPP, "WhatsApp"),
        40 to GameCell("36", GameTypeCell.HACKER, "Hacker"),
    ).toMap()

private val socialCells = setOf(GameTypeCell.TIKTOK, GameTypeCell.YOUTUBE, GameTypeCell.FACEBOOK, GameTypeCell.WHATSAPP)
private const val MIN_SOCIAL_COST = 5
private const val MAX_SOCIAL_COST = 15

/** The cell a pawn lands on. What a social cell costs comes from the id of the match, so every phone in it asks the same. */
fun cellAt(
    position: Int,
    gameId: String,
): GameCell? {
    val cell = PERIMETER_CELLS[position] ?: return null
    if (cell.type !in socialCells) return cell
    return cell.copy(value = Random("$gameId/$position".hashCode()).nextInt(MIN_SOCIAL_COST, MAX_SOCIAL_COST + 1))
}

fun createBoard(): List<GameCell> =
    List(BOARD_SIZE) { idx ->
        PERIMETER_CELLS[idx] ?: GameCell(idx.toString(), GameTypeCell.COMMON, "Common")
    }
