package com.unibo.cyberopoli.ui.screens.game.view.composables

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.data.models.auth.User
import com.unibo.cyberopoli.data.models.game.GamePlayer
import com.unibo.cyberopoli.ui.components.Avatar
import com.unibo.cyberopoli.ui.components.PawnGlyph
import com.unibo.cyberopoli.ui.theme.CyberopoliTheme
import com.unibo.cyberopoli.ui.theme.isLargeText
import com.unibo.cyberopoli.util.PlayerColorUtils
import com.unibo.cyberopoli.util.PlayerLook

private const val CHIPS_PER_ROW = 4
private const val CHIPS_PER_ROW_LARGE_TEXT = 2

/** One chip per player, all as wide: who they are, their pawn and their points. The player on turn is lit. */
@Composable
fun PlayerLegend(
    players: List<GamePlayer>,
    currentPlayerId: String?,
    modifier: Modifier = Modifier,
) {
    val ids = players.map { it.userId }
    val perRow = if (isLargeText) CHIPS_PER_ROW_LARGE_TEXT else CHIPS_PER_ROW
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        players.chunked(perRow).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { player ->
                    PlayerChip(player, PlayerColorUtils.lookFor(player.userId, ids), player.userId == currentPlayerId, Modifier.weight(1f))
                }
                // A shorter second row keeps the width of the first.
                if (players.size > perRow) repeat(perRow - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun PlayerChip(
    player: GamePlayer,
    look: PlayerLook,
    isCurrent: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val spec = MaterialTheme.motionScheme.defaultEffectsSpec<Color>()
    val container by animateColorAsState(if (isCurrent) colors.primaryContainer else colors.surfaceContainerHigh, spec, label = "chip")
    val border by animateColorAsState(if (isCurrent) colors.primary else colors.outlineVariant, spec, label = "chipBorder")
    val content by animateColorAsState(if (isCurrent) colors.onPrimaryContainer else colors.onSurface, spec, label = "chipText")
    val name = player.name()
    val status = stringResource(if (isCurrent) R.string.player_status_turn else R.string.player_status, name, player.score)
    Surface(
        modifier.clearAndSetSemantics { contentDescription = status },
        shape = MaterialTheme.shapes.medium,
        color = container,
        contentColor = content,
        border = BorderStroke(2.dp, border),
    ) {
        if (isLargeText) {
            Row(
                Modifier.padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PlayerAvatar(player, look)
                Column { NameAndPoints(name, player.score) }
            }
        } else {
            Column(Modifier.padding(horizontal = 6.dp, vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                PlayerAvatar(player, look, Modifier.padding(bottom = 6.dp))
                NameAndPoints(name, player.score)
            }
        }
    }
}

// The avatar with the player's pawn on its corner.
@Composable
private fun PlayerAvatar(
    player: GamePlayer,
    look: PlayerLook,
    modifier: Modifier = Modifier,
) {
    Box(modifier) {
        Avatar(player.user?.avatarUrl, size = 40.dp)
        PawnGlyph(look.color, look.shape, Modifier.align(Alignment.BottomEnd).offset(6.dp, 4.dp).size(20.dp))
    }
}

@Composable
private fun NameAndPoints(
    name: String,
    score: Int,
) {
    Text(name, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
    Text(
        stringResource(R.string.points_short, score),
        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
        maxLines = 1,
    )
}

@PreviewLightDark
@Composable
internal fun PlayerLegendPreview() {
    CyberopoliTheme {
        Surface {
            val players =
                listOf("Ada" to 120, "Bea" to 95, "Carlo" to 60).map { (name, points) ->
                    GamePlayer(
                        lobbyId = "",
                        lobbyCreatedAt = "",
                        gameId = "",
                        userId = name,
                        score = points,
                        cellPosition = 8,
                        round = 1,
                        winner = false,
                        user = User(id = name, username = name),
                    )
                }
            PlayerLegend(players, currentPlayerId = "Ada", modifier = Modifier.padding(16.dp))
        }
    }
}
