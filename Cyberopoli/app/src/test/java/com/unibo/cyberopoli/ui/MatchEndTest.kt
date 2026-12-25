package com.unibo.cyberopoli.ui

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.unibo.cyberopoli.data.models.auth.User
import com.unibo.cyberopoli.data.models.game.Game
import com.unibo.cyberopoli.screenshots.gameParams
import com.unibo.cyberopoli.testing.user
import com.unibo.cyberopoli.ui.screens.game.view.GameScreen
import com.unibo.cyberopoli.ui.theme.CyberopoliTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MatchEndTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun theOutcomeReadsTheTotalsOnce() {
        val me = mutableStateOf<User?>(user("me"))
        var reads = 0
        val params =
            gameParams().copy(
                game = mutableStateOf<Game?>(null),
                gameOver = mutableStateOf(true),
                user = me,
                refreshUserData = {
                    reads++
                    // New totals redraw the screen; the limit keeps a mistake from looping forever.
                    if (reads < 5) me.value = user("me").copy(totalScore = reads)
                },
            )

        compose.setContent { CyberopoliTheme { GameScreen(rememberNavController(), params) } }

        compose.onNodeWithText("OK").assertIsDisplayed()
        assertEquals(1, reads)
    }
}
