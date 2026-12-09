package com.unibo.cyberopoli.ui.screens.lobby.view.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.data.models.auth.User
import com.unibo.cyberopoli.data.models.lobby.LobbyMember
import com.unibo.cyberopoli.ui.components.Section
import com.unibo.cyberopoli.util.PlayerColorUtils

@Composable
fun LobbyContent(
    user: User,
    members: List<LobbyMember>,
    displayCode: String,
    isHost: (user: User?) -> Boolean,
    isReady: Boolean,
    allReady: State<Boolean?>,
    onToggleReadyClick: (user: User) -> Unit,
    onStartGameClick: () -> Unit,
    onExitClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val players = members.distinctBy { it.userId }
    val ids = players.map { it.userId }
    // The buttons stay at the bottom, and everything scrolls when the screen is too short.
    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 16.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            if (displayCode.isNotBlank()) LobbyCode(displayCode)
            Section(title = stringResource(R.string.players_in_lobby, players.size)) {
                players.forEach { PlayerRow(it, look = PlayerColorUtils.lookFor(it.userId, ids)) }
            }
        }
        LobbyActions(
            user = user,
            isHost = isHost,
            allReady = allReady,
            isReady = isReady,
            onToggleReadyClick = onToggleReadyClick,
            onStartGameClick = onStartGameClick,
            onExitClick = onExitClick,
            modifier = Modifier.padding(top = 24.dp),
        )
    }
}
