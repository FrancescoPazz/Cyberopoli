package com.unibo.cyberopoli.game

import com.unibo.cyberopoli.data.models.game.GameRules
import org.junit.Assert.assertEquals
import org.junit.Test

class InitialScoreTest {
    @Test
    fun noUsageGivesTheMaximumScore() = assertEquals(60, GameRules.initialScore(0.0))

    @Test
    fun losesOnePointEveryTwoHours() {
        assertEquals(55, GameRules.initialScore(10.0))
        assertEquals(55, GameRules.initialScore(11.9))
        assertEquals(54, GameRules.initialScore(12.0))
    }

    @Test
    fun neverGoesBelowTheMinimum() {
        assertEquals(40, GameRules.initialScore(40.0))
        assertEquals(40, GameRules.initialScore(500.0))
    }
}
