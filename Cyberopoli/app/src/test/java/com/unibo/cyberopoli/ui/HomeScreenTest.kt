package com.unibo.cyberopoli.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.unibo.cyberopoli.screenshots.homeParams
import com.unibo.cyberopoli.ui.screens.home.view.HomeScreen
import com.unibo.cyberopoli.ui.screens.home.view.composables.MostUsedAppsCard
import com.unibo.cyberopoli.ui.theme.CyberopoliTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeScreenTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun heroGreetsThePlayerAndShowsTheirPoints() {
        compose.setContent { CyberopoliTheme { HomeScreen(rememberNavController(), homeParams()) } }

        compose.onNodeWithText("Welcome back, Ada!").assertIsDisplayed()
        compose.onNodeWithText("120").assertIsDisplayed()
        compose.onNodeWithText("New game").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun openingTheHomeLoadsTheMatches() {
        var loads = 0
        compose.setContent {
            CyberopoliTheme { HomeScreen(rememberNavController(), homeParams().copy(refreshGameHistory = { loads++ })) }
        }

        compose.runOnIdle { assertEquals(1, loads) }
    }

    @Test
    fun appsWithoutUsageStillShow() {
        // A phone just set up reports its apps with no usage at all.
        compose.setContent { CyberopoliTheme { MostUsedAppsCard(appsUsage = listOf("YouTube" to 0.0)) } }

        compose.onNodeWithText("0.0 h", substring = true).assertExists()
    }
}
