package com.unibo.cyberopoli.ui.screens.profile.view.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.Stadium
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.data.models.auth.User
import com.unibo.cyberopoli.ui.components.Section

@Composable
fun GameStatisticsSection(user: User) {
    val winRate =
        if (user.totalGames > 0) {
            "${(user.totalWins.toDouble() / user.totalGames * 100).toInt()}%"
        } else {
            stringResource(R.string.not_available)
        }
    Section(title = stringResource(R.string.your_game_stats)) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                GameStatItem(stringResource(R.string.total_score), "${user.totalScore}", Icons.Filled.Functions, Modifier.weight(1f))
                GameStatItem(stringResource(R.string.games_played), "${user.totalGames}", Icons.Filled.Stadium, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                GameStatItem(stringResource(R.string.wins), "${user.totalWins}", Icons.Filled.EmojiEvents, Modifier.weight(1f))
                GameStatItem(stringResource(R.string.win_rate), winRate, Icons.AutoMirrored.Filled.TrendingUp, Modifier.weight(1f))
            }
        }
    }
}
