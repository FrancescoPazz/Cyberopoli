package com.unibo.cyberopoli.ui

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.unibo.cyberopoli.data.models.auth.AuthState
import com.unibo.cyberopoli.data.models.settings.ThemeState
import com.unibo.cyberopoli.data.models.theme.Theme
import com.unibo.cyberopoli.ui.screens.settings.view.SettingScreen
import com.unibo.cyberopoli.ui.screens.settings.viewmodel.SettingsParams
import com.unibo.cyberopoli.ui.theme.CyberopoliTheme
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

private const val RULE_PAGES = 9

@RunWith(AndroidJUnit4::class)
class SettingsScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val calls = mutableListOf<String>()

    private fun show(authState: AuthState = AuthState.Authenticated) {
        val params =
            SettingsParams(
                changeTheme = { calls += it.name },
                themeState = ThemeState(Theme.Dark),
                language = MutableStateFlow("en"),
                changeLanguage = { calls += it },
                authState = mutableStateOf(authState),
                logout = { calls += "logout" },
            )
        compose.setContent { CyberopoliTheme { SettingScreen(rememberNavController(), params) } }
    }

    private fun tap(text: String) = compose.onNode(hasText(text) and hasClickAction()).performClick()

    private fun scrollAndTap(text: String) {
        compose.onNodeWithText(text).performScrollTo()
        tap(text)
    }

    @Test
    fun theWholeRowPicksATheme() {
        show()
        compose.onNodeWithText("Dark").assertIsSelected()
        scrollAndTap("Light")

        assertEquals(listOf("Light"), calls)
    }

    @Test
    fun aNewLanguageIsSavedAndConfirmed() {
        show()
        scrollAndTap("Italian")

        assertEquals(listOf("it"), calls)
        compose.onNodeWithText("Language changed").assertExists()
    }

    @Test
    fun loggingOutAsksFirst() {
        show()
        scrollAndTap("Log out")
        assertEquals(emptyList<String>(), calls)

        compose.onNode(hasText("Log out") and hasClickAction() and hasAnyAncestor(isDialog())).performClick()
        assertEquals(listOf("logout"), calls)
    }

    @Test
    fun aVisitorCannotLogOut() {
        show(AuthState.Unauthenticated)

        compose.onAllNodesWithText("Log out").assertCountEquals(0)
    }

    @Test
    fun theRulesGoForwardBackAndStartOver() {
        show()
        scrollAndTap("Game instructions")
        compose.onAllNodesWithText("Back").assertCountEquals(0)

        repeat(RULE_PAGES - 1) { tap("Next") }
        compose.onNodeWithText("Tips").assertExists()
        tap("Back")
        compose.onNodeWithText("Registered account benefits").assertExists()
        tap("Next")
        tap("Close")
        compose.onAllNodes(isDialog()).assertCountEquals(0)

        scrollAndTap("Game instructions")
        compose.onNodeWithText("Welcome to Cyberopoli").assertExists()
    }
}
