package com.unibo.cyberopoli.viewmodel

import com.unibo.cyberopoli.data.models.game.GameHistory
import com.unibo.cyberopoli.data.repositories.user.IUserRepository
import com.unibo.cyberopoli.testing.CREATED_AT
import com.unibo.cyberopoli.testing.FakeGameRepository
import com.unibo.cyberopoli.testing.FakeUsageStatsHelper
import com.unibo.cyberopoli.testing.LOBBY_ID
import com.unibo.cyberopoli.testing.MainDispatcherRule
import com.unibo.cyberopoli.testing.user
import com.unibo.cyberopoli.ui.screens.profile.viewmodel.ProfileViewModel
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class ProfileViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()

    private var savedScore = 100
    private val games = FakeGameRepository()
    private val viewModel by lazy { ProfileViewModel(users, games, FakeUsageStatsHelper()) }

    private val users =
        object : IUserRepository {
            override suspend fun getUser() = user("me").copy(totalScore = savedScore)

            override suspend fun changeAvatar() = Unit

            override suspend fun updateUserInfo(
                newName: String?,
                newSurname: String?,
            ) = Unit

            override suspend fun changePassword(
                oldPassword: String,
                newPassword: String,
            ) = Unit
        }

    private fun match(id: String) =
        GameHistory(lobbyId = LOBBY_ID, lobbyCreatedAt = CREATED_AT, gameId = id, userId = "me", score = 10, winner = false)

    private fun shownMatches() = viewModel.gameHistories.map { it.gameId }

    @Test
    fun thePointsOfAFinishedMatchShowWithoutRestarting() {
        viewModel.getUser()
        assertEquals(100, viewModel.user.value?.totalScore)

        savedScore = 177
        viewModel.getUser()

        assertEquals(177, viewModel.user.value?.totalScore)
    }

    @Test
    fun theMatchesArriveOnceThePlayerIsSignedIn() {
        // The view model starts with the app, before the saved session is loaded.
        games.history = { error("No user found") }
        assertEquals(emptyList<String>(), shownMatches())

        games.history = { listOf(match("first")) }
        viewModel.refreshGameHistory()

        assertEquals(listOf("first"), shownMatches())
    }

    @Test
    fun aRefreshReplacesTheMatchesInsteadOfAddingThemAgain() {
        games.history = { listOf(match("first")) }
        viewModel.refreshGameHistory()

        games.history = { listOf(match("first"), match("second")) }
        viewModel.refreshGameHistory()

        assertEquals(listOf("first", "second"), shownMatches())
    }

    @Test
    fun withoutNetworkTheMatchesAlreadyShownStay() {
        games.history = { listOf(match("first")) }
        viewModel.refreshGameHistory()

        games.history = { throw IOException("no network") }
        viewModel.refreshGameHistory()

        assertEquals(listOf("first"), shownMatches())
    }
}
