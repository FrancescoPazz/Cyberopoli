package com.unibo.cyberopoli.ui

import android.content.ClipboardManager
import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.unibo.cyberopoli.data.models.lobby.LobbyMember
import com.unibo.cyberopoli.testing.member
import com.unibo.cyberopoli.testing.user
import com.unibo.cyberopoli.ui.screens.lobby.view.composables.LobbyContent
import com.unibo.cyberopoli.ui.theme.CyberopoliTheme
import com.unibo.cyberopoli.ui.theme.Rubik
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LobbyContentTest {
    @get:Rule
    val compose = createComposeRule()

    private var started = 0

    private fun show(
        members: List<LobbyMember>,
        host: String = "me",
        allReady: Boolean = false,
        code: String = "AS03PH",
    ) {
        val ready = mutableStateOf(allReady)
        compose.setContent {
            CyberopoliTheme {
                LobbyContent(
                    user = user("me"),
                    members = members,
                    displayCode = code,
                    isHost = { it?.id == host },
                    isReady = false,
                    allReady = ready,
                    onToggleReadyClick = {},
                    onStartGameClick = { started++ },
                    onExitClick = {},
                )
            }
        }
    }

    @Test
    fun aPlayerListedTwiceCountsOnce() {
        show(listOf(member("me"), member("bea"), member("me")))

        compose.onNodeWithText("Players in lobby: 2").assertIsDisplayed()
    }

    @Test
    fun eachPlayerSaysWhetherTheyAreReady() {
        show(listOf(member("me"), member("bea", isReady = true)))

        compose.onNode(hasText("bea") and hasText("Ready")).assertExists()
        compose.onNode(hasText("me") and hasText("Waiting")).assertExists()
    }

    @Test
    fun theHostStartsWhenEveryoneIsReady() {
        show(listOf(member("me", isReady = true), member("bea", isReady = true)), allReady = true)

        compose.onNodeWithText("Start").performScrollTo().performClick()
        assertEquals(1, started)
    }

    @Test
    fun guestsOfTheLobbyCannotStart() {
        show(listOf(member("me", isReady = true), member("bea", isReady = true)), host = "bea", allReady = true)

        compose.onNodeWithText("Start").assertDoesNotExist()
    }

    @Test
    fun theSignLetteringNeverHidesLowercase() {
        // Codes are case sensitive, and Bungee draws lowercase letters as capitals.
        show(listOf(member("me")), code = "ab3X")

        val layouts = mutableListOf<TextLayoutResult>()
        compose.onNodeWithText("ab3X").performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
        assertEquals(
            Rubik,
            layouts
                .single()
                .layoutInput.style.fontFamily,
        )
    }

    @Test
    fun theCodeCanBeCopied() {
        show(listOf(member("me")))

        compose.onNodeWithContentDescription("Copy code").performClick()
        compose.waitForIdle()

        val context = ApplicationProvider.getApplicationContext<Context>()
        val clip = context.getSystemService(ClipboardManager::class.java).primaryClip
        assertEquals("AS03PH", clip?.getItemAt(0)?.text)
    }
}
