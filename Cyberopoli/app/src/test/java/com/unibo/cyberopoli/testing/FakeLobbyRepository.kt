package com.unibo.cyberopoli.testing

import com.unibo.cyberopoli.data.models.auth.User
import com.unibo.cyberopoli.data.models.lobby.Lobby
import com.unibo.cyberopoli.data.models.lobby.LobbyMember
import com.unibo.cyberopoli.data.models.lobby.LobbyResponse
import com.unibo.cyberopoli.data.models.lobby.LobbyStatus
import com.unibo.cyberopoli.data.repositories.lobby.ILobbyRepository
import kotlinx.coroutines.flow.MutableStateFlow

class FakeLobbyRepository : ILobbyRepository {
    override val currentLobby = MutableStateFlow<Lobby?>(null)
    override val currentLobbyMembers = MutableStateFlow<List<LobbyMember>>(emptyList())

    var response: LobbyResponse = LobbyResponse.Success
    var failure: Exception? = null
    val joined = mutableListOf<LobbyMember>()
    val readyChanges = mutableListOf<Boolean>()
    val leftAsHost = mutableListOf<Boolean>()

    private fun failIfRequested() {
        failure?.let { throw it }
    }

    override suspend fun createOrGetLobby(
        lobbyId: String,
        host: User,
    ): LobbyResponse {
        failIfRequested()
        if (response == LobbyResponse.Success) currentLobby.value = lobby(hostId = host.id, status = LobbyStatus.WAITING)
        return response
    }

    override suspend fun joinLobby(member: LobbyMember) {
        failIfRequested()
        joined += member
        currentLobbyMembers.value += member
    }

    override suspend fun setInApp(inApp: Boolean) = failIfRequested()

    override suspend fun fetchMembers() = currentLobbyMembers.value

    override suspend fun toggleReady(isReady: Boolean): LobbyMember {
        failIfRequested()
        readyChanges += isReady
        return currentLobbyMembers.value.first()
    }

    override suspend fun leaveLobby(isHost: Boolean) {
        failIfRequested()
        leftAsHost += isHost
    }
}
