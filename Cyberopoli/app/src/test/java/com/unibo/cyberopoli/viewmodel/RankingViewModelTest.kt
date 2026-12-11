package com.unibo.cyberopoli.viewmodel

import com.unibo.cyberopoli.data.models.auth.User
import com.unibo.cyberopoli.data.repositories.ranking.IRankingRepository
import com.unibo.cyberopoli.testing.MainDispatcherRule
import com.unibo.cyberopoli.testing.user
import com.unibo.cyberopoli.ui.screens.ranking.viewmodel.RankingViewModel
import kotlinx.coroutines.CompletableDeferred
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class RankingViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()

    private val answer = CompletableDeferred<List<User>?>()
    private val viewModel by lazy {
        RankingViewModel(
            object : IRankingRepository {
                override suspend fun loadRanking() = answer.await()
            },
        )
    }

    @Test
    fun loadingEndsWhenTheRankingArrives() {
        assertTrue(viewModel.isLoading.value)

        answer.complete(listOf(user("ada"), user("bea")))

        assertFalse(viewModel.isLoading.value)
        assertEquals(listOf("ada", "bea"), viewModel.rankingUsers.map { it.id })
    }

    @Test
    fun loadingEndsWhenThereIsNoRanking() {
        assertTrue(viewModel.isLoading.value)
        answer.complete(null)
        assertFalse(viewModel.isLoading.value)
    }

    @Test
    fun loadingEndsWhenTheNetworkFails() {
        assertTrue(viewModel.isLoading.value)
        answer.completeExceptionally(IOException("no network"))
        assertFalse(viewModel.isLoading.value)
    }
}
