package com.unibo.cyberopoli.ui

import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.unibo.cyberopoli.ui.screens.settings.view.composables.ChangePasswordSection
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ChangePasswordSectionTest {
    @get:Rule
    val compose = createComposeRule()

    private val requests = mutableListOf<Pair<String, String>>()

    private fun fillAndSubmit(
        old: String,
        new: String,
        confirm: String,
    ) {
        compose.setContent { ChangePasswordSection(onSubmit = { o, n -> requests += o to n }) }
        val fields = compose.onAllNodes(hasSetTextAction())
        fields[0].performTextInput(old)
        fields[1].performTextInput(new)
        fields[2].performTextInput(confirm)
        compose.onNode(hasText("Change password") and hasClickAction()).performClick()
    }

    @Test
    fun matchingPasswordsAreSubmitted() {
        fillAndSubmit(old = "old-pw", new = "new-pw", confirm = "new-pw")
        assertEquals(listOf("old-pw" to "new-pw"), requests)
    }

    @Test
    fun differentPasswordsAreNotSubmittedAndSaidWrong() {
        fillAndSubmit(old = "old-pw", new = "new-pw", confirm = "typo-pw")
        assertEquals(emptyList<Pair<String, String>>(), requests)
        compose.onNodeWithText("Passwords do not match").assertExists()
    }
}
