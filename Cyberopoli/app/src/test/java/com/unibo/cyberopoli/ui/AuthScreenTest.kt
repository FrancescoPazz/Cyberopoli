package com.unibo.cyberopoli.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.unibo.cyberopoli.data.models.auth.AuthErrorContext
import com.unibo.cyberopoli.data.models.auth.AuthState
import com.unibo.cyberopoli.screenshots.authParams
import com.unibo.cyberopoli.ui.screens.auth.view.AuthScreen
import com.unibo.cyberopoli.ui.theme.CyberopoliTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AuthScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private fun show(state: AuthState) {
        compose.setContent { CyberopoliTheme { AuthScreen(rememberNavController(), authParams(state)) } }
    }

    private fun tab(name: String) = compose.onNode(hasText(name) and isSelectable())

    @Test
    fun signUpErrorIsWrittenOnTheScreenAndOpensItsTab() {
        show(AuthState.Error("username_taken (409)", AuthErrorContext.SIGNUP))

        compose.onNodeWithText("This name is already used by another player. Choose a different one.").assertIsDisplayed()
        tab("Sign up").assertIsSelected()
    }

    @Test
    fun registrationSuccessBringsBackToLogIn() {
        show(AuthState.RegistrationSuccess)

        compose.onNodeWithText("check your email", substring = true).assertIsDisplayed()
        tab("Log in").assertIsSelected()
    }

    @Test
    fun differentPasswordsAreExplained() {
        show(AuthState.Unauthenticated)
        tab("Sign up").performScrollTo().performClick()

        compose.onNode(hasText("Password *") and hasSetTextAction()).performScrollTo().performTextInput("one-password")
        compose.onNode(hasText("Confirm password *") and hasSetTextAction()).performScrollTo().performTextInput("another")

        compose.onNodeWithText("Passwords do not match").assertExists()
        compose.onNode(hasText("Sign up") and hasClickAction() and !isSelectable()).assertIsNotEnabled()
    }
}
