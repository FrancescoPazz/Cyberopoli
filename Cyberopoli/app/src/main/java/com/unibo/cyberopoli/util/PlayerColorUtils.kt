package com.unibo.cyberopoli.util

import androidx.compose.ui.graphics.Color
import com.unibo.cyberopoli.data.models.game.GamePlayer

private const val COLOR_PURPLE = 0xFF6D00C0
private const val COLOR_RED = 0xFFE50019
private const val COLOR_GREEN = 0xFF00D865
private const val COLOR_YELLOW = 0xFFFDD400
private const val COLOR_BLUE = 0xFF008CDC

/** Every player has a shape as well as a colour, so pawns can be told apart without seeing colours. */
enum class PawnShape { Hexagon, Triangle, Circle, Diamond, Square }

data class PlayerLook(
    val color: Color,
    val shape: PawnShape,
    val model: String,
)

object PlayerColorUtils {
    private val looks =
        listOf(
            PlayerLook(Color(COLOR_PURPLE), PawnShape.Hexagon, "models/purple_pawn.glb"),
            PlayerLook(Color(COLOR_RED), PawnShape.Triangle, "models/red_pawn.glb"),
            PlayerLook(Color(COLOR_GREEN), PawnShape.Circle, "models/green_pawn.glb"),
            PlayerLook(Color(COLOR_YELLOW), PawnShape.Diamond, "models/yellow_pawn.glb"),
            PlayerLook(Color(COLOR_BLUE), PawnShape.Square, "models/blue_pawn.glb"),
        )

    // Players are ranked by id, so every device assigns the same look whatever order it received them in.
    fun lookFor(
        userId: String,
        userIds: List<String>,
    ): PlayerLook {
        val rank =
            userIds
                .distinct()
                .sorted()
                .indexOf(userId)
                .coerceAtLeast(0)
        return looks[rank % looks.size]
    }

    fun getPlayerColor(
        player: GamePlayer,
        players: List<GamePlayer>,
    ): Color = lookFor(player.userId, players.map { it.userId }).color

    fun getPawnModelForPlayer(
        player: GamePlayer,
        players: List<GamePlayer>,
    ): String = lookFor(player.userId, players.map { it.userId }).model
}
