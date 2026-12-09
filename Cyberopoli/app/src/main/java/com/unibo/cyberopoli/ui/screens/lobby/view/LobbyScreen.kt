package com.unibo.cyberopoli.ui.screens.lobby.view

import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.ui.components.AppLifecycleTracker
import com.unibo.cyberopoli.ui.components.AppLifecycleTrackerScreenContext
import com.unibo.cyberopoli.ui.components.BottomBar
import com.unibo.cyberopoli.ui.components.TopBar
import com.unibo.cyberopoli.ui.navigation.CyberopoliRoute
import com.unibo.cyberopoli.ui.screens.loading.view.LoadingScreen
import com.unibo.cyberopoli.ui.screens.lobby.view.composables.LobbyContent
import com.unibo.cyberopoli.ui.screens.lobby.view.composables.LobbyStarterEffects
import com.unibo.cyberopoli.ui.screens.lobby.viewmodel.LobbyParams

@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun LobbyScreen(
    navController: NavHostController,
    lobbyParams: LobbyParams,
) {
    val resources = LocalResources.current
    val user = lobbyParams.user.value

    if (user == null) {
        LoadingScreen()
        return
    }

    AppLifecycleTracker(
        AppLifecycleTrackerScreenContext.LOBBY,
        user,
        lobbyParams.setInApp,
    ) {
        navController.navigate(CyberopoliRoute.Home) {
            launchSingleTop = true
            restoreState = true
        }
        lobbyParams.leaveLobby(user)
    }

    LobbyStarterEffects(
        navController = navController,
        params = lobbyParams,
    )

    BackHandler {
        lobbyParams.leaveLobby(user)
        navController.popBackStack()
    }

    Scaffold(
        topBar = {
            TopBar(navController, showSettings = lobbyParams.isGuest) {
                lobbyParams.leaveLobby(user)
                navController.popBackStack()
            }
        },
        bottomBar = {
            if (!lobbyParams.isGuest) BottomBar(navController)
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { paddingValues ->
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (lobbyParams.lobbyAlreadyStarted.value) {
                Toast
                    .makeText(
                        navController.context,
                        resources.getString(R.string.lobby_already_started),
                        Toast.LENGTH_SHORT,
                    ).show()
                navController.navigate(CyberopoliRoute.Home) {
                    launchSingleTop = true
                    restoreState = true
                }
            } else if (lobbyParams.lobbyId.isEmpty() || lobbyParams.members.isEmpty()) {
                LoadingScreen()
            } else {
                LobbyContent(
                    user = user,
                    members = lobbyParams.members,
                    displayCode = lobbyParams.displayCode,
                    isHost = lobbyParams.isHost,
                    allReady = lobbyParams.allReady,
                    onToggleReadyClick = lobbyParams.toggleReady,
                    onStartGameClick = {
                        navController.navigate(CyberopoliRoute.Game) {
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onExitClick = {
                        lobbyParams.leaveLobby(user)
                        navController.popBackStack()
                    },
                    modifier = Modifier.fillMaxSize(),
                    isReady =
                        lobbyParams.members.find { it.userId == user.id }?.isReady
                            ?: false,
                )
            }
        }
    }
}
