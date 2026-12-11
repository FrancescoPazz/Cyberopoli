package com.unibo.cyberopoli.ui

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.unibo.cyberopoli.data.models.auth.User
import com.unibo.cyberopoli.testing.user
import com.unibo.cyberopoli.ui.screens.profile.view.ProfileScreen
import com.unibo.cyberopoli.ui.screens.profile.viewmodel.ProfileParams
import com.unibo.cyberopoli.ui.theme.CyberopoliTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
class ProfileScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private fun show(
        user: User,
        savesProfile: Boolean = true,
    ) {
        val params =
            ProfileParams(
                user = mutableStateOf(user),
                changeAvatar = {},
                updateUserInfo = { _, _, onSuccess, onError -> if (savesProfile) onSuccess() else onError("failed") },
                updatePasswordWithOldPassword = { _, _, _, _ -> },
            )
        compose.setContent { CyberopoliTheme { ProfileScreen(rememberNavController(), params) } }
    }

    @Test
    @Config(qualifiers = "it")
    fun withoutMatchesTheWinRateIsTranslated() {
        show(user("ada"))

        compose.onNode(hasText("N/D") and hasText("Percentuale di vittorie")).assertExists()
    }

    @Test
    fun theWinRateIsAPercentage() {
        show(user("ada").copy(totalGames = 8, totalWins = 3))

        compose.onNodeWithText("37%").assertExists()
    }

    @Test
    fun aSavedProfileClosesTheForm() {
        show(user("ada"))
        compose.onNodeWithText("Edit profile").performScrollTo().performClick()
        compose.onNodeWithText("Save changes").performScrollTo().performClick()

        compose.onNodeWithText("Profile saved").assertExists()
        compose.onAllNodesWithText("Save changes").assertCountEquals(0)
    }

    @Test
    fun aFailedSaveKeepsTheFormAndSaysHowToRetry() {
        show(user("ada"), savesProfile = false)
        compose.onNodeWithText("Edit profile").performScrollTo().performClick()
        compose.onNodeWithText("Save changes").performScrollTo().performClick()

        compose.onNodeWithText("Profile not saved").assertExists()
        compose.onAllNodesWithText("Save changes").assertCountEquals(1)
    }
}
