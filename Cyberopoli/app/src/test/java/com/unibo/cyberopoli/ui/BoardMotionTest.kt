package com.unibo.cyberopoli.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.data.models.game.GameAction
import com.unibo.cyberopoli.data.models.game.GameDialogData
import com.unibo.cyberopoli.data.models.game.GamePlayer
import com.unibo.cyberopoli.screenshots.gameParams
import com.unibo.cyberopoli.testing.game
import com.unibo.cyberopoli.testing.player
import com.unibo.cyberopoli.ui.navigation.CyberopoliRoute
import com.unibo.cyberopoli.ui.screens.game.view.GameScreen
import com.unibo.cyberopoli.ui.theme.CyberopoliTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

private const val START = 8

// Six cells ahead of the start: the longest move.
private const val SIX_AHEAD = 26

private const val FRAMES_TO_OPEN = 4

/** The game changes at once and the board catches up: what the player reads and taps has to wait for it, but never for long. */
abstract class BoardMotionTest {
    protected val diceRoll = mutableStateOf<Int?>(null)
    protected val players = mutableStateOf<List<GamePlayer>?>(listOf(player("Ada", START), player("Bea", START)))
    protected val dialog = mutableStateOf<GameDialogData?>(null)

    private val params =
        gameParams().copy(
            game = mutableStateOf(game(turn = "Ada")),
            player = mutableStateOf(player("Ada", START)),
            players = players,
            diceRoll = diceRoll,
            dialogData = dialog,
            gameAction = mutableStateOf(listOf(GameAction("move_on", R.drawable.ic_move_on) {})),
        )

    @Composable
    protected fun Game() {
        CyberopoliTheme {
            val navController = rememberNavController()
            NavHost(navController, startDestination = CyberopoliRoute.Game) {
                composable<CyberopoliRoute.Game> { GameScreen(navController, params) }
            }
        }
    }

    protected fun roll(value: Int) {
        diceRoll.value = value
        dialog.value = GameDialogData.Alert(R.string.roll_dice, R.string.roll_dice_desc, listOf("$value"))
    }

    protected fun moveAdaTo(cell: Int) {
        players.value = players.value?.map { if (it.userId == "Ada") it.copy(cellPosition = cell) else it }
    }

    // The first idle tells the screen what has changed; a dialog then takes a few more frames, to open its own window.
    protected fun ComposeContentTestRule.advance(millis: Long) {
        waitForIdle()
        mainClock.advanceTimeBy(millis)
        repeat(FRAMES_TO_OPEN) {
            waitForIdle()
            mainClock.advanceTimeByFrame()
        }
    }

    protected val rolledFour = "You rolled a die and came up with the number: 4"
}

@RunWith(AndroidJUnit4::class)
class BoardInMotionTest : BoardMotionTest() {
    @get:Rule
    val compose = createComposeRule()

    private fun play() {
        compose.setContent { Game() }
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
    }

    @Test
    fun theDialogWaitsForTheDieToLand() {
        play()
        roll(4)
        compose.advance(500)
        compose.onNodeWithText(rolledFour).assertDoesNotExist()
        compose.onNodeWithText("You rolled 4").assertDoesNotExist()
        compose.advance(700)
        compose.onNodeWithText(rolledFour).assertExists()
        compose.onNodeWithText("You rolled 4").assertExists()
    }

    @Test
    fun whileTheDieSpinsThereIsNothingToTap() {
        play()
        compose.onNodeWithText("Move").assertIsEnabled()
        roll(4)
        compose.advance(500)
        compose.onNodeWithText("Move").assertIsNotEnabled()
        compose.advance(700)
        compose.onNodeWithText("Move").assertIsEnabled()
    }

    @Test
    fun theDialogOfACellWaitsForThePawnForLessThanASecondAndAHalf() {
        play()
        moveAdaTo(SIX_AHEAD)
        dialog.value = GameDialogData.Alert(R.string.get_vpn, R.string.vpn_avoid_pay)
        compose.advance(800)
        compose.onNodeWithText("VPN activated").assertDoesNotExist()
        compose.advance(700)
        compose.onNodeWithText("VPN activated").assertExists()
    }

    @Test
    fun aPawnStillOnItsWayTakesTheNextMove() {
        play()
        moveAdaTo(9)
        compose.advance(100)
        moveAdaTo(10)
        dialog.value = GameDialogData.Alert(R.string.get_vpn, R.string.vpn_avoid_pay)
        compose.advance(1000)
        compose.onNodeWithText("VPN activated").assertExists()
    }

    @Test
    fun theMoveOfAnotherPlayerHoldsNothing() {
        play()
        players.value = players.value?.map { if (it.userId == "Bea") it.copy(cellPosition = SIX_AHEAD) else it }
        dialog.value = GameDialogData.Alert(R.string.get_vpn, R.string.vpn_avoid_pay)
        compose.advance(100)
        compose.onNodeWithText("VPN activated").assertExists()
    }

    @Test
    fun aDialogWithNothingMovingShowsAtOnce() {
        play()
        dialog.value = GameDialogData.Alert(R.string.get_vpn, R.string.vpn_avoid_pay)
        compose.advance(100)
        compose.onNodeWithText("VPN activated").assertExists()
    }
}

/** As with the system setting “Remove animations”. */
@RunWith(AndroidJUnit4::class)
class BoardWithoutAnimationsTest : BoardMotionTest() {
    @get:Rule
    val compose = createComposeRule(effectContext = NoAnimations)

    @Test
    fun theDieAndThePawnAreThereAtOnce() {
        compose.setContent { Game() }
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false

        roll(4)
        compose.advance(100)
        compose.onNodeWithText(rolledFour).assertExists()

        moveAdaTo(SIX_AHEAD)
        dialog.value = GameDialogData.Alert(R.string.get_vpn, R.string.vpn_avoid_pay)
        compose.advance(200)
        compose.onNodeWithText("VPN activated").assertExists()
    }

    private object NoAnimations : MotionDurationScale {
        override val scaleFactor = 0f
    }
}
