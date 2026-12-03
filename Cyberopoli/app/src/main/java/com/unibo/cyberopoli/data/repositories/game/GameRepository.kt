package com.unibo.cyberopoli.data.repositories.game

import android.util.Log
import com.unibo.cyberopoli.data.models.auth.User
import com.unibo.cyberopoli.data.models.game.Game
import com.unibo.cyberopoli.data.models.game.GameAsset
import com.unibo.cyberopoli.data.models.game.GameDialogData
import com.unibo.cyberopoli.data.models.game.GameEvent
import com.unibo.cyberopoli.data.models.game.GameHistory
import com.unibo.cyberopoli.data.models.game.GamePlayer
import com.unibo.cyberopoli.data.models.game.GamePlayerRaw
import com.unibo.cyberopoli.data.models.lobby.Lobby
import com.unibo.cyberopoli.data.models.lobby.LobbyMember
import com.unibo.cyberopoli.data.models.lobby.LobbyStatus
import com.unibo.cyberopoli.data.repositories.auth.USERS_TABLE
import com.unibo.cyberopoli.data.repositories.lobby.LOBBY_TABLE
import com.unibo.cyberopoli.data.services.LLMService
import com.unibo.cyberopoli.util.UsageStatsHelper
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.annotations.SupabaseExperimental
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.realtime.selectAsFlow
import io.github.jan.supabase.realtime.selectSingleValueAsFlow
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.util.Locale
import java.util.UUID
import com.unibo.cyberopoli.data.repositories.game.IGameRepository as DomainGameRepository

const val GAME_TABLE = "games"
const val GAME_EVENTS_TABLE = "game_events"
const val GAME_ASSETS_TABLE = "game_assets"
const val GAME_PLAYERS_TABLE = "game_players"

class GameRepository(
    private val supabase: SupabaseClient,
    private val llmService: LLMService,
    private val usageStatsHelper: UsageStatsHelper,
) : DomainGameRepository {
    private val lobbyState = MutableStateFlow<Lobby?>(null)

    private val _currentGame = MutableStateFlow<Game?>(null)
    override val currentGame: StateFlow<Game?> = _currentGame

    private val _currentPlayer = MutableStateFlow<GamePlayer?>(null)
    override val currentPlayer: StateFlow<GamePlayer?> = _currentPlayer

    private val _currentPlayers = MutableStateFlow<List<GamePlayer>>(emptyList())
    override val currentPlayers: StateFlow<List<GamePlayer>> = _currentPlayers

    private val _currentGameEvents = MutableStateFlow<List<GameEvent>>(emptyList())
    override val currentGameEvents: StateFlow<List<GameEvent>> = _currentGameEvents

    private val _currentGameAssets = MutableStateFlow<List<GameAsset>>(emptyList())
    override val currentGameAssets: StateFlow<List<GameAsset>> = _currentGameAssets

    private val userCache = mutableMapOf<String, User>()

    companion object {
        private val jsonParser = Json { ignoreUnknownKeys = true }
    }

    override suspend fun generateDigitalWellBeingStatements(): List<GameDialogData.HackerStatement> {
        if (!usageStatsHelper.hasUsageStatsPermission()) {
            Log.d("GameRepository", "Usage stats permission not granted, skipping LLM call")
            return emptyList()
        }
        val topApps =
            usageStatsHelper.getTopUsedApps().joinToString("; ") { "${it.first}:${it.second} h" }
        val totalSec = usageStatsHelper.getWeeklyUsageTime()
        val sessionStats = usageStatsHelper.getSessionStats()
        val sessionCount = sessionStats.sessionCount
        val avgSessionSec = sessionStats.averageSessionDuration / 1000
        val unlockCount = sessionStats.unlockCount
        val dataJson =
            """
            {
              "topApps": "$topApps",
              "totalUsageSec": $totalSec,
              "sessionCount": $sessionCount,
              "averageSessionSec": $avgSessionSec,
              "unlockCount": $unlockCount,
            }
            """.trimIndent()
        Log.d("TEST", "Data JSON: $dataJson")

        val currentLanguage =
            if (Locale.getDefault().language == "it") {
                "ITALIANO"
            } else {
                "INGLESE"
            }
        val systemPrompt = """
            LINGUA OBBLIGATORIA: $currentLanguage. Scrivi TUTTO in $currentLanguage. NON usare altre lingue.
            
            Genera 5 imprevisti di gioco basandoti su questi dati utente:
            $dataJson
            
            REGOLE IMPORTANTI:
            
            1. Scrivi titleRes e contentRes ESCLUSIVAMENTE in $currentLanguage.
            2. Ogni imprevisto deve essere NEGATIVO: penalizza il giocatore per l'uso eccessivo del telefono o di certe app.
            3. I punti devono essere SEMPRE VALORI POSITIVI.
            4. Ogni evento deve riferirsi almeno a uno dei seguenti dati: topApps, totalUsageSec, sessionCount, averageSessionSec, unlockCount.
            5. Gli eventi devono essere vari, creativi e nello stile delle carte "Imprevisti" del Monopoly in chiave informatica.
            6. Rispondi SOLO con JSON valido, array di 5 oggetti con questa struttura:
            [
              {
                "titleRes": "titolo breve in $currentLanguage",
                "contentRes": "descrizione in $currentLanguage basata sui dati utente",
                "points": numero_intero_positivo
              }
            ]
            
            NON aggiungere testo extra, spiegazioni o markdown. TUTTO il testo deve essere in $currentLanguage.
            """

        val raw =
            try {
                llmService.generate(
                    model = "cyberopoli_model",
                    prompt = systemPrompt,
                    stream = false,
                )
            } catch (e: Exception) {
                Log.e("GameRepository", "LLM request failed: ${e.message}")
                return emptyList()
            }

        val cleaned =
            raw
                .trim()
                .removePrefix("```json")
                .removeSuffix("```")
                .trim()

        @Serializable
        data class LLMHackerPayload(
            val titleRes: String,
            val contentRes: String,
            val points: Int,
        )

        val payloads: List<LLMHackerPayload> =
            try {
                jsonParser.decodeFromString(cleaned)
            } catch (e: Exception) {
                Log.e("TEST", "Failed to decode questions JSON: ${e.message}")
                emptyList()
            }

        Log.d("TEST", "Decoded $payloads")

        return payloads.map {
            GameDialogData.HackerStatement(
                titleString = it.titleRes,
                contentString = it.contentRes,
                points = it.points,
            )
        }
    }

    override suspend fun createOrGetGame(
        passedLobby: Lobby,
        lobbyMembers: List<LobbyMember>,
    ) {
        val lobbyId = passedLobby.id
        val newGame =
            Game(
                lobbyId = lobbyId,
                lobbyCreatedAt = passedLobby.createdAt,
                id = UUID.randomUUID().toString(),
                turn = lobbyMembers[0].userId,
            )
        try {
            var currentGame =
                supabase
                    .from(GAME_TABLE)
                    .select {
                        filter {
                            and {
                                eq("lobby_id", lobbyId)
                                eq("lobby_created_at", passedLobby.createdAt)
                            }
                        }
                    }.decodeSingleOrNull<Game>()

            if (currentGame == null) {
                currentGame =
                    supabase
                        .from(GAME_TABLE)
                        .insert(newGame) {
                            select()
                        }.decodeSingle<Game>()

                supabase
                    .from(LOBBY_TABLE)
                    .update(mapOf("status" to LobbyStatus.IN_PROGRESS.value)) {
                        filter {
                            and {
                                eq("id", lobbyId)
                                eq("created_at", passedLobby.createdAt)
                            }
                        }
                    }
            }
            val currentLobby =
                supabase
                    .from(LOBBY_TABLE)
                    .select {
                        filter {
                            and {
                                eq("id", lobbyId)
                                eq("created_at", passedLobby.createdAt)
                            }
                        }
                    }.decodeSingleOrNull<Lobby>()

            lobbyState.value = currentLobby
            _currentGame.value = currentGame

            observeGame()
            observeGamePlayers()
            observeGameEvents()
            observeGameAssets()
        } catch (e: Exception) {
            throw e
        }
    }

    @OptIn(SupabaseExperimental::class)
    private fun observeGame() {
        val gameFlow: Flow<Game?> =
            supabase.from(GAME_TABLE).selectSingleValueAsFlow(Game::id) {
                eq("lobby_id", _currentGame.value!!.lobbyId)
                eq("lobby_created_at", _currentGame.value!!.lobbyCreatedAt)
                eq("id", _currentGame.value!!.id)
            }
        MainScope().launch {
            gameFlow.collect { rawGame ->
                if (rawGame != null) {
                    _currentGame.value = rawGame
                } else {
                    _currentGame.value = null
                }
            }
        }
    }

    @OptIn(SupabaseExperimental::class)
    private fun observeGamePlayers() {
        val gameId = _currentGame.value!!.id
        val gamePlayersFlow: Flow<List<GamePlayer>> =
            supabase.from(GAME_PLAYERS_TABLE).selectAsFlow(
                primaryKey = GamePlayer::userId,
                filter = { eq("game_id", gameId) },
            )
        MainScope().launch {
            var lastValid: List<GamePlayer> = emptyList()

            gamePlayersFlow.collect { rawPlayers ->

                if (rawPlayers.isNotEmpty()) {
                    lastValid = rawPlayers
                }

                val allIds = lastValid.map { it.userId }.distinct()
                val missingIds = allIds.filterNot { userCache.containsKey(it) }
                if (missingIds.isNotEmpty()) {
                    val fetchedUsers: List<User> =
                        supabase
                            .from("users")
                            .select {
                                filter { isIn("id", missingIds) }
                            }.decodeList<User>()

                    fetchedUsers.forEach { user ->
                        userCache[user.id] = user
                    }
                }

                val players =
                    rawPlayers.map { r ->
                        GamePlayer(
                            lobbyId = r.lobbyId,
                            lobbyCreatedAt = r.lobbyCreatedAt,
                            gameId = r.gameId,
                            userId = r.userId,
                            score = r.score,
                            cellPosition = r.cellPosition,
                            round = r.round,
                            winner = r.winner,
                            user = userCache[r.userId]!!,
                        )
                    }
                _currentPlayers.value = players
                _currentPlayer.value?.userId?.let { currentUserId ->
                    players.firstOrNull { it.userId == currentUserId }?.let { currentPlayer ->
                        _currentPlayer.value = currentPlayer
                    }
                }
            }
        }
    }

    @OptIn(SupabaseExperimental::class)
    private fun observeGameEvents() {
        val gameId = _currentGame.value!!.id
        val gameEventsFlow: Flow<List<GameEvent>> =
            supabase.from(GAME_EVENTS_TABLE).selectAsFlow(
                primaryKey = GameEvent::eventType,
                filter = { eq("game_id", gameId) },
            )
        MainScope().launch {
            gameEventsFlow.collect { rawEvents ->
                if (rawEvents.isNotEmpty()) {
                    val events =
                        rawEvents.map { r ->
                            GameEvent(
                                lobbyId = r.lobbyId,
                                lobbyCreatedAt = r.lobbyCreatedAt,
                                gameId = r.gameId,
                                senderUserId = r.senderUserId,
                                recipientUserId = r.recipientUserId,
                                eventType = r.eventType,
                                value = r.value,
                                createdAt = r.createdAt,
                            )
                        }
                    _currentGameEvents.value = events
                }
            }
        }
    }

    @OptIn(SupabaseExperimental::class)
    private fun observeGameAssets() {
        val gameId = _currentGame.value!!.id
        val gameAssetsFlow: Flow<List<GameAsset>> =
            supabase.from(GAME_ASSETS_TABLE).selectAsFlow(
                primaryKey = GameAsset::cellId,
                filter = { eq("game_id", gameId) },
            )
        MainScope().launch {
            gameAssetsFlow.collect { rawAssets ->
                val assets =
                    rawAssets.map { r ->
                        GameAsset(
                            lobbyId = r.lobbyId,
                            lobbyCreatedAt = r.lobbyCreatedAt,
                            gameId = r.gameId,
                            cellId = r.cellId,
                            ownerId = r.ownerId,
                            placedAtRound = r.placedAtRound,
                            expiresAtRound = r.expiresAtRound,
                        )
                    }
                _currentGameAssets.value = assets
            }
        }
    }

    private fun calculateInitialScore(weeklyUsageHours: Double): Int {
        val baseScore = 60
        val reduction = (weeklyUsageHours / 2.0).toInt()
        return (baseScore - reduction).coerceIn(40, 60)
    }

    override suspend fun joinGame(): GamePlayer? {
        if (_currentGame.value == null) return null
        val session = supabase.auth.currentSessionOrNull() ?: return null

        val userId = session.user?.id
        try {
            val existingPlayer =
                supabase
                    .from(GAME_PLAYERS_TABLE)
                    .select {
                        filter {
                            and {
                                eq("lobby_id", _currentGame.value!!.lobbyId)
                                eq("lobby_created_at", _currentGame.value!!.lobbyCreatedAt)
                                eq("game_id", _currentGame.value!!.id)
                                eq("user_id", userId!!)
                            }
                        }
                    }.decodeSingleOrNull<GamePlayer>()

            if (existingPlayer != null) {
                val player =
                    GamePlayer(
                        lobbyId = existingPlayer.lobbyId,
                        lobbyCreatedAt = existingPlayer.lobbyCreatedAt,
                        gameId = existingPlayer.gameId,
                        userId = existingPlayer.userId,
                        score = existingPlayer.score,
                        cellPosition = existingPlayer.cellPosition,
                        round = existingPlayer.round,
                        winner = existingPlayer.winner,
                        user = existingPlayer.user,
                    )
                _currentPlayer.value = player
                return player
            }

            val weeklyUsage = usageStatsHelper.getWeeklyUsageTime()
            val initialScore = calculateInitialScore(weeklyUsage)

            val toInsert =
                GamePlayer(
                    lobbyId = _currentGame.value!!.lobbyId,
                    lobbyCreatedAt = _currentGame.value!!.lobbyCreatedAt,
                    gameId = _currentGame.value!!.id,
                    userId = userId!!,
                    score = initialScore,
                    cellPosition = 8,
                    round = 1,
                    winner = false,
                )
            val raw: GamePlayerRaw =
                supabase
                    .from(GAME_PLAYERS_TABLE)
                    .insert(toInsert) {
                        select(
                            Columns.raw(
                                """
                                *,
                                users (
                                  *
                                )
                                """.trimIndent(),
                            ),
                        )
                    }.decodeSingle()
            val created =
                GamePlayer(
                    lobbyId = raw.lobbyId,
                    lobbyCreatedAt = raw.lobbyCreatedAt,
                    gameId = raw.gameId,
                    userId = raw.userId,
                    score = raw.score,
                    cellPosition = raw.cellPosition,
                    round = raw.round,
                    winner = raw.winner,
                    user = raw.user,
                )
            _currentPlayer.value = created
            return created
        } catch (e: Exception) {
            throw e
        }
    }

    override suspend fun increasePlayerRound() {
        if (_currentPlayer.value == null) throw Exception("No player found")
        try {
            val updatedPlayer =
                _currentPlayer.value!!.copy(
                    round = _currentPlayer.value!!.round + 1,
                )
            Log.d("TESTEA", "Updating player: $updatedPlayer")
            supabase.from(GAME_PLAYERS_TABLE).update(updatedPlayer) {
                filter {
                    and {
                        eq("lobby_id", _currentGame.value!!.lobbyId)
                        eq("lobby_created_at", _currentGame.value!!.lobbyCreatedAt)
                        eq("game_id", _currentGame.value!!.id)
                        eq("user_id", updatedPlayer.userId)
                    }
                }
            }
            _currentPlayer.value = updatedPlayer
        } catch (
            e: Exception,
        ) {
            throw e
        }
    }

    override suspend fun updatePlayerScore(value: Int) {
        updatePlayerScore(value, _currentPlayer.value!!.userId)
    }

    override suspend fun updatePlayerScore(
        value: Int,
        ownerId: String,
    ) {
        if (_currentGame.value == null) throw Exception("No game found")
        if (_currentPlayer.value == null) throw Exception("No player found")

        try {
            val targetPlayer =
                if (_currentPlayer.value!!.userId == ownerId) {
                    _currentPlayer.value!!
                } else {
                    _currentPlayers.value.firstOrNull { it.userId == ownerId }
                        ?: supabase
                            .from(GAME_PLAYERS_TABLE)
                            .select {
                                filter {
                                    and {
                                        eq("lobby_id", _currentGame.value!!.lobbyId)
                                        eq("lobby_created_at", _currentGame.value!!.lobbyCreatedAt)
                                        eq("game_id", _currentGame.value!!.id)
                                        eq("user_id", ownerId)
                                    }
                                }
                            }.decodeSingleOrNull<GamePlayer>()
                        ?: throw Exception("Player not found: $ownerId")
                }

            val updatedPlayer =
                targetPlayer.copy(
                    score = maxOf(0, targetPlayer.score + value),
                )
            supabase.from(GAME_PLAYERS_TABLE).update(updatedPlayer) {
                filter {
                    and {
                        eq("lobby_id", _currentGame.value!!.lobbyId)
                        eq("lobby_created_at", _currentGame.value!!.lobbyCreatedAt)
                        eq("game_id", _currentGame.value!!.id)
                        eq("user_id", ownerId)
                    }
                }
            }

            if (_currentPlayer.value?.userId == ownerId) {
                _currentPlayer.value = updatedPlayer
            }
            _currentPlayers.value =
                _currentPlayers.value.map { player ->
                    if (player.userId == ownerId) player.copy(score = updatedPlayer.score) else player
                }

            if (updatedPlayer.score <= 0) {
                gameOver()
            }
        } catch (e: Exception) {
            throw e
        }
    }

    override suspend fun updatePlayerPosition(pos: Int) {
        if (_currentGame.value == null) throw Exception("No game found")
        if (_currentPlayer.value == null) throw Exception("No player found")

        try {
            val updatedPlayer =
                _currentPlayer.value!!.copy(
                    cellPosition = pos,
                )
            supabase.from(GAME_PLAYERS_TABLE).update(updatedPlayer) {
                filter {
                    and {
                        eq("lobby_id", _currentGame.value!!.lobbyId)
                        eq("lobby_created_at", _currentGame.value!!.lobbyCreatedAt)
                        eq("game_id", _currentGame.value!!.id)
                        eq("user_id", updatedPlayer.userId)
                    }
                }
            }

            _currentPlayer.value = updatedPlayer
        } catch (e: Exception) {
            throw e
        }
    }

    override suspend fun getGamePlayers(): List<GamePlayer> {
        if (_currentGame.value == null) throw Exception("No game found")

        try {
            val raw: List<GamePlayerRaw> =
                supabase
                    .from(GAME_PLAYERS_TABLE)
                    .select(
                        Columns.raw(
                            """
                            *,
                            users (
                              id,
                              username,
                              name,
                              surname,
                              avatar_url
                            )
                            """.trimIndent(),
                        ),
                    ) {
                        filter {
                            and {
                                eq("lobby_id", _currentGame.value!!.lobbyId)
                                eq("lobby_created_at", _currentGame.value!!.lobbyCreatedAt)
                                eq("game_id", _currentGame.value!!.id)
                            }
                        }
                    }.decodeList()
            val gamePlayers =
                raw.map { r ->
                    val u = r.user
                    GamePlayer(
                        lobbyId = r.lobbyId,
                        lobbyCreatedAt = r.lobbyCreatedAt,
                        gameId = r.gameId,
                        userId = r.userId,
                        score = r.score,
                        cellPosition = r.cellPosition,
                        round = r.round,
                        winner = r.winner,
                        user = u,
                    )
                }

            _currentPlayers.value = gamePlayers

            return gamePlayers
        } catch (e: Exception) {
            return emptyList()
        }
    }

    override suspend fun setNextTurn(nextTurnPlayer: String) {
        if (_currentGame.value == null) throw Exception("No game found")

        try {
            val updatedGame = _currentGame.value!!.copy(turn = nextTurnPlayer)
            supabase.from(GAME_TABLE).update(updatedGame) {
                filter {
                    and {
                        eq("lobby_id", _currentGame.value!!.lobbyId)
                        eq("lobby_created_at", _currentGame.value!!.lobbyCreatedAt)
                        eq("id", _currentGame.value!!.id)
                    }
                }
            }

            _currentGame.value = updatedGame
        } catch (e: Exception) {
            throw e
        }
    }

    override suspend fun addGameEvent(event: GameEvent): GameEvent {
        try {
            val inserted: GameEvent =
                supabase
                    .from(GAME_EVENTS_TABLE)
                    .insert(event) {
                        select(
                            Columns.raw(
                                """
                                *,
                                users(
                                  id,
                                  username,
                                  name,
                                  surname,
                                  avatar_url
                                )
                                """.trimIndent(),
                            ),
                        )
                    }.decodeSingle()
            return inserted
        } catch (e: Exception) {
            throw e
        }
    }

    override suspend fun removeGameEvent(event: GameEvent) {
        try {
            supabase.from(GAME_EVENTS_TABLE).delete {
                filter {
                    and {
                        eq("lobby_id", event.lobbyId)
                        eq("lobby_created_at", event.lobbyCreatedAt)
                        eq("game_id", event.gameId)
                        eq("sender_user_id", event.senderUserId)
                        eq("event_type", event.eventType)
                    }
                }
            }
        } catch (e: Exception) {
            throw e
        }
    }

    override suspend fun getGameEvents(): List<GameEvent> {
        if (_currentGame.value == null) throw Exception("No game found")

        try {
            val raw: List<GameEvent> =
                supabase
                    .from(GAME_EVENTS_TABLE)
                    .select(
                        Columns.raw(
                            """
                            lobby_id,
                            game_id,
                            sender_user_id,
                            recipient_user_id,
                            event_type,
                            created_at,
                            value,
                            users(
                              id,
                              username,
                              name,
                              surname,
                              avatar_url
                            )
                            """.trimIndent(),
                        ),
                    ) {
                        filter {
                            and {
                                eq("lobby_id", _currentGame.value!!.lobbyId)
                                eq("lobby_created_at", _currentGame.value!!.lobbyCreatedAt)
                                eq("game_id", _currentGame.value!!.id)
                            }
                        }
                    }.decodeList()
            return raw
        } catch (e: Exception) {
            return emptyList()
        }
    }

    override suspend fun addGameAsset(gameAsset: GameAsset): GameAsset {
        try {
            val inserted: GameAsset =
                supabase
                    .from(GAME_ASSETS_TABLE)
                    .insert(gameAsset) {
                        select()
                    }.decodeSingle()
            _currentGameAssets.value = _currentGameAssets.value + inserted
            return inserted
        } catch (e: Exception) {
            throw e
        }
    }

    override suspend fun updateGameAsset(gameAsset: GameAsset): GameAsset {
        try {
            val updated: GameAsset =
                supabase
                    .from(GAME_ASSETS_TABLE)
                    .update(gameAsset) {
                        filter {
                            and {
                                eq("lobby_id", gameAsset.lobbyId)
                                eq("lobby_created_at", gameAsset.lobbyCreatedAt)
                                eq("game_id", gameAsset.gameId)
                                eq("cell_id", gameAsset.cellId)
                                eq("owner_id", gameAsset.ownerId)
                            }
                        }
                        select()
                    }.decodeSingle()
            _currentGameAssets.value =
                _currentGameAssets.value.map { asset ->
                    if (asset.lobbyId == updated.lobbyId &&
                        asset.lobbyCreatedAt == updated.lobbyCreatedAt &&
                        asset.gameId == updated.gameId &&
                        asset.cellId == updated.cellId &&
                        asset.ownerId == updated.ownerId
                    ) {
                        updated
                    } else {
                        asset
                    }
                }
            return updated
        } catch (e: Exception) {
            throw e
        }
    }

    override suspend fun removeGameAsset(gameAsset: GameAsset) {
        try {
            supabase.from(GAME_ASSETS_TABLE).delete {
                filter {
                    and {
                        eq("lobby_id", gameAsset.lobbyId)
                        eq("lobby_created_at", gameAsset.lobbyCreatedAt)
                        eq("game_id", gameAsset.gameId)
                        eq("cell_id", gameAsset.cellId)
                    }
                }
            }
            _currentGameAssets.value =
                _currentGameAssets.value.filterNot { asset ->
                    asset.lobbyId == gameAsset.lobbyId &&
                        asset.lobbyCreatedAt == gameAsset.lobbyCreatedAt &&
                        asset.gameId == gameAsset.gameId &&
                        asset.cellId == gameAsset.cellId &&
                        asset.ownerId == gameAsset.ownerId
                }
        } catch (e: Exception) {
            throw e
        }
    }

    override suspend fun getGameAssets(): List<GameAsset> {
        if (_currentGame.value == null) throw Exception("No game found")

        try {
            val raw: List<GameAsset> =
                supabase
                    .from(GAME_ASSETS_TABLE)
                    .select {
                        filter {
                            and {
                                eq("lobby_id", _currentGame.value!!.lobbyId)
                                eq("lobby_created_at", _currentGame.value!!.lobbyCreatedAt)
                                eq("game_id", _currentGame.value!!.id)
                            }
                        }
                    }.decodeList()
            return raw
        } catch (e: Exception) {
            return emptyList()
        }
    }

    override suspend fun getGamesHistory(): List<GameHistory> {
        try {
            val userId =
                supabase.auth
                    .currentSessionOrNull()
                    ?.user
                    ?.id ?: throw Exception("No user found")

            val historyItems: List<GameHistory> =
                supabase
                    .from("v_games_history")
                    .select {
                        filter {
                            eq("user_id", userId)
                        }
                        order("lobby_created_at", Order.ASCENDING)
                    }.decodeList<GameHistory>()

            return historyItems
        } catch (e: Exception) {
            return emptyList()
        }
    }

    override suspend fun gameOver() {
        try {
            val game = _currentGame.value ?: return

            supabase.from(LOBBY_TABLE).update(mapOf("status" to LobbyStatus.FINISHED.value)) {
                filter {
                    and {
                        eq("id", game.lobbyId)
                        eq("created_at", game.lobbyCreatedAt)
                    }
                }
            }

            clearGameData()
        } catch (e: Exception) {
            throw e
        }
    }

    override suspend fun saveUserProgress() {
        val player =
            _currentPlayer.value ?: run {
                Log.w("GameRepository", "saveUserProgress: no player in state, skipping")
                return
            }

        try {
            Log.d("GameRepository", "Saving user progress for player: ${player.userId}")

            val user =
                player.user
                    ?: _currentPlayers.value.find { it.userId == player.userId }?.user
                    ?: supabase
                        .from(USERS_TABLE)
                        .select {
                            filter { eq("id", player.userId) }
                        }.decodeSingleOrNull<User>()
                    ?: run {
                        Log.e("GameRepository", "saveUserProgress: user not found anywhere, skipping")
                        return
                    }

            val winner = _currentPlayers.value.maxByOrNull { it.score }

            val updatedUser =
                user.copy(
                    totalScore = user.totalScore + player.score,
                    totalGames = user.totalGames + 1,
                    totalWins = if (winner?.userId == user.id) user.totalWins + 1 else user.totalWins,
                )
            supabase.from(USERS_TABLE).update(updatedUser) {
                filter { eq("id", user.id) }
            }
        } catch (e: Exception) {
            Log.e("GameRepository", "Error saving user progress: ${e.message}")
            throw e
        }
    }

    override suspend fun clearGameData() {
        try {
            val game = _currentGame.value ?: return
            val player = _currentPlayer.value ?: return
            val winner = _currentPlayers.value.maxByOrNull { it.score } ?: return

            val updatedPlayer =
                supabase
                    .from(GAME_PLAYERS_TABLE)
                    .update(mapOf("winner" to (winner.userId == player.userId))) {
                        filter {
                            eq("lobby_id", game.lobbyId)
                            eq("game_id", game.id)
                            eq("user_id", player.userId)
                        }
                        select()
                    }.decodeSingleOrNull<GamePlayer>()

            _currentPlayer.value = updatedPlayer

            lobbyState.value = null
            _currentGame.value = null
            _currentPlayers.value = emptyList()
            _currentGameEvents.value = emptyList()
            _currentGameAssets.value = emptyList()
        } catch (e: Exception) {
            Log.e("GameRepository", "Error clearing game data: ${e.message}")
            throw e
        }
    }
}
