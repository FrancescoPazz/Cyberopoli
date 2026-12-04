package com.unibo.cyberopoli.ui.screens.game.viewmodel

import com.unibo.cyberopoli.R

private const val PUBLICATION_COST_PER_EXTRA_TURN = 5

data class ContentPublicationOption(
    val labelRes: Int,
    val labelArgs: List<String>,
    val cost: Int,
    val durationTurns: Int,
)

/** Publishing for one, two or three turns; every extra turn costs [PUBLICATION_COST_PER_EXTRA_TURN] more. */
fun contentPublicationOptions(baseCost: Int): List<ContentPublicationOption> =
    listOf(
        R.string.publish_content_one_turn,
        R.string.publish_content_two_turns,
        R.string.publish_content_three_turns,
    ).mapIndexed { extraTurns, labelRes ->
        val cost = baseCost + extraTurns * PUBLICATION_COST_PER_EXTRA_TURN
        ContentPublicationOption(
            labelRes = labelRes,
            labelArgs = listOf(cost.toString()),
            cost = cost,
            durationTurns = extraTurns + 1,
        )
    }
