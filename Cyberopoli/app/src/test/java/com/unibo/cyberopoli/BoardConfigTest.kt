package com.unibo.cyberopoli

import com.unibo.cyberopoli.data.models.game.BOARD_SIZE
import com.unibo.cyberopoli.data.models.game.PERIMETER_CELLS
import com.unibo.cyberopoli.data.models.game.cellAt
import com.unibo.cyberopoli.data.models.game.getAssetPositionFromPerimeterPosition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BoardConfigTest {
    private fun costs(gameId: String) = listOf(9, 19, 29, 39).map { cellAt(it, gameId)?.value ?: 0 }

    // Every phone works the costs out on its own: if these change, players on two versions of the app see different ones.
    @Test
    fun socialCellsCostTheSameOnEveryPhone() {
        assertEquals(listOf(10, 15, 12, 11), costs("5c0e2b1e-9d1f-4a55-8a52-0f7a3f1f2c11"))
    }

    @Test
    fun socialCostsChangeWithTheMatchAndStayInRange() {
        val matches = (1..200).map { costs("match-$it") }
        assertEquals((5..15).toSet(), matches.flatten().toSet())
        assertTrue(matches.distinct().size > 100)
    }

    @Test
    fun otherCellsAreTheSameInEveryMatch() {
        assertEquals(PERIMETER_CELLS[8], cellAt(8, "match"))
        assertNull(cellAt(0, "match"))
    }

    @Test
    fun assetPositionMatchesTheBoardLayout() {
        for (cell in 0 until BOARD_SIZE) {
            val expected =
                when (cell) {
                    in 8..12 -> cell - 7
                    in 36..40 -> cell + 7
                    15, 22, 29 -> cell - 1
                    19, 26, 33 -> cell + 1
                    else -> null
                }
            assertEquals("cell $cell", expected, getAssetPositionFromPerimeterPosition(cell))
        }
    }
}
