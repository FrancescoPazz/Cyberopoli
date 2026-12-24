package com.unibo.cyberopoli.viewmodel

import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.data.models.game.GameDialogData
import com.unibo.cyberopoli.data.models.game.GameEvent
import com.unibo.cyberopoli.data.models.game.GameTypeCell
import com.unibo.cyberopoli.data.models.game.PERIMETER_CELLS
import com.unibo.cyberopoli.data.models.game.PERIMETER_PATH
import com.unibo.cyberopoli.data.models.game.cellAt
import com.unibo.cyberopoli.data.models.lobby.LobbyStatus
import com.unibo.cyberopoli.testing.CREATED_AT
import com.unibo.cyberopoli.testing.FakeGameRepository
import com.unibo.cyberopoli.testing.FakeLobbyRepository
import com.unibo.cyberopoli.testing.GAME_ID
import com.unibo.cyberopoli.testing.LOBBY_ID
import com.unibo.cyberopoli.testing.MainDispatcherRule
import com.unibo.cyberopoli.testing.game
import com.unibo.cyberopoli.testing.lobby
import com.unibo.cyberopoli.testing.player
import com.unibo.cyberopoli.ui.screens.game.viewmodel.GameViewModel
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class GameViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()

    private val games = FakeGameRepository()
    private val lobbies = FakeLobbyRepository()
    private val viewModel by lazy { GameViewModel(lobbies, games) }

    private fun actions() = viewModel.actionsPermitted.value.map { it.id }

    @Test
    fun onMyTurnICanRollTheDice() {
        games.start(player("me", PERIMETER_PATH[0]), player("other", PERIMETER_PATH[0]), turn = "me")
        assertEquals(listOf("roll_dice"), actions())
    }

    @Test
    fun onSomeoneElsesTurnIWait() {
        games.start(player("me", PERIMETER_PATH[0]), player("other", PERIMETER_PATH[0]), turn = "other")
        assertEquals(listOf("wait_your_turn"), actions())
    }

    @Test
    fun rollingTheDiceShowsTheResultAndLetsMeMove() {
        games.start(player("me", PERIMETER_PATH[0]))
        viewModel.rollDice()

        val roll = viewModel.diceRoll.value!!
        assertTrue(roll in 1..6)
        val dialog = viewModel.dialog.value as GameDialogData.Alert
        assertEquals(R.string.roll_dice, dialog.titleRes)
        assertEquals(listOf(roll.toString()), dialog.messageArgs)
        assertEquals(listOf("move_on"), actions())
    }

    @Test
    fun movingWalksThePerimeterOneCellPerPip() =
        runTest(main.dispatcher) {
            games.start(player("me", PERIMETER_PATH[0]))
            viewModel.rollDice()
            val roll = viewModel.diceRoll.value!!

            viewModel.movePlayer()
            advanceUntilIdle()

            assertEquals(PERIMETER_PATH.subList(1, roll + 1), games.positions)
            assertFalse(viewModel.isActionInProgress.value)
        }

    @Test
    fun passingTheStartCompletesARound() =
        runTest(main.dispatcher) {
            games.start(player("me", PERIMETER_PATH.last(), round = 1))
            viewModel.rollDice()
            viewModel.movePlayer()
            advanceUntilIdle()

            assertEquals(2, games.currentPlayer.value!!.round)
            assertEquals(0, games.gameOverCalls)
        }

    @Test
    fun completingTheLastRoundEndsTheGame() =
        runTest(main.dispatcher) {
            games.start(player("me", PERIMETER_PATH.last(), round = 4))
            viewModel.rollDice()
            viewModel.movePlayer()
            advanceUntilIdle()

            assertEquals(1, games.gameOverCalls)
        }

    @Test
    fun aFinishedLobbySavesProgressAndClearsTheGame() {
        lobbies.currentLobby.value = lobby(status = LobbyStatus.FINISHED)

        assertTrue(viewModel.gameOver.value)
        assertEquals(1, games.savedProgress)
        assertEquals(1, games.clearedData)
    }

    @Test
    fun theOutcomeShowsOnceTheTotalsAreSaved() {
        // The outcome makes the app read the totals again: earlier it would find the old ones.
        var shownBeforeSaving = false
        games.onSaveProgress = { shownBeforeSaving = viewModel.gameOver.value }

        lobbies.currentLobby.value = lobby(status = LobbyStatus.FINISHED)

        assertTrue(viewModel.gameOver.value)
        assertFalse(shownBeforeSaving)
    }

    @Test
    fun aBlockedPlayerSkipsTheirNextTurn() {
        games.start(player("me", PERIMETER_PATH[0]), player("other", PERIMETER_PATH[0]), turn = "other")
        assertEquals(listOf("wait_your_turn"), actions())
        games.currentGameEvents.value =
            listOf(
                GameEvent(
                    lobbyId = LOBBY_ID,
                    lobbyCreatedAt = CREATED_AT,
                    gameId = GAME_ID,
                    senderUserId = "other",
                    recipientUserId = "me",
                    eventType = GameTypeCell.BLOCK_PLAYER,
                ),
            )

        games.currentGame.value = game(turn = "me")

        assertEquals(R.string.broken_router, (viewModel.dialog.value as GameDialogData.Alert).titleRes)
        assertEquals("other", games.turnsGiven.last())
    }

    private fun TestScope.landOnAndPickTheOtherPlayer(cellType: GameTypeCell): GameEvent {
        val cellIndex = PERIMETER_PATH.indexOfFirst { PERIMETER_CELLS[it]?.type == cellType }
        val start = PERIMETER_PATH[(cellIndex - 3 + PERIMETER_PATH.size) % PERIMETER_PATH.size]
        val viewModel = GameViewModel(lobbies, games, rollDie = { 3 })
        games.start(player("me", start), player("other", PERIMETER_PATH[0]))

        viewModel.rollDice()
        viewModel.movePlayer()
        advanceUntilIdle()
        viewModel.onDialogOptionSelected(0)
        advanceUntilIdle()

        return games.currentGameEvents.value.single()
    }

    @Test
    fun theBlockPlayerCellBlocksTheChosenPlayer() =
        runTest(main.dispatcher) {
            val event = landOnAndPickTheOtherPlayer(GameTypeCell.BLOCK_PLAYER)
            assertEquals(GameTypeCell.BLOCK_PLAYER, event.eventType)
            assertEquals("other", event.recipientUserId)
        }

    @Test
    fun theBlockContentCellBlocksTheChosenPlayersContent() =
        runTest(main.dispatcher) {
            val event = landOnAndPickTheOtherPlayer(GameTypeCell.BLOCK_CONTENT)
            assertEquals(GameTypeCell.BLOCK_CONTENT, event.eventType)
            assertEquals("other", event.recipientUserId)
        }

    @Test
    fun subscribingCostsWhatTheMatchSays() =
        runTest(main.dispatcher) {
            val viewModel = GameViewModel(lobbies, games, rollDie = { 1 })
            games.start(player("me", PERIMETER_PATH[0]))
            viewModel.rollDice()
            viewModel.movePlayer()
            advanceUntilIdle()
            val subscribe = viewModel.actionsPermitted.value.single { it.id == "subscribe" }
            subscribe.action()

            val dialog = viewModel.dialog.value as GameDialogData.SubscribeChoice
            assertEquals(cellAt(PERIMETER_PATH[1], GAME_ID)?.value, dialog.cost)
        }

    @Test
    fun movingWithoutRollingDoesNotLockTheBoard() =
        runTest(main.dispatcher) {
            games.start(player("me", PERIMETER_PATH[0]))
            viewModel.movePlayer()
            advanceUntilIdle()

            assertFalse(viewModel.isActionInProgress.value)
        }

    @Test
    fun aRefusedEventUnlocksTheBoardInsteadOfCrashing() =
        runTest(main.dispatcher) {
            val cellIndex = PERIMETER_PATH.indexOfFirst { PERIMETER_CELLS[it]?.type == GameTypeCell.BLOCK_PLAYER }
            val start = PERIMETER_PATH[(cellIndex - 3 + PERIMETER_PATH.size) % PERIMETER_PATH.size]
            val viewModel = GameViewModel(lobbies, games, rollDie = { 3 })
            games.start(player("me", start), player("other", PERIMETER_PATH[0]))
            games.eventFailure = IllegalStateException("new row violates row-level security policy")

            viewModel.rollDice()
            viewModel.movePlayer()
            advanceUntilIdle()
            viewModel.onDialogOptionSelected(0)
            advanceUntilIdle()

            assertTrue(games.currentGameEvents.value.isEmpty())
            assertFalse(viewModel.isActionInProgress.value)
        }
}
