package com.unibo.cyberopoli.ui

import androidx.activity.OnBackPressedDispatcher
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.unibo.cyberopoli.screenshots.gameParams
import com.unibo.cyberopoli.testing.game
import com.unibo.cyberopoli.testing.player
import com.unibo.cyberopoli.ui.screens.game.view.composables.ArHeader
import com.unibo.cyberopoli.ui.screens.game.view.composables.GameMap
import com.unibo.cyberopoli.ui.screens.game.view.composables.PlayerLegend
import com.unibo.cyberopoli.ui.screens.game.view.composables.rememberBoardMotion
import com.unibo.cyberopoli.ui.theme.CyberopoliTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GameBoardTest {
    @get:Rule
    val compose = createComposeRule()

    private val players =
        listOf(
            player("Ada", cellPosition = 10),
            player("Bea", cellPosition = 8),
            player("Carlo", cellPosition = 8),
        )

    private fun showBoard(
        turn: String,
        diceRoll: Int? = null,
    ) {
        val params =
            gameParams().copy(
                game = mutableStateOf(game(turn)),
                player = mutableStateOf(players.first()),
                players = mutableStateOf(players),
                diceRoll = mutableStateOf(diceRoll),
            )
        compose.setContent { CyberopoliTheme { GameMap(params, rememberBoardMotion(params)) } }
    }

    @Test
    fun yourTurnIsAnnounced() {
        showBoard(turn = "Ada")
        compose.onNodeWithText("Your turn").assert(announced)
    }

    @Test
    fun theTurnOfAnotherPlayerIsAnnouncedByName() {
        showBoard(turn = "Bea")
        compose.onNodeWithText("Bea's turn").assert(announced)
    }

    @Test
    fun theRolledNumberIsWritten() {
        showBoard(turn = "Ada", diceRoll = 4)
        compose.onNodeWithText("You rolled 4").assertExists()
        compose.onNodeWithContentDescription("Die: 4").assertExists()
    }

    @Test
    fun aCellSaysItsNameAndWhoIsThere() {
        showBoard(turn = "Ada")
        compose.onNodeWithContentDescription("Start, here: Bea, Carlo").assertExists()
        compose.onNodeWithContentDescription("Chance, here: Ada").assertExists()
        compose.onNodeWithContentDescription("TikTok").assertExists()
    }

    @Test
    fun cellsWithNothingOnThemAreNotRead() {
        showBoard(turn = "Ada")
        compose.onAllNodesWithContentDescription("Common").assertCountEquals(0)
    }

    @Test
    fun aPlayerIsReadInOneSentence() {
        compose.setContent { CyberopoliTheme { PlayerLegend(players, currentPlayerId = "Ada") } }
        compose.onNodeWithContentDescription("Ada, points: 50, their turn").assertExists()
        compose.onNodeWithContentDescription("Bea, points: 50").assertExists()
        compose.onAllNodesWithText("50 pts").assertCountEquals(0)
    }

    @Test
    fun fivePlayersStayInOneRow() {
        val five = listOf("Ada", "Bea", "Carlo", "Dino", "Elena").map { player(it, cellPosition = 8) }
        compose.setContent { CyberopoliTheme { PlayerLegend(five, currentPlayerId = "Ada") } }
        val chips = compose.onAllNodesWithContentDescription("points: 50", substring = true).fetchSemanticsNodes()
        assertEquals(five.size, chips.size)
        assertEquals(1, chips.distinctBy { it.boundsInRoot.top }.size)
    }

    @Test
    fun backClosesArBeforeItLeavesTheMatch() {
        var isInAr by mutableStateOf(true)
        var hasLeft = false
        lateinit var back: OnBackPressedDispatcher
        compose.setContent {
            back = LocalOnBackPressedDispatcherOwner.current!!.onBackPressedDispatcher
            // As in GameScreen, which holds all of this.
            BackHandler { hasLeft = true }
            if (isInAr) CyberopoliTheme { ArHeader(gameParams(), onClose = { isInAr = false }) }
        }
        compose.runOnIdle { back.onBackPressed() }
        compose.waitForIdle()
        assertFalse(isInAr)
        assertFalse(hasLeft)

        compose.runOnIdle { back.onBackPressed() }
        assertTrue(hasLeft)
    }

    private val announced = SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite)
}
