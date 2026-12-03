package com.unibo.cyberopoli.game

import com.unibo.cyberopoli.data.repositories.game.calculateInitialScore
import org.junit.Assert.assertEquals
import org.junit.Test

class InitialScoreTest {
    @Test
    fun noUsageGivesTheMaximumScore() = assertEquals(60, calculateInitialScore(0.0))

    @Test
    fun losesOnePointEveryTwoHours() {
        assertEquals(55, calculateInitialScore(10.0))
        assertEquals(55, calculateInitialScore(11.9))
        assertEquals(54, calculateInitialScore(12.0))
    }

    @Test
    fun neverGoesBelowTheMinimum() {
        assertEquals(40, calculateInitialScore(40.0))
        assertEquals(40, calculateInitialScore(500.0))
    }
}
