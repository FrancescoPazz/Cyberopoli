package com.unibo.cyberopoli.game

import com.unibo.cyberopoli.ui.screens.game.view.composables.stepsBetween
import org.junit.Assert.assertEquals
import org.junit.Test

class MoveStepsTest {
    private val path = listOf(10, 11, 12, 13, 14, 15, 16, 17, 18, 19)

    private fun steps(
        from: Int,
        to: Int,
    ) = stepsBetween(path, from, to)

    @Test
    fun aPawnGoesThroughEveryCellUpToTheLast() = assertEquals(listOf(11, 12, 13), steps(from = 10, to = 13))

    @Test
    fun thePathStartsOverAfterItsLastCell() = assertEquals(listOf(19, 10, 11), steps(from = 18, to = 11))

    @Test
    fun aPawnThatStaysPutHasNoSteps() = assertEquals(emptyList<Int>(), steps(from = 12, to = 12))

    @Test
    fun theLongestRollIsStillWalked() = assertEquals(listOf(11, 12, 13, 14, 15, 16), steps(from = 10, to = 16))

    @Test
    fun whatNoDieCanRollIsOneJump() = assertEquals(listOf(17), steps(from = 10, to = 17))

    @Test
    fun aCellOffThePathIsOneJump() {
        assertEquals(listOf(40), steps(from = 10, to = 40))
        assertEquals(listOf(10), steps(from = 40, to = 10))
    }
}
