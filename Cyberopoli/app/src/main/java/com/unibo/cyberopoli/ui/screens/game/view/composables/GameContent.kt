package com.unibo.cyberopoli.ui.screens.game.view.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.ui.components.GameBottomBar
import com.unibo.cyberopoli.ui.components.TopBar
import com.unibo.cyberopoli.ui.components.primaryHalo
import com.unibo.cyberopoli.ui.screens.ar.view.ARBox
import com.unibo.cyberopoli.ui.screens.game.viewmodel.GameParams

@Composable
fun GameContent(
    navController: NavHostController,
    gameParams: GameParams,
) {
    var isArMode by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.primaryHalo(MaterialTheme.colorScheme),
        topBar = {
            if (!isArMode) GameTopBar(navController, gameParams, onArMode = { isArMode = it })
        },
        bottomBar = {
            GameBottomBar(
                actions = gameParams.gameAction.value!!,
                isActionInProgress = gameParams.isActionInProgress,
            )
        },
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) { padding ->
        if (isArMode) {
            ArGame(gameParams, onClose = { isArMode = false }, Modifier.padding(padding))
        } else {
            BoardGame(gameParams, Modifier.padding(padding))
        }
    }
}

@Composable
private fun GameTopBar(
    navController: NavHostController,
    gameParams: GameParams,
    onArMode: (Boolean) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    TopBar(
        navController,
        subtitle = stringResource(R.string.lobby_code_value, gameParams.lobbyCode),
        actions = {
            FilledTonalIconToggleButton(
                checked = false,
                onCheckedChange = onArMode,
                modifier = Modifier.padding(end = 8.dp).size(48.dp),
                colors =
                    IconButtonDefaults.filledTonalIconToggleButtonColors(
                        containerColor = colors.secondaryContainer,
                        contentColor = colors.onSecondaryContainer,
                    ),
            ) {
                Icon(Icons.Filled.ViewInAr, contentDescription = stringResource(R.string.ar_mode))
            }
        },
        onBackPressed = {
            gameParams.resetGame()
            gameParams.leaveLobby(gameParams.user.value!!)
            navController.navigateUp()
            navController.navigateUp()
        },
    )
}

/** The players above the board, which sits in the middle of what is left; on short screens they scroll. */
@Composable
private fun BoardGame(
    gameParams: GameParams,
    modifier: Modifier = Modifier,
) {
    val players = gameParams.players.value.orEmpty()
    val currentPlayerId = gameParams.game.value?.turn
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        PlayerLegend(players, currentPlayerId)
        GameMap(
            cells = gameParams.cells.value!!,
            players = players,
            currentPlayerId = currentPlayerId,
            myId = gameParams.player.value?.userId,
            diceRoll = gameParams.diceRoll.value,
            modifier = Modifier.padding(vertical = 16.dp).widthIn(max = 560.dp),
        )
        Spacer(Modifier)
    }
}

@Composable
private fun ArGame(
    gameParams: GameParams,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxSize()) {
        ARBox(players = gameParams.players.value)
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalIconButton(onClick = onClose, modifier = Modifier.size(48.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.close_ar))
            }
            PlayerLegend(gameParams.players.value.orEmpty(), gameParams.game.value?.turn)
        }
    }
}
