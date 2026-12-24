package com.unibo.cyberopoli.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.unibo.cyberopoli.data.models.game.GameHistory
import com.unibo.cyberopoli.ui.screens.home.view.composables.MatchHistoryCard
import com.unibo.cyberopoli.util.formatServerTimestamp
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MatchHistoryCardTest {
    @get:Rule
    val compose = createComposeRule()

    // Mixed formats on purpose: timestamps with and without time zone must sort together.
    private val dates =
        listOf(
            "2026-12-01T10:00:00",
            "2026-12-05T10:00:00+00:00",
            "2026-12-03T10:00:00",
            "2026-12-02T10:00:00Z",
            "2026-12-04T10:00:00",
        )

    private fun match(
        date: String,
        won: Boolean = false,
    ) = GameHistory(lobbyId = "l", lobbyCreatedAt = date, gameId = date, userId = "me", score = 10, winner = won)

    private fun label(date: String) = formatServerTimestamp(date)

    @Test
    fun showsTheThreeMostRecentMatchesFirst() {
        compose.setContent { MatchHistoryCard(gameHistory = dates.map { match(it) }, onNewGame = {}) }

        compose.onAllNodesWithText("Internet points: 10").assertCountEquals(3)
        compose.onNodeWithText(label("2026-12-05T10:00:00+00:00")).assertExists()
        compose.onNodeWithText(label("2026-12-04T10:00:00")).assertExists()
        compose.onNodeWithText(label("2026-12-03T10:00:00")).assertExists()
        compose.onNodeWithText(label("2026-12-01T10:00:00")).assertDoesNotExist()
    }

    @Test
    fun loadAllShowsEveryMatch() {
        // Scrollable like the home screen that hosts the card, so the button can be reached.
        compose.setContent {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                MatchHistoryCard(gameHistory = dates.map { match(it) }, onNewGame = {})
            }
        }

        compose.onNodeWithText("Show all").performScrollTo().performClick()

        compose.onAllNodesWithText("Internet points: 10").assertCountEquals(5)
    }

    @Test
    fun everyMatchSaysHowItEnded() {
        compose.setContent {
            MatchHistoryCard(gameHistory = listOf(match(dates[0], won = true), match(dates[1])), onNewGame = {})
        }

        // Date, points and outcome are read together, as one row.
        compose.onNode(hasText(label(dates[0])) and hasText("Win")).assertExists()
        compose.onNode(hasText(label(dates[1])) and hasText("Loss")).assertExists()
    }

    @Test
    fun withoutMatchesItOffersTheFirstOne() {
        var newGames = 0
        compose.setContent { MatchHistoryCard(gameHistory = emptyList(), onNewGame = { newGames++ }) }

        compose.onNodeWithText("New game").performClick()
        assertEquals(1, newGames)
    }
}
