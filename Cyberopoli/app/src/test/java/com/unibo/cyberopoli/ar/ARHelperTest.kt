package com.unibo.cyberopoli.ar

import com.unibo.cyberopoli.testing.player
import com.unibo.cyberopoli.util.PAWN_SCALE
import com.unibo.cyberopoli.util.cellCenter
import com.unibo.cyberopoli.util.pawnPosition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

// Half of the base of a pawn, which is 0.6 units wide in the model.
private const val PAWN_RADIUS = 0.3f * PAWN_SCALE

class ARHelperTest {
    @Test
    fun cellsAreLaidOutAroundTheMiddleOfTheBoard() {
        assertEquals(Pair(0f, 0f), cellCenter(24))
        assertEquals(Pair(-2f, -2f), cellCenter(8))
        assertEquals(Pair(2f, -2f), cellCenter(12))
        assertEquals(Pair(-2f, 1f), cellCenter(29))
        assertEquals(Pair(2f, 2f), cellCenter(40))
    }

    @Test
    fun aPawnAloneStandsInTheMiddleOfItsCell() {
        val players = listOf(player("ada", cellPosition = 8), player("bea", cellPosition = 9))
        assertEquals(cellCenter(8), pawnPosition(players[0], players))
        assertEquals(cellCenter(9), pawnPosition(players[1], players))
    }

    @Test
    fun fourPawnsFitInACellWithoutTouching() {
        val players = listOf("ada", "bea", "carla", "dan").map { player(it, cellPosition = 8) }
        val (x, z) = cellCenter(8)
        val offsets = players.map { pawnPosition(it, players) }.map { Pair(it.first - x, it.second - z) }

        offsets.forEach { (dx, dz) ->
            assertTrue(abs(dx) + PAWN_RADIUS <= 0.5f)
            assertTrue(abs(dz) + PAWN_RADIUS <= 0.5f)
        }
        // Side by side, or one in front of the other.
        for (i in offsets.indices) {
            for (j in 0 until i) {
                val apart = maxOf(abs(offsets[i].first - offsets[j].first), abs(offsets[i].second - offsets[j].second))
                assertTrue("pawns $j and $i touch", apart >= 2 * PAWN_RADIUS)
            }
        }
    }

    @Test
    fun theFifthPawnTakesTheMiddle() {
        val players = listOf("ada", "bea", "carla", "dan", "eva").map { player(it, cellPosition = 8) }
        assertEquals(cellCenter(8), pawnPosition(players.last(), players))
    }

    @Test
    fun everyDevicePutsThePawnsInTheSamePlaces() {
        // Devices may receive the players in any order.
        val players = listOf("carla", "ada", "bea").map { player(it, cellPosition = 8) }
        players.forEach { assertEquals(pawnPosition(it, players), pawnPosition(it, players.reversed())) }
    }
}
