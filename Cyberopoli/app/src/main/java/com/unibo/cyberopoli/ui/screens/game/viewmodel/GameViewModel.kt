package com.unibo.cyberopoli.ui.screens.game.viewmodel

import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.data.models.game.Game
import com.unibo.cyberopoli.data.models.game.GameAction
import com.unibo.cyberopoli.data.models.game.GameAsset
import com.unibo.cyberopoli.data.models.game.GameCell
import com.unibo.cyberopoli.data.models.game.GameDialogData
import com.unibo.cyberopoli.data.models.game.GameEvent
import com.unibo.cyberopoli.data.models.game.GamePlayer
import com.unibo.cyberopoli.data.models.game.GameTypeCell
import com.unibo.cyberopoli.data.models.game.PERIMETER_CELLS
import com.unibo.cyberopoli.data.models.game.PERIMETER_PATH
import com.unibo.cyberopoli.data.models.game.createBoard
import com.unibo.cyberopoli.data.models.game.getAssetPositionFromPerimeterPosition
import com.unibo.cyberopoli.data.models.game.questions.chanceQuestions
import com.unibo.cyberopoli.data.models.game.questions.hackerStatements
import com.unibo.cyberopoli.data.models.lobby.Lobby
import com.unibo.cyberopoli.data.models.lobby.LobbyMember
import com.unibo.cyberopoli.data.models.lobby.LobbyStatus
import com.unibo.cyberopoli.data.repositories.game.GameRepository
import com.unibo.cyberopoli.data.repositories.lobby.LobbyRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlin.math.abs

class GameViewModel(
    lobbyRepository: LobbyRepository,
    private val gameRepository: GameRepository,
) : ViewModel() {
    private var contentPublicationOptions: List<ContentPublicationOption> = emptyList()

    val lobby: StateFlow<Lobby?> = lobbyRepository.currentLobby
    val game: StateFlow<Game?> = gameRepository.currentGame
    val cells = mutableStateOf(createBoard())
    private var chanceQuestions = mutableStateOf(chanceQuestions())
    private var hackerStatements = mutableStateOf(hackerStatements())

    // Mine variables
    val player: StateFlow<GamePlayer?> = gameRepository.currentPlayer
    val players: StateFlow<List<GamePlayer>> = gameRepository.currentPlayers
    private val events: StateFlow<List<GameEvent>> = gameRepository.currentGameEvents
    private val assets: StateFlow<List<GameAsset>> = gameRepository.currentGameAssets

    private val subscriptions = MutableStateFlow<List<GameTypeCell>>(emptyList())

    private val _startAnimation = MutableStateFlow(false)
    val startAnimation: StateFlow<Boolean> = _startAnimation

    private val _diceRoll = MutableStateFlow<Int?>(null)
    val diceRoll: StateFlow<Int?> = _diceRoll

    private val _dialog = MutableStateFlow<GameDialogData?>(null)
    val dialog: StateFlow<GameDialogData?> = _dialog

    private val _isLoadingQuestion = MutableStateFlow(false)
    val isLoadingQuestion: StateFlow<Boolean> = _isLoadingQuestion

    private val _isActionInProgress = MutableStateFlow(false)
    val isActionInProgress: StateFlow<Boolean> = _isActionInProgress

    private val _gameOver = mutableStateOf(false)
    val gameOver: State<Boolean> = _gameOver

    private val skipNext = MutableStateFlow(false)
    private val hasVpn = MutableStateFlow(false)
    private val playersBlocked = MutableStateFlow<Set<GamePlayer>>(emptySet())
    private val previousTurn = MutableStateFlow<String?>(null)

    private val rollDiceAction =
        GameAction(
            id = "roll_dice",
            iconRes = R.drawable.ic_dice,
            action = { rollDice() },
        )

    private val waitTurnAction =
        GameAction(
            id = "wait_your_turn",
            iconRes = R.drawable.ic_stop_hand,
            action = { },
        )

    private val passTurnAction =
        GameAction(
            id = "turn_pass",
            iconRes = R.drawable.ic_skip,
            action = { endTurn() },
        )

    private val _actionsPermitted = MutableStateFlow<List<GameAction>>(emptyList())
    val actionsPermitted: StateFlow<List<GameAction>> = _actionsPermitted.asStateFlow()

    init {
        viewModelScope.launch {
            val generatedHackerStatement = gameRepository.generateDigitalWellBeingStatements()
            hackerStatements.value = hackerStatements.value.plus(generatedHackerStatement)
        }
        // Initial turn logic
        viewModelScope.launch {
            player
                .combine(game) { playerValue, gameValue ->
                    // Game Flow
                    Pair(playerValue, gameValue)
                }.filterNotNull()
                .filter { (p, g) -> p != null && g != null }
                .onEach { (currentPlayer, currentGame) ->

                    val isMyTurn = currentGame!!.turn == currentPlayer?.userId
                    val currentActionId = _actionsPermitted.value.firstOrNull()?.id
                    val turnChanged = previousTurn.value != currentGame.turn

                    if (turnChanged) {
                        previousTurn.value = currentGame.turn

                        if (isMyTurn) {
                            if (skipNext.value) {
                                skipNext.value = false
                                _actionsPermitted.value = listOf(waitTurnAction)
                                _dialog.value =
                                    GameDialogData.Alert(
                                        titleRes = R.string.broken_router,
                                        messageRes = R.string.broken_router_desc,
                                    )
                                nextTurn()
                            } else {
                                _actionsPermitted.value = listOf(rollDiceAction)
                            }
                        } else {
                            if (currentActionId == null || currentActionId != waitTurnAction.id) {
                                _actionsPermitted.value = listOf(waitTurnAction)
                            }
                        }
                    }
                }.catch { e ->
                    Log.e(
                        "GameViewModel",
                        "Error observing combined turn/player changes: ${e.message}",
                        e,
                    )
                    _actionsPermitted.value = emptyList()
                }.launchIn(viewModelScope)
        }

        viewModelScope.launch {
            lobby
                .filterNotNull()
                .map { it.status }
                .distinctUntilChanged()
                .onEach { newStatus ->
                    if (newStatus == LobbyStatus.FINISHED.value) {
                        _gameOver.value = true
                        runCatching { gameRepository.saveUserProgress() }
                            .onFailure { e ->
                                Log.e("GameViewModel", "saveUserProgress failed: ${e.message}", e)
                            }
                        runCatching { gameRepository.clearGameData() }
                            .onFailure { e ->
                                Log.e("GameViewModel", "clearGameData failed: ${e.message}", e)
                            }
                    }
                }.launchIn(viewModelScope)
        }

        viewModelScope.launch {
            events
                .filterNotNull()
                .distinctUntilChanged()
                .collect { events ->
                    Log.d("GameViewModel", "GameEvents: $events")
                    val latestEvent = events.lastOrNull() ?: return@collect
                    if (latestEvent.eventType == GameTypeCell.BLOCK_PLAYER &&
                        latestEvent.recipientUserId == player.value?.userId &&
                        latestEvent.senderUserId != player.value?.userId
                    ) {
                        skipNext.value = true
                    }
                }
        }

        viewModelScope.launch {
            assets
                .filterNotNull()
                .distinctUntilChanged()
                .collect { assets ->
                    Log.d("GameViewModel", "GameAssets: $assets")
                    syncBoardWithActiveAssets()
                }
        }

        viewModelScope.launch {
            players
                .filterNotNull()
                .distinctUntilChanged()
                .collect { currentPlayers ->
                    Log.d("GameViewModel", "GamePlayers: $currentPlayers")
                    syncBoardWithActiveAssets()
                }
        }
    }

    fun resetGame() {
        _gameOver.value = false
        _startAnimation.value = false
        _diceRoll.value = null
        _dialog.value = null
        _isLoadingQuestion.value = false
        skipNext.value = false
        hasVpn.value = false
        playersBlocked.value = emptySet()
        previousTurn.value = null
        subscriptions.value = emptyList()
        _actionsPermitted.value = emptyList()
        cells.value = createBoard()
    }

    private fun syncBoardWithActiveAssets() {
        val currentAssets = assets.value

        cells.value =
            createBoard().toMutableList().apply {
                currentAssets.forEach { asset ->
                    getAssetPositionFromPerimeterPosition(asset.cellId)?.let { position ->
                        this[position] =
                            GameCell(
                                asset.cellId.toString(),
                                GameTypeCell.OCCUPIED,
                                "Occupied",
                            )
                    }
                }
            }
    }

    private fun nextTurn() {
        if (game.value == null || players.value.isEmpty()) return

        viewModelScope.launch {
            players.value.let { players ->
                val currentTurnUserId = game.value!!.turn
                val currentTurnIndex = players.indexOfFirst { it.userId == currentTurnUserId }
                val nextIdx = (currentTurnIndex + 1) % players.size
                val nextPlayerId = players[nextIdx].userId
                gameRepository.setNextTurn(nextPlayerId)
                if (nextPlayerId == player.value?.userId) {
                    _actionsPermitted.value = listOf(rollDiceAction)
                }
            }
        }
    }

    fun startGame(
        passedLobby: Lobby,
        lobbyMembers: List<LobbyMember>,
    ) {
        viewModelScope.launch {
            gameRepository.createOrGetGame(passedLobby, lobbyMembers)
            joinGame()
        }
    }

    private fun joinGame() {
        viewModelScope.launch {
            gameRepository.joinGame()
        }
    }

    fun rollDice() {
        if (_isActionInProgress.value) return
        _isActionInProgress.value = true

        viewModelScope.launch {
            _diceRoll.value = (1..6).random()
            _dialog.value =
                GameDialogData.Alert(
                    titleRes = R.string.roll_dice,
                    messageRes = R.string.roll_dice_desc,
                    messageArgs = listOf(_diceRoll.value.toString()),
                )
            _actionsPermitted.value =
                listOf(
                    GameAction(
                        id = "move_on",
                        iconRes = R.drawable.ic_move_on,
                        action = {
                            movePlayer()
                        },
                    ),
                )
        }
        _isActionInProgress.value = false
    }

    fun movePlayer() {
        _isActionInProgress.value = true

        viewModelScope.launch {
            val currentPlayer = player.value ?: return@launch
            val me =
                players.value.firstOrNull { it.userId == currentPlayer.userId } ?: return@launch

            val oldCellPosition = me.cellPosition
            val diceRolled = _diceRoll.value ?: 0
            if (diceRolled <= 0) return@launch

            val path = PERIMETER_PATH
            val oldPathIndex = path.indexOf(oldCellPosition)
            if (oldPathIndex == -1) return@launch

            val steps =
                (1..diceRolled).map { step ->
                    path[(oldPathIndex + step) % path.size]
                }

            val animationDelayMs = 200L
            for (newPos in steps) {
                gameRepository.updatePlayerPosition(newPos)
                checkAndReleaseAssetAt(newPos, currentPlayer.userId)
                delay(animationDelayMs)
            }

            if (oldPathIndex + diceRolled >= path.size) {
                increasePlayerRound()
            }

            PERIMETER_CELLS[steps.last()]?.let { landedCell ->
                handleLanding(landedCell)
            } ?: Log.e("GameViewModel", "Landed on a cell not in PERIMETER_CELLS: ${steps.last()}")

            _isActionInProgress.value = false
        }
    }

    private suspend fun spendCurrentPlayerPoints(cost: Int): Boolean {
        if (cost <= 0) return true

        val currentPlayer = player.value ?: return false
        if (currentPlayer.score < cost) {
            _dialog.value =
                GameDialogData.Alert(
                    titleRes = R.string.error,
                    messageRes = R.string.not_enough_internet_points,
                    messageArgs = listOf(cost.toString(), currentPlayer.score.toString()),
                )
            return false
        }

        gameRepository.updatePlayerScore(-cost)
        return true
    }

    private fun handleLanding(gameCell: GameCell) {
        val gameTypeCell = gameCell.type
        val currentAssets = assets.value
        val isCellOwned = currentAssets.any { it.cellId.toString() == gameCell.id }
        val amISubscribe = subscriptions.value.contains(gameTypeCell)
        val amIOwner = currentAssets.any { it.cellId.toString() == gameCell.id && it.ownerId == player.value?.userId }

        viewModelScope.launch {
            _actionsPermitted.value =
                listOf(
                    GameAction(
                        id = "turn_pass",
                        iconRes = R.drawable.ic_skip,
                        action = {
                            endTurn()
                        },
                    ),
                )

            when (gameTypeCell) {
                GameTypeCell.START -> {
                    Log.d(
                        "GameViewModel",
                        "Landed on START cell.",
                    )
                }

                GameTypeCell.CHANCE -> {
                    showDialogPerType(GameTypeCell.CHANCE)
                }

                GameTypeCell.HACKER -> {
                    showDialogPerType(GameTypeCell.HACKER)
                }

                GameTypeCell.BLOCK_CONTENT -> {
                    showDialogPerType(GameTypeCell.BLOCK_CONTENT)
                }

                GameTypeCell.BLOCK_PLAYER -> {
                    showDialogPerType(GameTypeCell.BLOCK_PLAYER)
                }

                GameTypeCell.VPN -> {
                    hasVpn.value = true
                    gameRepository.addGameEvent(
                        GameEvent(
                            lobbyId = game.value!!.lobbyId,
                            lobbyCreatedAt = game.value!!.lobbyCreatedAt,
                            gameId = game.value!!.id,
                            senderUserId = player.value!!.userId,
                            eventType = GameTypeCell.VPN,
                        ),
                    )
                    showDialogPerType(GameTypeCell.VPN)
                }

                GameTypeCell.BROKEN_ROUTER -> {
                    showDialogPerType(GameTypeCell.BROKEN_ROUTER)
                }

                else -> {
                    if (!isCellOwned) {
                        if (!amISubscribe) {
                            _actionsPermitted.value +=
                                listOf(
                                    GameAction(
                                        id = "subscribe",
                                        iconRes = R.drawable.ic_subscribe,
                                        action = {
                                            _dialog.value =
                                                GameDialogData.SubscribeChoice(
                                                    titleRes = R.string.subscribe,
                                                    messageRes = R.string.subscribe_desc,
                                                    messageArgs = listOf(gameCell.value.toString()),
                                                    optionsRes =
                                                        listOf(
                                                            R.string.accept,
                                                            R.string.decline,
                                                        ),
                                                    cost = gameCell.value ?: 0,
                                                )
                                        },
                                    ),
                                )
                        } else {
                            val baseCost = (10..15).random()
                            contentPublicationOptions =
                                listOf(
                                    ContentPublicationOption(
                                        labelRes = R.string.publish_content_one_turn,
                                        labelArgs = listOf(baseCost.toString()),
                                        cost = baseCost,
                                        durationTurns = 1,
                                    ),
                                    ContentPublicationOption(
                                        labelRes = R.string.publish_content_two_turns,
                                        labelArgs = listOf((baseCost + 5).toString()),
                                        cost = baseCost + 5,
                                        durationTurns = 2,
                                    ),
                                    ContentPublicationOption(
                                        labelRes = R.string.publish_content_three_turns,
                                        labelArgs = listOf((baseCost + 10).toString()),
                                        cost = baseCost + 10,
                                        durationTurns = 3,
                                    ),
                                )
                            _actionsPermitted.value +=
                                listOf(
                                    GameAction(
                                        id = "make_content",
                                        iconRes = R.drawable.ic_make_content,
                                        action = {
                                            _dialog.value =
                                                GameDialogData.MakeContentChoice(
                                                    titleRes = R.string.make_content,
                                                    messageRes = R.string.make_content_desc,
                                                    optionsRes = contentPublicationOptions.map { it.labelRes },
                                                    optionsArgs = contentPublicationOptions.map { it.labelArgs },
                                                    cost = baseCost,
                                                )
                                        },
                                    ),
                                )
                        }
                    } else if (!amIOwner) {
                        if (hasVpn.value) {
                            _dialog.value =
                                GameDialogData.Alert(
                                    titleRes = R.string.get_vpn,
                                    messageRes = R.string.vpn_avoid_pay,
                                )
                        } else {
                            val cellOwnerId =
                                assets.value
                                    .firstOrNull { asset ->
                                        asset.cellId.toString() == gameCell.id
                                    }?.ownerId ?: return@launch

                            val isOwnerBlocked = playersBlocked.value.any { it.userId == cellOwnerId }

                            if (isOwnerBlocked) {
                                _dialog.value =
                                    GameDialogData.Alert(
                                        titleRes = R.string.content_blocked_title,
                                        messageRes = R.string.content_blocked_desc,
                                    )
                                return@launch
                            }

                            _dialog.value =
                                GameDialogData.Alert(
                                    titleRes = R.string.pay_content,
                                    messageRes = R.string.pay_content_desc,
                                )
                            gameCell.value?.let { requestedAmount ->
                                val payableAmount = minOf(requestedAmount, player.value?.score ?: 0)
                                if (payableAmount > 0) {
                                    gameRepository.updatePlayerScore(-payableAmount)
                                    updatePlayerScore(payableAmount, cellOwnerId)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun showDialogPerType(eventType: GameTypeCell) {
        _isLoadingQuestion.value = true
        when (eventType) {
            GameTypeCell.CHANCE -> {
                val questions = chanceQuestions.value
                if (questions.isEmpty()) {
                    throw IllegalStateException("No questions available for event type: $eventType")
                }
                val randomIndex = questions.indices.random()
                val question = questions[randomIndex]
                val updatedQuestions = questions.toMutableList().apply { removeAt(randomIndex) }
                chanceQuestions.value = updatedQuestions
                _dialog.value = question
            }

            GameTypeCell.HACKER -> {
                val questions = hackerStatements.value
                check(questions.isNotEmpty()) { "No questions available for event type: $eventType" }

                val randomIndex = questions.indices.random()
                val question = questions[randomIndex]
                val updatedQuestions = questions.toMutableList().apply { removeAt(randomIndex) }
                hackerStatements.value = updatedQuestions
                _dialog.value = question
            }

            GameTypeCell.BLOCK_CONTENT -> {
                val others = players.value.filter { it.userId != player.value?.userId }
                _dialog.value =
                    others.let {
                        GameDialogData.BlockChoice(
                            titleRes = R.string.block_player_choice,
                            players = it,
                            helpTitleRes = R.string.block_content_tooltip_title,
                            helpMessageRes = R.string.block_content_tooltip_description,
                        )
                    }
            }

            GameTypeCell.BLOCK_PLAYER -> {
                val others = players.value.filter { it.userId != player.value?.userId }
                _dialog.value =
                    others.let {
                        GameDialogData.BlockChoice(
                            titleRes = R.string.block_player_choice,
                            players = it,
                            helpTitleRes = R.string.block_player_tooltip_title,
                            helpMessageRes = R.string.block_player_tooltip_description,
                        )
                    }
            }

            GameTypeCell.VPN -> {
                _dialog.value =
                    GameDialogData.Alert(
                        titleRes = R.string.get_vpn,
                        messageRes = R.string.get_vpn_desc,
                    )
            }

            GameTypeCell.BROKEN_ROUTER -> {
                _dialog.value =
                    GameDialogData.Alert(
                        titleRes = R.string.broken_router,
                        messageRes = R.string.broken_router_desc,
                    )
                skipNext.value = true
            }

            else -> {
                throw IllegalStateException("Invalid event type: $eventType")
            }
        }
        _isLoadingQuestion.value = false
    }

    private fun increasePlayerRound() {
        viewModelScope.launch {
            gameRepository.increasePlayerRound()

            if (player.value?.round == 5) {
                gameRepository.gameOver()
                return@launch
            }
            updatePlayerScore(+10)

            hasVpn.value = false
            gameRepository.removeGameEvent(
                GameEvent(
                    lobbyId = game.value!!.lobbyId,
                    lobbyCreatedAt = game.value!!.lobbyCreatedAt,
                    gameId = game.value!!.id,
                    senderUserId = player.value!!.userId,
                    eventType = GameTypeCell.VPN,
                ),
            )
        }
    }

    fun updatePlayerScore(points: Int) {
        viewModelScope.launch {
            gameRepository.updatePlayerScore(points)
        }
    }

    private suspend fun checkAndReleaseAssetAt(
        cellPosition: Int,
        ownerId: String,
    ) {
        val asset =
            assets.value.firstOrNull {
                it.cellId == cellPosition && it.ownerId == ownerId
            } ?: return

        try {
            if (asset.expiresAtRound > 1) {
                gameRepository.updateGameAsset(asset.copy(expiresAtRound = asset.expiresAtRound - 1))
                Log.d(
                    "GameViewModel",
                    "Asset decremented at cell $cellPosition by owner $ownerId, remaining=${asset.expiresAtRound - 1}",
                )
            } else {
                gameRepository.removeGameAsset(asset)
                Log.d("GameViewModel", "Asset released at cell $cellPosition by owner $ownerId")
            }
            syncBoardWithActiveAssets()
        } catch (e: Exception) {
            Log.e("GameViewModel", "Error releasing asset at cell $cellPosition: ${e.message}")
        }
    }

    private fun updatePlayerScore(
        points: Int,
        ownerId: String,
    ) {
        viewModelScope.launch {
            gameRepository.updatePlayerScore(points, ownerId)
        }
    }

    private fun confirmBlock(target: GamePlayer) {
        viewModelScope.launch {
            val eventType =
                if (_dialog.value is GameDialogData.BlockChoice &&
                    (_dialog.value as GameDialogData.BlockChoice).helpMessageRes != null
                ) {
                    GameTypeCell.BLOCK_CONTENT
                } else {
                    GameTypeCell.BLOCK_PLAYER
                }

            gameRepository.addGameEvent(
                GameEvent(
                    lobbyId = game.value!!.lobbyId,
                    lobbyCreatedAt = game.value!!.lobbyCreatedAt,
                    gameId = game.value!!.id,
                    senderUserId = player.value!!.userId,
                    recipientUserId = target.userId,
                    eventType = eventType,
                ),
            )
            if (eventType == GameTypeCell.BLOCK_CONTENT) {
                playersBlocked.value += target
            }
            endTurn()
        }
    }

    fun onDialogOptionSelected(idx: Int) {
        viewModelScope.launch {
            when (val dlg = _dialog.value) {
                is GameDialogData.MakeContentChoice -> {
                    val selectedPublicationOption = contentPublicationOptions.getOrNull(idx)
                    if (selectedPublicationOption == null) {
                        onResultDismiss()
                        return@launch
                    }

                    if (!spendCurrentPlayerPoints(selectedPublicationOption.cost)) {
                        _actionsPermitted.value = listOf(passTurnAction)
                        return@launch
                    }

                    if ((player.value?.score ?: 0) <= 0) {
                        onResultDismiss()
                        return@launch
                    }

                    val currentPlayer = player.value ?: return@launch
                    val currentGame = game.value ?: return@launch
                    cells.value =
                        cells.value.toMutableList().apply {
                            val position =
                                getAssetPositionFromPerimeterPosition(currentPlayer.cellPosition)
                            if (position != null) {
                                this[position] =
                                    GameCell(
                                        currentPlayer.cellPosition.toString(),
                                        GameTypeCell.OCCUPIED,
                                        "Occupied",
                                    )
                                gameRepository.addGameAsset(
                                    GameAsset(
                                        lobbyId = currentGame.lobbyId,
                                        lobbyCreatedAt = currentGame.lobbyCreatedAt,
                                        gameId = currentGame.id,
                                        cellId = currentPlayer.cellPosition,
                                        ownerId = currentPlayer.userId,
                                        placedAtRound = currentPlayer.round,
                                        expiresAtRound = selectedPublicationOption.durationTurns,
                                    ),
                                )
                                syncBoardWithActiveAssets()
                            }
                        }
                    _actionsPermitted.value = listOf(passTurnAction)
                    onResultDismiss()
                }

                is GameDialogData.SubscribeChoice -> {
                    if (idx != 0) {
                        onResultDismiss()
                        return@launch
                    }

                    if (!spendCurrentPlayerPoints(dlg.cost)) {
                        _actionsPermitted.value = listOf(passTurnAction)
                        return@launch
                    }

                    if ((player.value?.score ?: 0) <= 0) {
                        onResultDismiss()
                        return@launch
                    }

                    subscriptions.value += player.value?.let { PERIMETER_CELLS[it.cellPosition]?.type }!!
                    _actionsPermitted.value =
                        listOf(
                            passTurnAction,
                        )
                    onResultDismiss()
                }

                is GameDialogData.BlockChoice -> {
                    if (idx >= 0 && idx < dlg.players.size) {
                        val target = dlg.players[idx]
                        val actualTarget = players.value.firstOrNull { it.userId == target.userId }
                        if (actualTarget != null) {
                            confirmBlock(actualTarget)
                        }
                    }
                    onResultDismiss()
                }

                is GameDialogData.HackerStatement -> {
                    if (dlg.points > 0) {
                        updatePlayerScore(-dlg.points)
                    } else {
                        updatePlayerScore(dlg.points)
                    }
                    _dialog.value = null
                }

                is GameDialogData.ChanceQuestion -> {
                    val correct = (idx == dlg.correctIndex)
                    val delta = if (correct) dlg.points else -dlg.points
                    updatePlayerScore(delta)
                    val resultTitle =
                        if (correct) R.string.correct_answer else R.string.wrong_answer
                    val resultMessage =
                        if (correct) {
                            R.string.points_earned_message
                        } else {
                            R.string.points_lost_message
                        }

                    _dialog.value =
                        GameDialogData.QuestionResult(
                            titleRes = resultTitle,
                            messageRes = resultMessage,
                            messageArgs = listOf(abs(delta).toString()),
                            optionsRes = dlg.optionsRes,
                            correctIndex = dlg.correctIndex,
                            selectedIndex = idx,
                        )
                }

                is GameDialogData.Alert -> {
                    onResultDismiss()
                }

                else -> onResultDismiss()
            }
        }
    }

    fun onResultDismiss() {
        _dialog.value = null
    }

    fun endTurn() {
        _isActionInProgress.value = true

        _actionsPermitted.value = listOf(waitTurnAction)
        _diceRoll.value = null
        nextTurn()

        _isActionInProgress.value = false
    }
}
