package com.unibo.cyberopoli.ui

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToNode
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.unibo.cyberopoli.data.models.auth.User
import com.unibo.cyberopoli.testing.user
import com.unibo.cyberopoli.ui.screens.ranking.view.RankingScreen
import com.unibo.cyberopoli.ui.screens.ranking.viewmodel.RankingParams
import com.unibo.cyberopoli.ui.theme.CyberopoliTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RankingScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val isLoading = mutableStateOf(false)

    private fun show(
        ranking: List<User>,
        me: User? = null,
    ) {
        val params = RankingParams(mutableStateOf(me), ranking.toMutableStateList(), isLoading)
        compose.setContent { CyberopoliTheme { RankingScreen(rememberNavController(), params) } }
    }

    @Test
    fun anEmptyRankingOffersAGame() {
        show(emptyList())

        compose.onNodeWithText("New game").assertIsDisplayed()
    }

    @Test
    fun anEmptyRankingWaitsWhileItLoads() {
        isLoading.value = true
        show(emptyList())

        compose.onNodeWithText("New game").assertDoesNotExist()

        isLoading.value = false
        compose.onNodeWithText("New game").assertIsDisplayed()
    }

    @Test
    fun thePodiumComesFirstAndEveryRowReadsAsOneSentence() {
        show(listOf("ada", "bea", "carlo", "dario").mapIndexed { i, id -> user(id).copy(totalScore = 40 - i * 10) })

        compose.onNodeWithContentDescription("Place 1: ada, points: 40").assertExists()
        compose
            .onNode(hasScrollToIndexAction())
            .performScrollToNode(hasContentDescription("Place 4: dario, points: 10"))
        compose.onNodeWithContentDescription("Place 4: dario, points: 10").assertIsDisplayed()
    }

    @Test
    fun thePlayerIsFoundInTheRankingById() {
        // Their profile may have changed since the ranking was read: they are found by id.
        val ranking = listOf(user("ada"), user("bea"))
        show(ranking, me = user("bea").copy(totalScore = 99))
        compose.onNodeWithText("My rank").assertExists()
    }

    @Test
    fun aGuestHasNoPosition() {
        show(listOf(user("ada")), me = user("guest"))

        compose.onNodeWithText("My rank").assertDoesNotExist()
        compose.onAllNodesWithContentDescription("guest", substring = true).assertCountEquals(0)
    }
}
