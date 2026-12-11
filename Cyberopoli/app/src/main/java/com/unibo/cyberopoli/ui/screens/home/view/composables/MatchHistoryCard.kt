package com.unibo.cyberopoli.ui.screens.home.view.composables

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.data.models.game.GameHistory
import com.unibo.cyberopoli.ui.components.CyberOutlinedButton
import com.unibo.cyberopoli.ui.components.EmptyState
import com.unibo.cyberopoli.ui.components.Section
import com.unibo.cyberopoli.util.parseServerTimestamp
import java.time.Instant

private const val COLLAPSED_MATCH_COUNT = 3

@Composable
fun MatchHistoryCard(
    gameHistory: List<GameHistory>?,
    onNewGame: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAll by remember { mutableStateOf(false) }
    Section(modifier, title = stringResource(R.string.latest_games)) {
        if (gameHistory.isNullOrEmpty()) {
            EmptyState(stringResource(R.string.no_games_played), stringResource(R.string.new_game_button), onNewGame)
        } else {
            val matches = gameHistory.sortedByDescending { parseServerTimestamp(it.lobbyCreatedAt) ?: Instant.MIN }
            matches.take(if (showAll) matches.size else COLLAPSED_MATCH_COUNT).forEach { MatchHistoryItem(it) }
            if (matches.size > COLLAPSED_MATCH_COUNT && !showAll) {
                CyberOutlinedButton(onClick = { showAll = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.load_all))
                }
            }
        }
    }
}
