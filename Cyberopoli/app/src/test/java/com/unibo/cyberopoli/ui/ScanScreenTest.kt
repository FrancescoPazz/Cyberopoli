package com.unibo.cyberopoli.ui

import android.app.AppOpsManager
import android.app.Application
import android.content.Context
import android.os.Process
import android.provider.Settings
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.navigation.compose.rememberNavController
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.unibo.cyberopoli.data.models.auth.AuthState
import com.unibo.cyberopoli.ui.screens.scan.view.ScanScreen
import com.unibo.cyberopoli.ui.screens.scan.viewmodel.ScanParams
import com.unibo.cyberopoli.ui.theme.CyberopoliTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf

@RunWith(AndroidJUnit4::class)
class ScanScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val app = ApplicationProvider.getApplicationContext<Application>()

    private fun show(
        code: String,
        hasUsageAccess: Boolean,
    ) {
        val mode = if (hasUsageAccess) AppOpsManager.MODE_ALLOWED else AppOpsManager.MODE_IGNORED
        val appOps = app.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        shadowOf(appOps).setMode(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), app.packageName, mode)
        val params = ScanParams(setScannedValue = {}, authState = mutableStateOf(AuthState.Unauthenticated))
        compose.setContent { CyberopoliTheme { ScanScreen(rememberNavController(), params) } }
        compose.onNode(hasSetTextAction()).performScrollTo().performTextInput(code)
    }

    @Test
    fun withoutUsageAccessTheScreenSaysWhyYouCannotEnter() {
        show(code = "ABCD", hasUsageAccess = false)

        compose.onNodeWithText("Enter").assertIsNotEnabled()
        compose.onNodeWithText("Open settings").performScrollTo().performClick()
        val opened = generateSequence { shadowOf(app).nextStartedActivity?.action }.toList()
        assertTrue("$opened", Settings.ACTION_USAGE_ACCESS_SETTINGS in opened)
    }

    @Test
    fun withUsageAccessAFourLetterCodeEnters() {
        show(code = "ABCD", hasUsageAccess = true)

        compose.onNodeWithText("Enter").assertIsEnabled()
        compose.onAllNodesWithText("Open settings").assertCountEquals(0)
    }

    @Test
    fun aShorterCodeDoesNotEnter() {
        show(code = "ABC", hasUsageAccess = true)

        compose.onNodeWithText("Enter").assertIsNotEnabled()
    }
}
