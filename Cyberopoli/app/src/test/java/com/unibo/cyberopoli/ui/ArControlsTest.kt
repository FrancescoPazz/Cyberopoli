package com.unibo.cyberopoli.ui

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.ar.core.TrackingFailureReason
import com.unibo.cyberopoli.ui.screens.ar.view.composables.ArControls
import com.unibo.cyberopoli.ui.theme.CyberopoliTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ArControlsTest {
    @get:Rule
    val compose = createComposeRule()

    private val failure = mutableStateOf<TrackingFailureReason?>(null)
    private var placed = 0

    private fun show() = compose.setContent { CyberopoliTheme { ArControls(failure.value, onPlaceBoard = { placed++ }) } }

    private val announced = SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite)

    @Test
    fun whenAllIsWellThereIsOnlyTheButton() {
        show()
        compose.onAllNodes(announced).assertCountEquals(0)
        failure.value = TrackingFailureReason.NONE
        compose.onAllNodes(announced).assertCountEquals(0)

        compose.onNodeWithText("Place the board").performClick()
        assertEquals(1, placed)
    }

    @Test
    fun everyFailureSaysWhatToDo() {
        show()
        TrackingFailureReason.entries.filter { it != TrackingFailureReason.NONE }.forEach {
            failure.value = it
            compose.onNode(announced).assertIsDisplayed()
        }
        failure.value = TrackingFailureReason.INSUFFICIENT_LIGHT
        compose.onNodeWithText("It is too dark: turn on a light.").assertIsDisplayed()
    }
}
