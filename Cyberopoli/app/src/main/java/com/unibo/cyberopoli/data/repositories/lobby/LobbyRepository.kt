package com.unibo.cyberopoli.data.repositories.lobby

import android.util.Log
import com.unibo.cyberopoli.data.models.auth.User
import com.unibo.cyberopoli.data.models.lobby.Lobby
import com.unibo.cyberopoli.data.models.lobby.LobbyMember
import com.unibo.cyberopoli.data.models.lobby.LobbyMemberRaw
import com.unibo.cyberopoli.data.models.lobby.LobbyResponse
import com.unibo.cyberopoli.data.models.lobby.LobbyStatus
import com.unibo.cyberopoli.data.repositories.game.GAME_PLAYERS_TABLE
import com.unibo.cyberopoli.util.logErrors
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.annotations.SupabaseExperimental
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.realtime.selectAsFlow
import io.github.jan.supabase.realtime.selectSingleValueAsFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.plus
import com.unibo.cyberopoli.data.repositories.lobby.ILobbyRepository as DomainLobbyRepository

const val LOBBY_TABLE = "lobbies"
const val LOBBY_MEMBERS_TABLE = "lobby_members"

@OptIn(SupabaseExperimental::class)
class LobbyRepository(
    private val supabase: SupabaseClient,
    // Realtime subscriptions: a dropped connection or a refused update is logged, not fatal.
    private val scope: CoroutineScope = MainScope() + logErrors("LobbyRepository"),
) : DomainLobbyRepository {
    // Realtime subscriptions of the current session; cancelled before starting new ones and on exit.
    private val observerJobs = mutableListOf<Job>()

    private fun stopObserving() {
        observerJobs.forEach { it.cancel() }
        observerJobs.clear()
    }

    private val _currentLobby = MutableStateFlow<Lobby?>(null)
    override val currentLobby: StateFlow<Lobby?> = _currentLobby

    private val _currentLobbyMembers = MutableStateFlow<List<LobbyMember>>(emptyList())
    override val currentLobbyMembers: StateFlow<List<LobbyMember>> = _currentLobbyMembers

    private val userCache = mutableMapOf<String, User>()

    override suspend fun createOrGetLobby(
        lobbyId: String,
        host: User,
    ): LobbyResponse {
        val lobby = Lobby(id = lobbyId, hostId = host.id, status = LobbyStatus.WAITING.value)
        val lobbyAlreadyStarted =
            supabase
                .from(LOBBY_TABLE)
                .select {
                    filter {
                        and {
                            eq("id", lobbyId)
                            eq("status", LobbyStatus.IN_PROGRESS.value)
                        }
                    }
                }.decodeSingleOrNull<Lobby>()

        if (lobbyAlreadyStarted != null) {
            Log.w("LobbyRepository", "createOrGetLobby: Lobby already started")
            return LobbyResponse.AlreadyStarted
        }

        var currentLobby =
            supabase
                .from(LOBBY_TABLE)
                .select {
                    filter {
                        and {
                            eq("id", lobbyId)
                            eq("status", LobbyStatus.WAITING.value)
                        }
                    }
                }.decodeSingleOrNull<Lobby>()

        if (currentLobby == null) {
            currentLobby =
                supabase
                    .from(LOBBY_TABLE)
                    .insert(lobby) {
                        select()
                    }.decodeSingle<Lobby>()
        }
        _currentLobby.value = currentLobby

        _currentLobbyMembers.value = emptyList()

        stopObserving()
        observeLobby()
        observeLobbyMembers()

        return LobbyResponse.Success
    }

    @OptIn(SupabaseExperimental::class)
    private fun observeLobby() {
        val lobbyFlow: Flow<Lobby?> =
            supabase.from(LOBBY_TABLE).selectSingleValueAsFlow(Lobby::id) {
                and {
                    eq("id", _currentLobby.value!!.id)
                    eq("created_at", _currentLobby.value!!.createdAt)
                }
            }
        observerJobs +=
            scope.launch {
                lobbyFlow.collect { rawLobby ->
                    _currentLobby.value = rawLobby
                }
            }
    }

    @OptIn(SupabaseExperimental::class)
    private fun observeLobbyMembers() {
        val lobbyId = _currentLobby.value!!.id
        val lobbyMembersFlow: Flow<List<LobbyMember>> =
            supabase.from(LOBBY_MEMBERS_TABLE).selectAsFlow(
                primaryKey = LobbyMember::userId,
                filter = { eq("lobby_id", lobbyId) },
            )
        observerJobs +=
            scope.launch {
                var lastValid: List<LobbyMember> = emptyList()

                lobbyMembersFlow.collect { rawMembers ->

                    if (rawMembers.isNotEmpty()) {
                        lastValid = rawMembers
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

                    val members =
                        lastValid.map { raw ->
                            LobbyMember(
                                lobbyId = raw.lobbyId,
                                lobbyCreatedAt = raw.lobbyCreatedAt,
                                userId = raw.userId,
                                isReady = raw.isReady,
                                joinedAt = raw.joinedAt,
                                user = userCache[raw.userId]!!,
                            )
                        }
                    _currentLobbyMembers.value = members
                }
            }
    }

    override suspend fun joinLobby(member: LobbyMember) {
        supabase.from(LOBBY_MEMBERS_TABLE).insert(member) { select() }
    }

    override suspend fun setInApp(inApp: Boolean) {
        val session = supabase.auth.currentSessionOrNull() ?: return

        val userId = session.user?.id
        val lobbyId = _currentLobby.value?.id ?: return
        val lobbyCreatedAt =
            _currentLobby.value?.createdAt
                ?: error("Lobby created_at not found")

        try {
            supabase.from(LOBBY_MEMBERS_TABLE).update(mapOf("in_app" to inApp)) {
                filter {
                    eq("lobby_id", lobbyId)
                    eq("lobby_created_at", lobbyCreatedAt)
                    eq("user_id", userId!!)
                }
            }
        } catch (e: Exception) {
            Log.e("LobbyRepoImpl", "setInApp: ${e.message}")
        }
    }

    override suspend fun fetchMembers(): List<LobbyMember> {
        try {
            val lobbyId =
                _currentLobby.value?.id ?: error("Lobby not found")
            val currentLobbyCreatedAt =
                _currentLobby.value?.createdAt
                    ?: error("Lobby created_at not found")

            val raw: List<LobbyMemberRaw> =
                supabase
                    .from(LOBBY_MEMBERS_TABLE)
                    .select(
                        Columns.raw("*, users(*)"),
                    ) {
                        filter {
                            eq("lobby_id", lobbyId)
                            eq("lobby_created_at", currentLobbyCreatedAt)
                        }
                    }.decodeList<LobbyMemberRaw>()
            val members =
                raw.map { d ->
                    LobbyMember(
                        lobbyId = d.lobbyId,
                        lobbyCreatedAt = d.lobbyCreatedAt,
                        userId = d.userId,
                        isReady = d.isReady,
                        joinedAt = d.joinedAt,
                        user = d.user,
                    )
                }
            _currentLobbyMembers.value = members.distinctBy { it.userId }
            return members
        } catch (e: Exception) {
            Log.e("LobbyRepository", "Query failed", e)
            return emptyList()
        }
    }

    override suspend fun toggleReady(isReady: Boolean): LobbyMember {
        val userId =
            supabase.auth
                .currentSessionOrNull()
                ?.user
                ?.id
                .toString()
        val lobbyId =
            _currentLobby.value?.id ?: error("Lobby not found")
        val currentLobbyCreatedAt =
            _currentLobby.value?.createdAt
                ?: error("Lobby created_at not found")
        return try {
            supabase
                .from(LOBBY_MEMBERS_TABLE)
                .update(mapOf("ready" to isReady)) {
                    filter {
                        eq("lobby_id", lobbyId)
                        eq("lobby_created_at", currentLobbyCreatedAt)
                        eq("user_id", userId)
                    }
                    select()
                }.decodeSingle<LobbyMember>()
            fetchMembers().first { it.userId == userId }
        } catch (e: Exception) {
            Log.e("LobbyRepoImpl", "toggleReady: ${e.message}")
            throw e
        }
    }

    override suspend fun leaveLobby(isHost: Boolean) {
        try {
            val userId =
                supabase.auth
                    .currentSessionOrNull()
                    ?.user
                    ?.id
                    .toString()
            val lobbyId =
                _currentLobby.value?.id ?: error("Lobby not found")
            val createdAt =
                _currentLobby.value?.createdAt
                    ?: error("Lobby created_at not found")

            if (isHost) {
                val currentMembers = fetchMembers()
                val remainingMembers = currentMembers.filter { it.userId != userId }

                Log.d("LobbyRepoImpl", "leaveLobby: Remaining members: ${remainingMembers.size}")
                Log.d("Lobby", "leasdawadaveLobby: ${_currentLobby.value}")

                if (remainingMembers.isEmpty()) {
                    supabase.from(LOBBY_TABLE).delete {
                        filter {
                            and {
                                eq("id", lobbyId)
                                eq("created_at", createdAt)
                            }
                        }
                    }
                } else {
                    val newHostId = remainingMembers.first().userId
                    supabase.from(LOBBY_TABLE).update(mapOf("host_id" to newHostId)) {
                        filter {
                            and {
                                eq("id", lobbyId)
                                eq("created_at", createdAt)
                            }
                        }
                    }
                }
            }

            supabase.from(LOBBY_MEMBERS_TABLE).delete {
                filter {
                    and {
                        eq("lobby_id", lobbyId)
                        eq("lobby_created_at", createdAt)
                        eq("user_id", userId)
                    }
                }
            }

            supabase.from(GAME_PLAYERS_TABLE).delete {
                filter {
                    and {
                        eq("lobby_id", lobbyId)
                        eq("lobby_created_at", createdAt)
                        eq("user_id", userId)
                    }
                }
            }
            setInApp(false)
            stopObserving()
            _currentLobby.value = null
            _currentLobbyMembers.value = emptyList()
        } catch (e: Exception) {
            Log.e("LobbyRepoImpl", "leaveLobby: ${e.message}")
        }
    }
}
