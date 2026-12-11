package com.unibo.cyberopoli.ui.screens.game.view.composables

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.round
import com.unibo.cyberopoli.data.models.game.GamePlayer
import com.unibo.cyberopoli.ui.components.PawnGlyph
import com.unibo.cyberopoli.util.PlayerColorUtils

private val Places = listOf(Alignment.TopStart, Alignment.TopEnd, Alignment.BottomStart, Alignment.BottomEnd, Alignment.Center)

// How much of the cell side a pawn takes.
private const val CURRENT_PAWN = 0.40f
private const val OTHER_PAWN = 0.34f

/**
 * The pawns, in a layer above the cells so they can hop from one to the next.
 * Each player keeps to the same corner, the fifth to the middle, so a shared cell never hides anybody.
 */
@Composable
internal fun BoardPawns(
    players: List<GamePlayer>,
    currentPlayerId: String?,
    side: Dp,
    positionOf: (GamePlayer) -> Offset,
    modifier: Modifier = Modifier,
) {
    val ids = players.map { it.userId }.sorted()
    Box(modifier) {
        // The player on turn comes last, on top of the others.
        players.sortedBy { it.userId == currentPlayerId }.forEach { player ->
            key(player.userId) {
                val isCurrent = player.userId == currentPlayerId
                val look = PlayerColorUtils.lookFor(player.userId, ids)
                Box(
                    Modifier
                        .offset { (positionOf(player) * side.toPx()).round() }
                        .size(side)
                        .padding(2.dp),
                    contentAlignment = Places[ids.indexOf(player.userId) % Places.size],
                ) {
                    PawnGlyph(look.color, look.shape, Modifier.size(side * if (isCurrent) CURRENT_PAWN else OTHER_PAWN), isCurrent)
                }
            }
        }
    }
}
