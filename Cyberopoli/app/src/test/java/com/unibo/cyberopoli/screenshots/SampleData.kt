package com.unibo.cyberopoli.screenshots

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.toMutableStateList
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.data.models.auth.AuthState
import com.unibo.cyberopoli.data.models.auth.User
import com.unibo.cyberopoli.data.models.game.GameAction
import com.unibo.cyberopoli.data.models.game.GameDialogData
import com.unibo.cyberopoli.data.models.game.GameHistory
import com.unibo.cyberopoli.data.models.game.createBoard
import com.unibo.cyberopoli.data.models.game.questions.chanceQuestions
import com.unibo.cyberopoli.data.models.lobby.LobbyStatus
import com.unibo.cyberopoli.data.models.settings.ThemeState
import com.unibo.cyberopoli.data.models.theme.Theme
import com.unibo.cyberopoli.testing.LOBBY_ID
import com.unibo.cyberopoli.testing.game
import com.unibo.cyberopoli.testing.lobby
import com.unibo.cyberopoli.testing.member
import com.unibo.cyberopoli.testing.player
import com.unibo.cyberopoli.ui.screens.auth.viewmodel.AuthParams
import com.unibo.cyberopoli.ui.screens.game.viewmodel.GameParams
import com.unibo.cyberopoli.ui.screens.home.viewmodel.HomeParams
import com.unibo.cyberopoli.ui.screens.lobby.viewmodel.LobbyParams
import com.unibo.cyberopoli.ui.screens.profile.viewmodel.ProfileParams
import com.unibo.cyberopoli.ui.screens.ranking.viewmodel.RankingParams
import com.unibo.cyberopoli.ui.screens.scan.viewmodel.ScanParams
import com.unibo.cyberopoli.ui.screens.settings.viewmodel.SettingsParams
import kotlinx.coroutines.flow.MutableStateFlow

// Fixed sample data for the screenshot tests. Bartolomeo's long name is there to catch text that gets cut.

private fun person(
    id: String,
    username: String,
    avatar: String,
    score: Int,
    wins: Int,
) = User(
    id = id,
    username = username,
    avatarUrl = avatar,
    totalScore = score,
    totalGames = wins * 2 + 2,
    totalWins = wins,
    createdAt = "2026-09-01T10:00:00",
)

private val me = person("me", "Ada", "avatar_female_1", score = 120, wins = 3)
private val bea = person("bea", "Bea", "avatar_female_2", score = 95, wins = 2)
private val bart = person("bart", "Bartolomeo_Cyberpunk99", "avatar_male_1", score = 210, wins = 5)
private val carlo = person("carlo", "Carlo", "avatar_male_2", score = 60, wins = 1)

private val ranking =
    listOf(
        bart,
        me,
        bea,
        carlo,
        person("dario", "Dario", "avatar_male_3", score = 40, wins = 1),
        person("elena", "Elena", "avatar_female_3", score = 30, wins = 0),
    )

// Two pawns share the start cell, so crowded cells show up too.
private val players =
    listOf(
        player("me", cellPosition = 10, score = 70).copy(user = me),
        player("bea", cellPosition = 8, score = 55).copy(user = bea),
        player("bart", cellPosition = 8, score = 40).copy(user = bart),
        player("carlo", cellPosition = 26, score = 35).copy(user = carlo),
    )

private val members =
    listOf(
        member("me", isReady = true).copy(user = me),
        member("bea", isReady = true).copy(user = bea),
        member("bart").copy(user = bart),
        member("carlo").copy(user = carlo),
    )

private fun match(
    date: String,
    score: Int,
    won: Boolean,
) = GameHistory(lobbyId = date, lobbyCreatedAt = date, gameId = date, userId = "me", score = score, winner = won)

fun authParams(state: AuthState = AuthState.Unauthenticated) =
    AuthParams(
        authState = mutableStateOf(state),
        login = { _, _ -> },
        loginGoogleUser = {},
        signUp = { _, _, _, _, _ -> },
        loginAnonymously = { _, _ -> },
        sendPasswordReset = {},
        sendOtp = { _, _, _ -> },
    )

fun homeParams() =
    HomeParams(
        user = mutableStateOf(me),
        topAppsUsage = listOf("YouTube" to 2.4, "WhatsApp" to 1.6, "Instagram" to 1.1, "TikTok" to 0.7).toMutableStateList(),
        gameHistories =
            listOf(
                match("2026-12-05T18:30:00", score = 80, won = true),
                match("2026-12-03T21:10:00", score = 35, won = false),
                match("2026-11-28T17:45:00", score = 60, won = true),
            ).toMutableStateList(),
        refreshTopApps = {},
        refreshGameHistory = {},
        hasUsageStatsPermission = { true },
    )

fun lobbyParams() =
    LobbyParams(
        lobbyId = LOBBY_ID,
        displayCode = "AS03PH",
        isGuest = false,
        user = mutableStateOf(me),
        lobby = mutableStateOf(lobby(hostId = "me", status = LobbyStatus.WAITING)),
        leaveLobby = {},
        isHost = { it?.id == "me" },
        toggleReady = {},
        allReady = mutableStateOf(false),
        members = members,
        setInApp = { _, _ -> },
        lobbyAlreadyStarted = mutableStateOf(false),
        startLobbyFlow = { _, _ -> },
    )

fun chanceQuestion() = chanceQuestions().first()

fun wrongAnswerResult(): GameDialogData.QuestionResult {
    val question = chanceQuestion()
    return GameDialogData.QuestionResult(
        titleRes = R.string.wrong_answer,
        messageRes = R.string.points_lost_message,
        messageArgs = listOf("3"),
        optionsRes = question.optionsRes,
        correctIndex = question.correctIndex,
        selectedIndex = 2,
    )
}

fun gameParams(dialog: GameDialogData? = null) =
    GameParams(
        lobbyCode = "AS03PH",
        game = mutableStateOf(game(turn = "me")),
        user = mutableStateOf(me),
        endTurn = {},
        lobby = mutableStateOf(lobby(hostId = "me")),
        rollDice = {},
        resetGame = {},
        diceRoll = mutableStateOf(null),
        movePlayer = {},
        gameOver = mutableStateOf(false),
        player = mutableStateOf(players.first()),
        onResultDismiss = {},
        refreshUserData = {},
        currentTurnIndex = mutableStateOf(0),
        cells = mutableStateOf(createBoard()),
        startAnimation = mutableStateOf(false),
        leaveLobby = {},
        players = mutableStateOf(players),
        isLoadingQuestion = mutableStateOf(false),
        members = mutableStateOf(members),
        dialogData = mutableStateOf(dialog),
        isActionInProgress = mutableStateOf(false),
        gameAction = mutableStateOf(listOf(GameAction("roll_dice", R.drawable.ic_dice) {})),
        updatePlayerScore = {},
        onDialogOptionSelected = {},
        setInApp = { _, _ -> },
        startGame = { _, _ -> },
    )

fun rankingParams() =
    RankingParams(user = mutableStateOf(me), rankingData = ranking.toMutableStateList(), isLoading = mutableStateOf(false))

fun profileParams() =
    ProfileParams(
        user = mutableStateOf(me),
        changeAvatar = {},
        updateUserInfo = { _, _, _, _ -> },
        updatePasswordWithOldPassword = { _, _, _, _ -> },
    )

fun settingsParams(dark: Boolean) =
    SettingsParams(
        changeTheme = {},
        themeState = ThemeState(if (dark) Theme.Dark else Theme.Light),
        language = MutableStateFlow("it"),
        changeLanguage = {},
        authState = mutableStateOf(AuthState.Authenticated),
        logout = {},
    )

fun scanParams() = ScanParams(setScannedValue = {}, authState = mutableStateOf(AuthState.Authenticated))
