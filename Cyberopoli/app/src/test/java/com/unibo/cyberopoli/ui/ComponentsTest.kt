package com.unibo.cyberopoli.ui

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.data.models.game.GameAction
import com.unibo.cyberopoli.data.models.game.GameDialogData
import com.unibo.cyberopoli.ui.components.ArcadeButton
import com.unibo.cyberopoli.ui.components.BottomBar
import com.unibo.cyberopoli.ui.components.GameBottomBar
import com.unibo.cyberopoli.ui.screens.game.view.composables.DialogStyle
import com.unibo.cyberopoli.ui.screens.game.view.composables.GameDialog
import com.unibo.cyberopoli.ui.screens.game.view.composables.QuestionResultDialog
import com.unibo.cyberopoli.ui.theme.CyberopoliTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
class ComponentsTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun arcadeButtonIsTallAndClickable() {
        var clicks = 0
        compose.setContent { CyberopoliTheme { ArcadeButton(text = "Roll", onClick = { clicks++ }) } }

        compose.onNodeWithText("Roll").assertHeightIsAtLeast(64.dp).performClick()
        assertEquals(1, clicks)
    }

    @Test
    fun disabledArcadeButtonIgnoresClicks() {
        var clicks = 0
        compose.setContent {
            CyberopoliTheme { ArcadeButton(text = "Wait", onClick = { clicks++ }, enabled = false) }
        }

        compose.onNodeWithText("Wait").assertIsNotEnabled().performClick()
        assertEquals(0, clicks)
    }

    @Test
    fun answersAreTallFullWidthButtons() {
        val answers = listOf("A", "B", "C", "D")
        compose.setContent {
            CyberopoliTheme {
                GameDialog(title = "Chance", message = "Pick one", options = answers, style = DialogStyle.Answers, onDismiss = {})
            }
        }

        val widths =
            answers.map { answer ->
                compose
                    .onNodeWithText(answer)
                    .assertHeightIsAtLeast(56.dp)
                    .getUnclippedBoundsInRoot()
                    .width
            }
        assertEquals(1, widths.distinct().size)
    }

    @Test
    @Config(qualifiers = "it")
    fun helpButtonIsLargeAndTranslated() {
        compose.setContent {
            CyberopoliTheme {
                GameDialog(title = "Blocca", message = "", options = listOf("Carlo"), helpTitle = "?", helpMessage = "?", onDismiss = {})
            }
        }

        compose.onNodeWithContentDescription("Aiuto").assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp)
    }

    @Test
    @Config(qualifiers = "it")
    fun questionResultLabelsAnswersWithText() {
        val selected = mutableIntStateOf(1)
        compose.setContent {
            CyberopoliTheme {
                QuestionResultDialog(
                    data =
                        GameDialogData.QuestionResult(
                            titleRes = R.string.home,
                            messageRes = R.string.home,
                            optionsRes = listOf(R.string.ranking, R.string.profile, R.string.scan),
                            correctIndex = 0,
                            selectedIndex = selected.intValue,
                        ),
                    onDismiss = {},
                )
            }
        }

        compose.onAllNodesWithText("Risposta giusta").assertCountEquals(1)
        compose.onAllNodesWithText("La tua risposta").assertCountEquals(1)

        selected.intValue = 0
        compose.onAllNodesWithText("Risposta giusta").assertCountEquals(1)
        compose.onAllNodesWithText("La tua risposta").assertCountEquals(0)
    }

    @Test
    fun twoActionsGetEqualButtons() {
        val inProgress = mutableStateOf(false)
        compose.setContent {
            CyberopoliTheme {
                GameBottomBar(
                    actions =
                        listOf(
                            GameAction("subscribe", R.drawable.ic_subscribe) {},
                            GameAction("turn_pass", R.drawable.ic_skip) {},
                        ),
                    isActionInProgress = inProgress,
                )
            }
        }

        val subscribe = compose.onNodeWithText("Subscribe to the social").getUnclippedBoundsInRoot().width
        val pass = compose.onNodeWithText("Pass turn").getUnclippedBoundsInRoot().width
        assertEquals(subscribe, pass)
    }

    @Test
    fun secondTapBeforeTheBarRedrawsIsIgnored() {
        // Not observable on purpose: the bar still shows enabled buttons, as in the instant before it redraws.
        val inProgress =
            object : State<Boolean> {
                override var value = false
            }
        val taps = mutableListOf<String>()
        val actions = mutableStateOf(listOf("move_on"))
        compose.setContent {
            CyberopoliTheme {
                val shown =
                    actions.value.map { id ->
                        GameAction(id, null) {
                            taps += id
                            inProgress.value = true
                        }
                    }
                GameBottomBar(shown, inProgress)
            }
        }

        compose.onNodeWithText("Move forward").performClick().performClick()
        assertEquals(listOf("move_on"), taps)

        inProgress.value = false
        actions.value = listOf("subscribe", "turn_pass")
        compose.onNodeWithText("Pass turn").performClick().performClick()
        assertEquals(listOf("move_on", "turn_pass"), taps)
    }

    @Test
    @Config(qualifiers = "it")
    fun bottomBarSaysOpzioniInItalian() {
        compose.setContent { CyberopoliTheme { BottomBar(rememberNavController()) } }

        compose.onNodeWithText("Opzioni").assertExists()
    }

    @Test
    @Config(qualifiers = "it", fontScale = 2f)
    fun bottomBarKeepsHiddenLabelsForTalkBack() {
        // At 200% only the current label is drawn, but every item that can be tapped still has its name.
        var fontScale = 0f
        compose.setContent {
            fontScale = LocalDensity.current.fontScale
            CyberopoliTheme { BottomBar(rememberNavController()) }
        }

        listOf("Home", "Classifica", "Scansiona", "Profilo", "Opzioni").forEach { name ->
            compose.onNode(hasText(name) and hasClickAction()).assertExists()
        }
        assertEquals(2f, fontScale)
    }
}
