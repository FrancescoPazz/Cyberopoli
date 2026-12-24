package com.unibo.cyberopoli.ui.screens.lobby.view.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.data.models.auth.User
import com.unibo.cyberopoli.ui.components.ArcadeButton
import com.unibo.cyberopoli.ui.components.CyberOutlinedButton
import com.unibo.cyberopoli.ui.components.TightButtonPadding

@Composable
fun LobbyActions(
    user: User,
    isHost: (user: User) -> Boolean,
    allReady: State<Boolean?>,
    isReady: Boolean,
    onToggleReadyClick: (user: User) -> Unit,
    onStartGameClick: () -> Unit,
    onExitClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            val buttonModifier = Modifier.weight(1f).fillMaxHeight()
            CyberOutlinedButton(onClick = onExitClick, modifier = buttonModifier, contentPadding = TightButtonPadding) {
                Text(stringResource(R.string.exit), textAlign = TextAlign.Center)
            }
            FilledTonalButton(
                onClick = { onToggleReadyClick(user) },
                modifier = buttonModifier.heightIn(min = 48.dp),
                contentPadding = TightButtonPadding,
            ) {
                Text(stringResource(if (isReady) R.string.not_ready else R.string.ready), textAlign = TextAlign.Center)
            }
        }
        if (isHost(user) && allReady.value == true) {
            ArcadeButton(stringResource(R.string.start), onStartGameClick)
        }
    }
}
