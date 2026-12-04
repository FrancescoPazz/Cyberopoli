package com.unibo.cyberopoli.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.unibo.cyberopoli.data.models.game.GameHistory
import com.unibo.cyberopoli.ui.screens.home.view.composables.MatchHistoryCard
import com.unibo.cyberopoli.util.formatServerTimestamp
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

    private fun match(date: String) =
        GameHistory(lobbyId = "l", lobbyCreatedAt = date, gameId = date, userId = "me", score = 10, winner = false)

    private fun label(date: String) = "Matches - ${formatServerTimestamp(date)}"

    @Test
    fun showsTheThreeMostRecentMatchesFirst() {
        compose.setContent { MatchHistoryCard(gameHistory = dates.map(::match)) }

        compose.onAllNodesWithText("Matches - ", substring = true).assertCountEquals(3)
        compose.onNodeWithText(label("2026-12-05T10:00:00+00:00")).assertExists()
        compose.onNodeWithText(label("2026-12-04T10:00:00")).assertExists()
        compose.onNodeWithText(label("2026-12-03T10:00:00")).assertExists()
        compose.onNodeWithText(label("2026-12-01T10:00:00")).assertDoesNotExist()
    }

    @Test
    fun loadAllShowsEveryMatch() {
        // Scrollable like the home screen that hosts the card, so the button can be reached.
        compose.setContent {
            Column(Modifier.verticalScroll(rememberScrollState())) { MatchHistoryCard(gameHistory = dates.map(::match)) }
        }

        compose.onNodeWithText("Load All").performScrollTo().performClick()

        compose.onAllNodesWithText("Matches - ", substring = true).assertCountEquals(5)
    }
}
