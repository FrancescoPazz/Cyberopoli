package com.unibo.cyberopoli.ui.components

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.data.models.game.GameAction
import com.unibo.cyberopoli.ui.theme.CyberopoliTheme

private const val WAIT_YOUR_TURN = "wait_your_turn"

/**
 * The game's actions: one action is the arcade button, two are equal tonal buttons,
 * so the interface never pushes the player towards either choice.
 */
@Composable
fun GameBottomBar(
    actions: List<GameAction>,
    isActionInProgress: State<Boolean>,
) {
    val enabled = !isActionInProgress.value
    // Checked again on every tap: a second tap can land before the bar redraws, and most actions do not guard themselves.
    val perform: (GameAction) -> Unit = { if (!isActionInProgress.value) it.action() }
    Row(
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val single = actions.singleOrNull()
        if (single != null) {
            ArcadeButton(
                text = actionLabel(single.id),
                onClick = { perform(single) },
                icon = single.iconRes?.let { painterResource(it) },
                enabled = enabled && single.id != WAIT_YOUR_TURN,
            )
        } else {
            actions.forEach { action ->
                FilledTonalButton(
                    onClick = { perform(action) },
                    enabled = enabled,
                    modifier = Modifier.weight(1f).fillMaxHeight().heightIn(min = 48.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    action.iconRes?.let {
                        Icon(painterResource(it), contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(actionLabel(action.id), textAlign = TextAlign.Center)
                }
            }
        }
    }
}

// The strings of the actions are named after their ids.
@SuppressLint("DiscouragedApi")
@Composable
private fun actionLabel(id: String): String {
    val context = LocalContext.current
    val resources = LocalResources.current
    val resId = remember(id) { resources.getIdentifier(id, "string", context.packageName) }
    return stringResource(resId)
}

@PreviewLightDark
@Composable
internal fun GameBottomBarPreview() {
    CyberopoliTheme {
        Surface {
            Column {
                GameBottomBar(listOf(GameAction("roll_dice", R.drawable.ic_dice) {}), remember { mutableStateOf(false) })
                GameBottomBar(listOf(GameAction(WAIT_YOUR_TURN, R.drawable.ic_stop_hand) {}), remember { mutableStateOf(false) })
                GameBottomBar(
                    listOf(GameAction("subscribe", R.drawable.ic_subscribe) {}, GameAction("turn_pass", R.drawable.ic_skip) {}),
                    remember { mutableStateOf(false) },
                )
            }
        }
    }
}
