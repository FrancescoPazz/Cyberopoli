package com.unibo.cyberopoli.testing

import com.unibo.cyberopoli.data.models.game.Game
import com.unibo.cyberopoli.data.models.game.GameAsset
import com.unibo.cyberopoli.data.models.game.GameDialogData
import com.unibo.cyberopoli.data.models.game.GameEvent
import com.unibo.cyberopoli.data.models.game.GameHistory
import com.unibo.cyberopoli.data.models.game.GamePlayer
import com.unibo.cyberopoli.data.models.lobby.Lobby
import com.unibo.cyberopoli.data.models.lobby.LobbyMember
import com.unibo.cyberopoli.data.repositories.game.IGameRepository
import kotlinx.coroutines.flow.MutableStateFlow

/** In-memory game backend: keeps the current player in sync with the players list, like Supabase realtime does. */
class FakeGameRepository : IGameRepository {
    override val currentGame = MutableStateFlow<Game?>(null)
    override val currentPlayer = MutableStateFlow<GamePlayer?>(null)
    override val currentPlayers = MutableStateFlow<List<GamePlayer>>(emptyList())
    override val currentGameEvents = MutableStateFlow<List<GameEvent>>(emptyList())
    override val currentGameAssets = MutableStateFlow<List<GameAsset>>(emptyList())

    val positions = mutableListOf<Int>()
    val turnsGiven = mutableListOf<String>()
    var gameOverCalls = 0
    var savedProgress = 0
    var onSaveProgress: () -> Unit = {}
    var clearedData = 0
    var history: () -> List<GameHistory> = { emptyList() }

    fun start(
        me: GamePlayer,
        vararg others: GamePlayer,
        turn: String = me.userId,
    ) {
        currentPlayers.value = listOf(me, *others)
        currentPlayer.value = me
        currentGame.value = game(turn)
    }

    private fun updateMe(change: (GamePlayer) -> GamePlayer) {
        val updated = change(currentPlayer.value!!)
        currentPlayer.value = updated
        currentPlayers.value = currentPlayers.value.map { if (it.userId == updated.userId) updated else it }
    }

    override suspend fun generateDigitalWellBeingStatements() = emptyList<GameDialogData.HackerStatement>()

    override suspend fun createOrGetGame(
        passedLobby: Lobby,
        lobbyMembers: List<LobbyMember>,
    ) = Unit

    override suspend fun joinGame() = currentPlayer.value

    override suspend fun increasePlayerRound() = updateMe { it.copy(round = it.round + 1) }

    override suspend fun updatePlayerScore(value: Int) = updateMe { it.copy(score = it.score + value) }

    override suspend fun updatePlayerScore(
        value: Int,
        ownerId: String,
    ) {
        currentPlayers.value = currentPlayers.value.map { if (it.userId == ownerId) it.copy(score = it.score + value) else it }
        if (currentPlayer.value?.userId == ownerId) updatePlayerScore(value)
    }

    override suspend fun updatePlayerPosition(pos: Int) {
        positions += pos
        updateMe { it.copy(cellPosition = pos) }
    }

    override suspend fun getGamePlayers() = currentPlayers.value

    override suspend fun setNextTurn(nextTurnPlayer: String) {
        turnsGiven += nextTurnPlayer
        currentGame.value = currentGame.value?.copy(turn = nextTurnPlayer)
    }

    /** When set, saving an event fails with it, like a request the database refuses. */
    var eventFailure: Exception? = null

    override suspend fun addGameEvent(event: GameEvent): GameEvent {
        eventFailure?.let { throw it }
        currentGameEvents.value += event
        return event
    }

    override suspend fun removeGameEvent(event: GameEvent) {
        currentGameEvents.value -= event
    }

    override suspend fun getGameEvents() = currentGameEvents.value

    override suspend fun addGameAsset(gameAsset: GameAsset): GameAsset {
        currentGameAssets.value += gameAsset
        return gameAsset
    }

    override suspend fun updateGameAsset(gameAsset: GameAsset): GameAsset {
        currentGameAssets.value = currentGameAssets.value.map { if (it.cellId == gameAsset.cellId) gameAsset else it }
        return gameAsset
    }

    override suspend fun removeGameAsset(gameAsset: GameAsset) {
        currentGameAssets.value -= gameAsset
    }

    override suspend fun getGameAssets() = currentGameAssets.value

    override suspend fun getGamesHistory() = history()

    override suspend fun gameOver() {
        gameOverCalls++
    }

    override suspend fun saveUserProgress() {
        onSaveProgress()
        savedProgress++
    }

    override suspend fun clearGameData() {
        clearedData++
    }
}
