package com.unibo.cyberopoli.util

import androidx.compose.ui.graphics.Color
import com.unibo.cyberopoli.data.models.game.GamePlayer

private const val COLOR_PURPLE = 0xFF6200EA
private const val COLOR_RED = 0xFFD50000
private const val COLOR_GREEN = 0xFF00C853
private const val COLOR_YELLOW = 0xFFFFAB00
private const val COLOR_BLUE = 0xFF2962FF

object PlayerColorUtils {
    private val pawns =
        listOf(
            Color(COLOR_PURPLE) to "models/purple_pawn.glb",
            Color(COLOR_RED) to "models/red_pawn.glb",
            Color(COLOR_GREEN) to "models/green_pawn.glb",
            Color(COLOR_YELLOW) to "models/yellow_pawn.glb",
            Color(COLOR_BLUE) to "models/blue_pawn.glb",
        )

    // Players are ranked by id, so every device assigns the same pawn whatever order it received them in.
    private fun pawnFor(
        player: GamePlayer,
        players: List<GamePlayer>,
    ): Pair<Color, String> {
        val rank =
            players
                .map { it.userId }
                .distinct()
                .sorted()
                .indexOf(player.userId)
                .coerceAtLeast(0)
        return pawns[rank % pawns.size]
    }

    fun getPlayerColor(
        player: GamePlayer,
        players: List<GamePlayer>,
    ): Color = pawnFor(player, players).first

    fun getPawnModelForPlayer(
        player: GamePlayer,
        players: List<GamePlayer>,
    ): String = pawnFor(player, players).second
}
