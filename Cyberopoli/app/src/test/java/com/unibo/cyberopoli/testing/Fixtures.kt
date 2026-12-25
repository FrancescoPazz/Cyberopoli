package com.unibo.cyberopoli.testing

import com.unibo.cyberopoli.data.models.auth.User
import com.unibo.cyberopoli.data.models.game.Game
import com.unibo.cyberopoli.data.models.game.GamePlayer
import com.unibo.cyberopoli.data.models.lobby.Lobby
import com.unibo.cyberopoli.data.models.lobby.LobbyMember
import com.unibo.cyberopoli.data.models.lobby.LobbyStatus

const val LOBBY_ID = "lobby-1"
const val CREATED_AT = "2026-12-03T10:00:00"
const val GAME_ID = "game-1"
const val GUEST_ID = "8f2b1c4e-0000-4000-8000-000000000001"

/** What Supabase answers when a guest signs in. */
val guestSession =
    """
    {"access_token":"token","token_type":"bearer","expires_in":3600,"refresh_token":"refresh",
     "user":{"id":"$GUEST_ID","aud":"authenticated","role":"authenticated",
             "is_anonymous":true,"app_metadata":{},"user_metadata":{"name":"Ada"},
             "created_at":"2026-12-04T10:00:00Z","updated_at":"2026-12-04T10:00:00Z"}}
    """.trimIndent()

fun user(id: String) = User(id = id, username = id)

fun lobby(
    hostId: String = "me",
    status: LobbyStatus = LobbyStatus.IN_PROGRESS,
) = Lobby(id = LOBBY_ID, hostId = hostId, status = status.value, createdAt = CREATED_AT)

fun member(
    userId: String,
    isReady: Boolean = false,
) = LobbyMember(lobbyId = LOBBY_ID, lobbyCreatedAt = CREATED_AT, userId = userId, isReady = isReady, user = user(userId))

fun game(turn: String) = Game(lobbyId = LOBBY_ID, lobbyCreatedAt = CREATED_AT, id = GAME_ID, turn = turn)

fun player(
    userId: String,
    cellPosition: Int,
    score: Int = 50,
    round: Int = 1,
) = GamePlayer(
    lobbyId = LOBBY_ID,
    lobbyCreatedAt = CREATED_AT,
    gameId = GAME_ID,
    userId = userId,
    score = score,
    cellPosition = cellPosition,
    round = round,
    winner = false,
    user = user(userId),
)
