package com.unibo.cyberopoli.ui

import androidx.activity.OnBackPressedDispatcher
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.unibo.cyberopoli.screenshots.gameParams
import com.unibo.cyberopoli.ui.navigation.CyberopoliRoute
import com.unibo.cyberopoli.ui.screens.game.view.GameScreen
import com.unibo.cyberopoli.ui.theme.CyberopoliTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LeaveMatchTest {
    @get:Rule
    val compose = createComposeRule()

    private var left = 0
    private lateinit var back: OnBackPressedDispatcher

    private fun showMatch() {
        val params = gameParams().copy(leaveLobby = { left++ })
        compose.setContent {
            back = LocalOnBackPressedDispatcherOwner.current!!.onBackPressedDispatcher
            val navController = rememberNavController()
            CyberopoliTheme {
                NavHost(navController, startDestination = CyberopoliRoute.Home) {
                    composable<CyberopoliRoute.Home> { Text("Home") }
                    composable<CyberopoliRoute.Lobby> { Text("Lobby") }
                    composable<CyberopoliRoute.Game> { GameScreen(navController, params) }
                }
            }
            LaunchedEffect(Unit) {
                navController.navigate(CyberopoliRoute.Lobby)
                navController.navigate(CyberopoliRoute.Game)
            }
        }
        compose.waitForIdle()
    }

    private fun pressBack() {
        compose.runOnIdle { back.onBackPressed() }
        compose.waitForIdle()
    }

    @Test
    fun backAsksBeforeLeaving() {
        showMatch()
        pressBack()
        compose.onNodeWithText("Leave the match?").assertIsDisplayed()
        assertEquals(0, left)

        compose.onNodeWithText("Exit").performClick()
        compose.onNodeWithText("Home").assertIsDisplayed()
        assertEquals(1, left)
    }

    @Test
    fun theArrowAsksBeforeLeaving() {
        showMatch()
        compose.onNodeWithContentDescription("Back").performClick()
        compose.onNodeWithText("Leave the match?").assertIsDisplayed()
        assertEquals(0, left)

        compose.onNodeWithText("Exit").performClick()
        compose.onNodeWithText("Home").assertIsDisplayed()
        assertEquals(1, left)
    }

    @Test
    fun whoStaysGoesOnPlaying() {
        showMatch()
        pressBack()
        compose.onNodeWithText("Stay").performClick()
        compose.onNodeWithText("Leave the match?").assertDoesNotExist()
        compose.onNodeWithText("Your turn").assertExists()
        assertEquals(0, left)
    }
}
