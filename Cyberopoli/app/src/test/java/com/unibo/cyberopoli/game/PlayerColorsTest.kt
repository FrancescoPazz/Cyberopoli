package com.unibo.cyberopoli.game

import com.unibo.cyberopoli.testing.player
import com.unibo.cyberopoli.util.PlayerColorUtils
import org.junit.Assert.assertEquals
import org.junit.Test

class PlayerColorsTest {
    private val players = listOf("carla", "ada", "eva", "bob", "dan").map { player(it, cellPosition = 8) }

    @Test
    fun everyDeviceGivesThePlayerTheSameColor() {
        // Devices may receive the players in any order.
        val ada = players[1]
        assertEquals(
            PlayerColorUtils.getPlayerColor(ada, players),
            PlayerColorUtils.getPlayerColor(ada, players.reversed()),
        )
        assertEquals(
            PlayerColorUtils.getPawnModelForPlayer(ada, players),
            PlayerColorUtils.getPawnModelForPlayer(ada, players.shuffled()),
        )
    }

    @Test
    fun upToFivePlayersNeverShareAColor() {
        assertEquals(5, players.map { PlayerColorUtils.getPlayerColor(it, players) }.toSet().size)
        assertEquals(5, players.map { PlayerColorUtils.getPawnModelForPlayer(it, players) }.toSet().size)
    }

    @Test
    fun pawnModelMatchesTheLegendColor() {
        // Sorted ids: ada, bob, carla, dan, eva -> purple, red, green, yellow, blue.
        assertEquals("models/purple_pawn.glb", PlayerColorUtils.getPawnModelForPlayer(players[1], players))
        assertEquals("models/blue_pawn.glb", PlayerColorUtils.getPawnModelForPlayer(players[2], players))
    }
}
