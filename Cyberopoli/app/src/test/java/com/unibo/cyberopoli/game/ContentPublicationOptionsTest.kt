package com.unibo.cyberopoli.game

import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.ui.screens.game.viewmodel.contentPublicationOptions
import org.junit.Assert.assertEquals
import org.junit.Test

class ContentPublicationOptionsTest {
    private val options = contentPublicationOptions(baseCost = 12)

    @Test
    fun offersOneTwoAndThreeTurns() = assertEquals(listOf(1, 2, 3), options.map { it.durationTurns })

    @Test
    fun everyExtraTurnCostsFiveMore() = assertEquals(listOf(12, 17, 22), options.map { it.cost })

    @Test
    fun labelsShowTheCost() {
        assertEquals(options.map { listOf(it.cost.toString()) }, options.map { it.labelArgs })
        assertEquals(
            listOf(R.string.publish_content_one_turn, R.string.publish_content_two_turns, R.string.publish_content_three_turns),
            options.map { it.labelRes },
        )
    }
}
