package com.unibo.cyberopoli.viewmodel

import com.unibo.cyberopoli.data.models.lobby.LobbyResponse
import com.unibo.cyberopoli.testing.FakeLobbyRepository
import com.unibo.cyberopoli.testing.MainDispatcherRule
import com.unibo.cyberopoli.testing.lobby
import com.unibo.cyberopoli.testing.member
import com.unibo.cyberopoli.testing.user
import com.unibo.cyberopoli.ui.screens.lobby.viewmodel.LobbyViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LobbyViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()

    private val repository = FakeLobbyRepository()
    private val viewModel by lazy { LobbyViewModel(repository) }
    private val me = user("me")

    @Test
    fun startingTheLobbyJoinsItAsMember() {
        viewModel.startLobbyFlow("lobby-1", me)
        assertEquals(listOf("me"), repository.joined.map { it.userId })
        assertTrue(viewModel.isHost(me))
    }

    @Test
    fun aLobbyAlreadyInProgressCannotBeJoined() {
        repository.response = LobbyResponse.AlreadyStarted
        viewModel.startLobbyFlow("lobby-1", me)
        assertTrue(viewModel.lobbyAlreadyStarted.value)
        assertTrue(repository.joined.isEmpty())
    }

    @Test
    fun toggleReadyFlipsTheCurrentState() {
        repository.currentLobby.value = lobby()
        repository.currentLobbyMembers.value = listOf(member("me", isReady = false))
        viewModel.toggleReady(me)
        assertEquals(listOf(true), repository.readyChanges)
    }

    @Test
    fun allReadyOnlyWhenEveryMemberIsReady() =
        runTest {
            repository.currentLobbyMembers.value = listOf(member("me", isReady = true), member("other", isReady = false))
            assertFalse(viewModel.allReady.first())
            repository.currentLobbyMembers.value = listOf(member("me", isReady = true), member("other", isReady = true))
            assertTrue(viewModel.allReady.first())
        }

    @Test
    fun leavingTellsTheRepositoryWhetherTheUserIsHost() {
        repository.currentLobby.value = lobby(hostId = "other")
        viewModel.leaveLobby(me)
        assertEquals(listOf(false), repository.leftAsHost)
    }

    @Test
    fun networkErrorsDoNotCrashTheApp() =
        runTest(main.dispatcher) {
            repository.currentLobby.value = lobby()
            repository.currentLobbyMembers.value = listOf(member("me"))
            repository.failure = IllegalStateException("network down")
            viewModel.toggleReady(me)
            viewModel.setInApp(me, false)
            viewModel.leaveLobby(me)
        }
}
