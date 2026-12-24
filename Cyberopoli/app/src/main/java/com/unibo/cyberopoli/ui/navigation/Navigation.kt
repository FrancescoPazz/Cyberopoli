package com.unibo.cyberopoli.ui.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.unibo.cyberopoli.data.models.auth.AuthState
import com.unibo.cyberopoli.data.models.theme.Theme
import com.unibo.cyberopoli.ui.screens.auth.view.AuthScreen
import com.unibo.cyberopoli.ui.screens.auth.viewmodel.AuthParams
import com.unibo.cyberopoli.ui.screens.auth.viewmodel.AuthViewModel
import com.unibo.cyberopoli.ui.screens.game.view.GameScreen
import com.unibo.cyberopoli.ui.screens.game.viewmodel.GameParams
import com.unibo.cyberopoli.ui.screens.game.viewmodel.GameViewModel
import com.unibo.cyberopoli.ui.screens.home.view.HomeScreen
import com.unibo.cyberopoli.ui.screens.home.viewmodel.HomeParams
import com.unibo.cyberopoli.ui.screens.loading.view.LoadingScreen
import com.unibo.cyberopoli.ui.screens.lobby.view.LobbyScreen
import com.unibo.cyberopoli.ui.screens.lobby.viewmodel.LobbyParams
import com.unibo.cyberopoli.ui.screens.lobby.viewmodel.LobbyViewModel
import com.unibo.cyberopoli.ui.screens.profile.view.ProfileScreen
import com.unibo.cyberopoli.ui.screens.profile.viewmodel.ProfileParams
import com.unibo.cyberopoli.ui.screens.profile.viewmodel.ProfileViewModel
import com.unibo.cyberopoli.ui.screens.ranking.view.RankingScreen
import com.unibo.cyberopoli.ui.screens.ranking.viewmodel.RankingParams
import com.unibo.cyberopoli.ui.screens.ranking.viewmodel.RankingViewModel
import com.unibo.cyberopoli.ui.screens.scan.view.ScanScreen
import com.unibo.cyberopoli.ui.screens.scan.viewmodel.ScanParams
import com.unibo.cyberopoli.ui.screens.scan.viewmodel.ScanViewModel
import com.unibo.cyberopoli.ui.screens.settings.view.SettingScreen
import com.unibo.cyberopoli.ui.screens.settings.viewmodel.SettingsParams
import com.unibo.cyberopoli.ui.screens.settings.viewmodel.SettingsViewModel
import com.unibo.cyberopoli.ui.theme.CyberopoliTheme
import com.unibo.cyberopoli.ui.theme.SystemBars
import org.koin.androidx.compose.koinViewModel
import java.util.UUID

@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun CyberopoliNavGraph(navController: NavHostController) {
    val authViewModel = koinViewModel<AuthViewModel>()
    val scanViewModel = koinViewModel<ScanViewModel>()
    val settingsViewModel = koinViewModel<SettingsViewModel>()
    val profileViewModel = koinViewModel<ProfileViewModel>()
    val lobbyViewModel = koinViewModel<LobbyViewModel>()
    val gameViewModel = koinViewModel<GameViewModel>()

    val authState = authViewModel.authState.collectAsStateWithLifecycle()
    val scannedValue = scanViewModel.scannedValue.collectAsStateWithLifecycle()
    val themeState by settingsViewModel.state.collectAsStateWithLifecycle()
    val navigationState = rememberSaveableStateHolder()

    val darkTheme =
        when (themeState.theme) {
            Theme.Light -> false
            Theme.Dark -> true
            Theme.System -> isSystemInDarkTheme()
        }

    SystemBars(darkTheme)
    CyberopoliTheme(darkTheme) {
        if (authState.value == AuthState.Loading) {
            LoadingScreen()
            return@CyberopoliTheme
        }

        val startRoute =
            when (authState.value) {
                is AuthState.Authenticated -> {
                    LaunchedEffect(Unit) {
                        profileViewModel.getUser()
                    }
                    CyberopoliRoute.Home
                }
                else -> {
                    if (authState.value is AuthState.AnonymousAuthenticated) {
                        LaunchedEffect(Unit) {
                            profileViewModel.getUser()
                        }
                    }
                    CyberopoliRoute.Auth
                }
            }

        // Keeps what the screens saved (e.g. typed text) while the loading screen briefly replaces them.
        navigationState.SaveableStateProvider("navigation") {
            NavHost(
                navController = navController,
                startDestination = startRoute,
            ) {
                composable<CyberopoliRoute.Auth> {
                    AuthScreen(
                        navController,
                        AuthParams(
                            login = authViewModel::login,
                            signUp = authViewModel::signUp,
                            authState = authState,
                            loginGoogleUser = authViewModel::loginGoogle,
                            loginAnonymously = authViewModel::loginAnonymously,
                            sendPasswordReset = authViewModel::sendPasswordReset,
                            sendOtp = authViewModel::sendOTPCode,
                        ),
                    )
                }
                composable<CyberopoliRoute.Scan> {
                    ScanScreen(
                        navController,
                        ScanParams(
                            setScannedValue = scanViewModel::setScannedValue,
                            authState = authState,
                        ),
                    )
                }
                composable<CyberopoliRoute.Settings> {
                    SettingScreen(
                        navController,
                        SettingsParams(
                            themeState = themeState,
                            logout = authViewModel::logout,
                            authState = authState,
                            changeTheme = settingsViewModel::changeTheme,
                            language = settingsViewModel.language,
                            changeLanguage = settingsViewModel::changeLanguage,
                        ),
                    )
                }
                composable<CyberopoliRoute.Home> {
                    HomeScreen(
                        navController,
                        HomeParams(
                            user = profileViewModel.user,
                            gameHistories = profileViewModel.gameHistories,
                            topAppsUsage = profileViewModel.topAppsUsage,
                            refreshTopApps = profileViewModel::refreshTopApps,
                            refreshGameHistory = profileViewModel::refreshGameHistory,
                            hasUsageStatsPermission = profileViewModel::hasUsageStatsPermission,
                        ),
                    )
                }
                composable<CyberopoliRoute.Profile> {
                    ProfileScreen(
                        navController,
                        ProfileParams(
                            user = profileViewModel.user,
                            changeAvatar = profileViewModel::changeAvatar,
                            updateUserInfo = profileViewModel::updateUserInfo,
                            updatePasswordWithOldPassword = profileViewModel::updatePasswordWithOldPassword,
                        ),
                    )
                }
                composable<CyberopoliRoute.Ranking> {
                    val rankingVm = koinViewModel<RankingViewModel>()
                    RankingScreen(
                        navController,
                        RankingParams(
                            rankingData = rankingVm.rankingUsers,
                            user = profileViewModel.user,
                            isLoading = rankingVm.isLoading,
                        ),
                    )
                }
                composable<CyberopoliRoute.Lobby> {
                    val isGuest = profileViewModel.user.value?.isGuest ?: true
                    val members by lobbyViewModel.membersState.collectAsStateWithLifecycle()
                    val lobbyCode = scannedValue.value ?: error("Scanned value is null")
                    LobbyScreen(
                        navController,
                        LobbyParams(
                            lobbyId = UUID.nameUUIDFromBytes(lobbyCode.toByteArray()).toString(),
                            displayCode = lobbyCode,
                            lobby = lobbyViewModel.lobbyState.collectAsStateWithLifecycle(),
                            lobbyAlreadyStarted = lobbyViewModel.lobbyAlreadyStarted,
                            isGuest = isGuest,
                            members = members,
                            leaveLobby = lobbyViewModel::leaveLobby,
                            isHost = lobbyViewModel::isHost,
                            toggleReady = lobbyViewModel::toggleReady,
                            startLobbyFlow = lobbyViewModel::startLobbyFlow,
                            allReady = lobbyViewModel.allReady.collectAsStateWithLifecycle(false),
                            setInApp = lobbyViewModel::setInApp,
                            user = profileViewModel.user,
                        ),
                    )
                }
                composable<CyberopoliRoute.Game> {
                    val lobby = lobbyViewModel.lobbyState.collectAsStateWithLifecycle()
                    val members = lobbyViewModel.membersState.collectAsStateWithLifecycle()
                    val game = gameViewModel.game.collectAsStateWithLifecycle()
                    val gameAction = gameViewModel.actionsPermitted.collectAsStateWithLifecycle()
                    val player = gameViewModel.player.collectAsStateWithLifecycle()
                    val players = gameViewModel.players.collectAsStateWithLifecycle()
                    val diceRoll = gameViewModel.diceRoll.collectAsStateWithLifecycle()
                    val dialogData = gameViewModel.dialog.collectAsStateWithLifecycle()
                    val turnIndex =
                        players.value.indexOfFirst { p -> p.userId == game.value?.turn }

                    GameScreen(
                        navController = navController,
                        gameParams =
                            GameParams(
                                lobbyCode = scannedValue.value.orEmpty(),
                                game = game,
                                lobby = lobby,
                                members = members,
                                player = player,
                                players = players,
                                diceRoll = diceRoll,
                                dialogData = dialogData,
                                gameAction = gameAction,
                                cells = gameViewModel.cells,
                                endTurn = gameViewModel::endTurn,
                                gameOver = gameViewModel.gameOver,
                                rollDice = gameViewModel::rollDice,
                                setInApp = lobbyViewModel::setInApp,
                                resetGame = gameViewModel::resetGame,
                                startGame = gameViewModel::startGame,
                                movePlayer = gameViewModel::movePlayer,
                                leaveLobby = lobbyViewModel::leaveLobby,
                                currentTurnIndex = rememberUpdatedState(turnIndex),
                                onResultDismiss = gameViewModel::onResultDismiss,
                                refreshUserData = profileViewModel::refreshUserData,
                                updatePlayerScore = gameViewModel::updatePlayerScore,
                                onDialogOptionSelected = gameViewModel::onDialogOptionSelected,
                                startAnimation = gameViewModel.startAnimation.collectAsStateWithLifecycle(),
                                isLoadingQuestion = gameViewModel.isLoadingQuestion.collectAsStateWithLifecycle(),
                                isActionInProgress = gameViewModel.isActionInProgress.collectAsStateWithLifecycle(),
                                user = profileViewModel.user,
                            ),
                    )
                }
            }
        }
    }
}
