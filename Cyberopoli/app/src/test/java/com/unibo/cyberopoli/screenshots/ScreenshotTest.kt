package com.unibo.cyberopoli.screenshots

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.test.core.app.ActivityScenario
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.captureScreenRoboImage
import com.unibo.cyberopoli.ui.navigation.CyberopoliRoute
import com.unibo.cyberopoli.ui.screens.auth.view.AuthScreen
import com.unibo.cyberopoli.ui.screens.game.view.GameScreen
import com.unibo.cyberopoli.ui.screens.home.view.HomeScreen
import com.unibo.cyberopoli.ui.screens.loading.view.LoadingScreen
import com.unibo.cyberopoli.ui.screens.lobby.view.LobbyScreen
import com.unibo.cyberopoli.ui.screens.profile.view.ProfileScreen
import com.unibo.cyberopoli.ui.screens.ranking.view.RankingScreen
import com.unibo.cyberopoli.ui.screens.scan.view.ScanScreen
import com.unibo.cyberopoli.ui.screens.settings.view.SettingScreen
import com.unibo.cyberopoli.ui.theme.CyberopoliTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.util.TimeZone

/**
 * One image per screen in light theme, dark theme and with 200% text, in Italian (the longest strings).
 *
 * Plain `testDebugUnitTest` only composes the screens; `recordRoborazziDebug` writes the images to
 * `src/test/screenshots/` and `verifyRoborazziDebug` compares them. Text rendering differs a little between
 * operating systems, so record and verify on the same machine.
 */
@OptIn(ExperimentalRoborazziApi::class)
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "it-w411dp-h914dp-xxhdpi")
class ScreenshotTest(
    private val variant: Variant,
) {
    enum class Variant(
        val dark: Boolean,
        val fontScale: Float,
    ) {
        Light(false, 1f),
        Dark(true, 1f),
        LargeText(false, 2f),
    }

    @get:Rule
    val compose = createEmptyComposeRule()

    @Test
    fun auth() = snap("auth") { OnRoute(CyberopoliRoute.Auth) { AuthScreen(it, authParams()) } }

    @Test
    fun home() = snap("home") { OnRoute(CyberopoliRoute.Home) { HomeScreen(it, homeParams()) } }

    @Test
    fun lobby() = snap("lobby") { OnRoute(CyberopoliRoute.Lobby) { LobbyScreen(it, lobbyParams()) } }

    @Test
    fun game() = snap("game") { OnRoute(CyberopoliRoute.Game) { GameScreen(it, gameParams()) } }

    @Test
    fun gameDialog() = snap("game_dialog") { OnRoute(CyberopoliRoute.Game) { GameScreen(it, gameParams(chanceQuestion())) } }

    @Test
    fun questionResult() = snap("question_result") { OnRoute(CyberopoliRoute.Game) { GameScreen(it, gameParams(wrongAnswerResult())) } }

    @Test
    fun ranking() = snap("ranking") { OnRoute(CyberopoliRoute.Ranking) { RankingScreen(it, rankingParams()) } }

    @Test
    fun profile() = snap("profile") { OnRoute(CyberopoliRoute.Profile) { ProfileScreen(it, profileParams()) } }

    @Test
    fun settings() = snap("settings") { OnRoute(CyberopoliRoute.Settings) { SettingScreen(it, settingsParams(variant.dark)) } }

    @Test
    fun scan() = snap("scan") { OnRoute(CyberopoliRoute.Scan) { ScanScreen(it, scanParams()) } }

    @Test
    fun loading() = snap("loading") { LoadingScreen() }

    // The font scale has to be set before the activity starts, so dialogs (their own window) get it too.
    // Match times are shown in local time: a fixed zone keeps the images the same all year round.
    private fun snap(
        name: String,
        content: @Composable () -> Unit,
    ) {
        val zone = TimeZone.getDefault()
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
        RuntimeEnvironment.setFontScale(variant.fontScale)
        try {
            ActivityScenario.launch(ComponentActivity::class.java).use { scenario ->
                scenario.onActivity { it.setContent { CyberopoliTheme(darkTheme = variant.dark, content = content) } }
                compose.waitForIdle()
                captureScreenRoboImage(
                    "src/test/screenshots/${name}_${variant.name.lowercase()}.png",
                    RoborazziOptions(recordOptions = RoborazziOptions.RecordOptions(resizeScale = 0.5)),
                )
            }
        } finally {
            TimeZone.setDefault(zone)
        }
    }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun variants() = Variant.entries.map { arrayOf<Any>(it) }
    }
}

// The real route, so the top bar shows the same title as in the app.
@Composable
private inline fun <reified T : Any> OnRoute(
    route: T,
    crossinline content: @Composable (NavHostController) -> Unit,
) {
    val navController = rememberNavController()
    NavHost(navController, startDestination = route) { composable<T> { content(navController) } }
}
