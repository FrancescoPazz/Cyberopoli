package com.unibo.cyberopoli.screenshots

import android.app.AppOpsManager
import android.app.AppOpsManager.OPSTR_GET_USAGE_STATS
import android.content.Context
import android.os.Process
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.test.core.app.ActivityScenario
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.captureScreenRoboImage
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.data.models.game.GameAction
import com.unibo.cyberopoli.testing.game
import com.unibo.cyberopoli.testing.player
import com.unibo.cyberopoli.ui.components.ArcadeButton
import com.unibo.cyberopoli.ui.components.BottomBar
import com.unibo.cyberopoli.ui.components.EmptyState
import com.unibo.cyberopoli.ui.components.GameBottomBar
import com.unibo.cyberopoli.ui.components.PawnGlyph
import com.unibo.cyberopoli.ui.components.ResultChip
import com.unibo.cyberopoli.ui.components.Section
import com.unibo.cyberopoli.ui.components.TopBar
import com.unibo.cyberopoli.ui.components.Wordmark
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
import com.unibo.cyberopoli.util.PlayerColorUtils
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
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

    // The oldest Android the app supports has no coloured shadows: the neon has to hold up without them.
    @Test
    @Config(sdk = [26])
    fun homeOnOldAndroid() {
        assumeTrue(variant == Variant.Dark)
        snap("home_api26") { OnRoute(CyberopoliRoute.Home) { HomeScreen(it, homeParams()) } }
    }

    @Test
    fun lobby() = snap("lobby") { OnRoute(CyberopoliRoute.Lobby) { LobbyScreen(it, lobbyParams()) } }

    @Test
    fun game() = snap("game") { OnRoute(CyberopoliRoute.Game) { GameScreen(it, gameParams()) } }

    @Test
    fun anotherPlayersTurn() {
        assumeTrue(variant != Variant.Dark)
        val wait = GameAction("wait_your_turn", R.drawable.ic_stop_hand) {}
        val params = gameParams().copy(game = mutableStateOf(game(turn = "bart")), gameAction = mutableStateOf(listOf(wait)))
        snap("game_other_turn") { OnRoute(CyberopoliRoute.Game) { GameScreen(it, params) } }
    }

    @Test
    fun fivePlayers() {
        assumeTrue(variant == Variant.Light)
        val players = gameParams().players.value.orEmpty() + player("Elena", cellPosition = 8, score = 30)
        val params = gameParams().copy(players = mutableStateOf(players))
        snap("game_five_players") { OnRoute(CyberopoliRoute.Game) { GameScreen(it, params) } }
    }

    @Test
    fun dieInTheAir() {
        assumeTrue(variant == Variant.Dark)
        val roll = mutableStateOf<Int?>(null)
        val params = gameParams().copy(diceRoll = roll)
        snap("game_die_spinning", midway = 300L to { roll.value = 4 }) { OnRoute(CyberopoliRoute.Game) { GameScreen(it, params) } }
    }

    @Test
    fun pawnOnItsWay() {
        assumeTrue(variant == Variant.Light)
        snapMove("game_pawn_moving", millis = 440)
    }

    @Test
    fun pawnArrived() {
        assumeTrue(variant == Variant.Dark)
        snapMove("game_pawn_arrived", millis = 2000)
    }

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

    // Robolectric grants usage access by default: without it the screen also explains why.
    @Test
    fun scan() {
        val context = RuntimeEnvironment.getApplication()
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        shadowOf(appOps).setMode(OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName, AppOpsManager.MODE_IGNORED)
        snap("scan") { OnRoute(CyberopoliRoute.Scan) { ScanScreen(it, scanParams()) } }
    }

    @Test
    fun loading() = snap("loading") { LoadingScreen() }

    @Test
    fun components() = snap("components") { OnRoute(CyberopoliRoute.Home) { ComponentsSheet(it) } }

    // The font scale has to be set before the activity starts, so dialogs (their own window) get it too.
    // Match times are shown in local time: a fixed zone keeps the images the same all year round.
    // Ada, who rolled four, on her way to the cell where Carlo is.
    private fun snapMove(
        name: String,
        millis: Long,
    ) {
        val players = mutableStateOf(gameParams().players.value)
        val params = gameParams().copy(diceRoll = mutableStateOf(4), players = players)
        val move = { players.value = players.value?.map { if (it.userId == "me") it.copy(cellPosition = 26) else it } }
        snap(name, midway = millis to move) { OnRoute(CyberopoliRoute.Game) { GameScreen(it, params) } }
    }

    // [midway] stops the clock, changes something and catches the animation that many milliseconds later.
    private fun snap(
        name: String,
        midway: Pair<Long, () -> Unit>? = null,
        content: @Composable () -> Unit,
    ) {
        val zone = TimeZone.getDefault()
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
        RuntimeEnvironment.setFontScale(variant.fontScale)
        try {
            ActivityScenario.launch(ComponentActivity::class.java).use { scenario ->
                scenario.onActivity { it.setContent { CyberopoliTheme(darkTheme = variant.dark, content = content) } }
                compose.waitForIdle()
                midway?.let { (millis, change) ->
                    compose.mainClock.autoAdvance = false
                    change()
                    compose.waitForIdle()
                    compose.mainClock.advanceTimeBy(millis)
                    compose.waitForIdle()
                }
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

// The shared components of the design system on one screen, with the bars around them.
@Composable
private fun ComponentsSheet(navController: NavHostController) {
    Scaffold(
        topBar = { TopBar(navController, showSettings = true) },
        bottomBar = { BottomBar(navController) },
    ) { padding ->
        Column(
            Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Wordmark()
            ArcadeButton(stringResource(R.string.roll_dice), {}, icon = painterResource(R.drawable.ic_dice))
            ArcadeButton(stringResource(R.string.wait_your_turn), {}, icon = painterResource(R.drawable.ic_stop_hand), enabled = false)
            GameBottomBar(
                listOf(GameAction("subscribe", R.drawable.ic_subscribe) {}, GameAction("turn_pass", R.drawable.ic_skip) {}),
                remember { mutableStateOf(false) },
            )
            Section(title = stringResource(R.string.profile)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ResultChip(won = true)
                    ResultChip(won = false)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    val ids = listOf("ada", "bob", "carla", "dan", "eva")
                    ids.forEach { id ->
                        val look = PlayerColorUtils.lookFor(id, ids)
                        PawnGlyph(look.color, look.shape, Modifier.size(32.dp), isCurrent = id == "ada")
                    }
                }
            }
            EmptyState(stringResource(R.string.better_luck_next_time), stringResource(R.string.home), {})
        }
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
