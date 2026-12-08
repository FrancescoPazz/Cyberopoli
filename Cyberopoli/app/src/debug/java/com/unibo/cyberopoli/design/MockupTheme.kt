package com.unibo.cyberopoli.design

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.sharp.ArrowBack
import androidx.compose.material.icons.automirrored.sharp.ArrowForward
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonOff
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.QuestionMark
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.filled.VpnLock
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonOff
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.QuestionMark
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material.icons.rounded.VpnLock
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material.icons.sharp.Block
import androidx.compose.material.icons.sharp.BugReport
import androidx.compose.material.icons.sharp.Check
import androidx.compose.material.icons.sharp.Close
import androidx.compose.material.icons.sharp.Flag
import androidx.compose.material.icons.sharp.Forum
import androidx.compose.material.icons.sharp.Groups
import androidx.compose.material.icons.sharp.Home
import androidx.compose.material.icons.sharp.Leaderboard
import androidx.compose.material.icons.sharp.MusicNote
import androidx.compose.material.icons.sharp.Person
import androidx.compose.material.icons.sharp.PersonOff
import androidx.compose.material.icons.sharp.PlayArrow
import androidx.compose.material.icons.sharp.QrCodeScanner
import androidx.compose.material.icons.sharp.QuestionMark
import androidx.compose.material.icons.sharp.Settings
import androidx.compose.material.icons.sharp.SmartDisplay
import androidx.compose.material.icons.sharp.ViewInAr
import androidx.compose.material.icons.sharp.VpnLock
import androidx.compose.material.icons.sharp.WifiOff
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.isSpecified
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.data.models.game.GameTypeCell
import com.unibo.cyberopoli.data.models.game.PERIMETER_PATH
import java.time.LocalDateTime

/** The three visual directions proposed in docs/design/direzioni.md. */
enum class Direction(
    @param:StringRes val nameRes: Int,
    @param:StringRes val conceptRes: Int,
) {
    Circuito(R.string.mock_direction_circuito, R.string.mock_concept_circuito),
    SalaGiochi(R.string.mock_direction_sala, R.string.mock_concept_sala),
    Schermo(R.string.mock_direction_schermo, R.string.mock_concept_schermo),
}

internal val LocalDirection = staticCompositionLocalOf { Direction.Circuito }
internal val LocalIsDark = staticCompositionLocalOf { false }

@Composable
internal fun DirectionTheme(
    direction: Direction,
    dark: Boolean,
    content: @Composable () -> Unit,
) {
    val colors =
        when (direction) {
            Direction.Circuito -> if (dark) CircuitoDark else CircuitoLight
            Direction.SalaGiochi -> if (dark) SalaDark else SalaLight
            Direction.Schermo -> if (dark) SchermoDark else SchermoLight
        }
    CompositionLocalProvider(LocalDirection provides direction, LocalIsDark provides dark) {
        MaterialTheme(
            colorScheme = colors,
            typography = typographyFor(direction),
            shapes = shapesFor(direction),
            content = content,
        )
    }
}

// ---------- type ----------
private val ChakraPetch =
    FontFamily(
        Font(R.font.chakra_petch_medium, FontWeight.Medium),
        Font(R.font.chakra_petch_semibold, FontWeight.SemiBold),
        Font(R.font.chakra_petch_bold, FontWeight.Bold),
    )

// Variable font kept unmodified: its licence reserves the name "Plex" for the original files.
private fun plex(weight: Int) =
    Font(
        R.font.ibm_plex_sans,
        FontWeight(weight),
        variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
    )

private val PlexSans = FontFamily(plex(400), plex(500), plex(600))
private val Bungee = FontFamily(Font(R.font.bungee_regular))
private val Rubik =
    FontFamily(
        Font(R.font.rubik_regular, FontWeight.Normal),
        Font(R.font.rubik_medium, FontWeight.Medium),
        Font(R.font.rubik_semibold, FontWeight.SemiBold),
        Font(R.font.rubik_bold, FontWeight.Bold),
    )
private val Sora =
    FontFamily(
        Font(R.font.sora_medium, FontWeight.Medium),
        Font(R.font.sora_semibold, FontWeight.SemiBold),
        Font(R.font.sora_bold, FontWeight.Bold),
    )
private val Nunito =
    FontFamily(
        Font(R.font.nunito_regular, FontWeight.Normal),
        Font(R.font.nunito_semibold, FontWeight.SemiBold),
        Font(R.font.nunito_bold, FontWeight.Bold),
        Font(R.font.nunito_extrabold, FontWeight.ExtraBold),
    )

private fun TextStyle.with(
    family: FontFamily,
    weight: FontWeight,
    scale: Float = 1f,
    tracking: TextUnit = TextUnit.Unspecified,
) = copy(
    fontFamily = family,
    fontWeight = weight,
    fontSize = fontSize * scale,
    lineHeight = lineHeight * scale,
    letterSpacing = if (tracking.isSpecified) tracking else letterSpacing,
)

private class TypePair(
    val display: FontFamily,
    val displayWeight: FontWeight,
    val title: FontFamily,
    val titleWeight: FontWeight,
    val body: FontFamily,
    val button: FontFamily,
    val buttonWeight: FontWeight,
    val displayScale: Float = 1f,
    val displayTracking: TextUnit = TextUnit.Unspecified,
)

private fun TypePair.toTypography(): Typography {
    val m3 = Typography()

    fun TextStyle.display() = with(display, displayWeight, displayScale, displayTracking)

    return Typography(
        displayLarge = m3.displayLarge.display(),
        displayMedium = m3.displayMedium.display(),
        displaySmall = m3.displaySmall.display(),
        headlineLarge = m3.headlineLarge.display(),
        headlineMedium = m3.headlineMedium.display(),
        headlineSmall = m3.headlineSmall.display(),
        titleLarge = m3.titleLarge.with(title, titleWeight),
        titleMedium = m3.titleMedium.with(title, titleWeight),
        titleSmall = m3.titleSmall.with(title, titleWeight),
        bodyLarge = m3.bodyLarge.with(body, FontWeight.Normal),
        bodyMedium = m3.bodyMedium.with(body, FontWeight.Normal),
        bodySmall = m3.bodySmall.with(body, FontWeight.Normal),
        labelLarge = m3.labelLarge.with(button, buttonWeight),
        labelMedium = m3.labelMedium.with(body, FontWeight.Medium),
        labelSmall = m3.labelSmall.with(body, FontWeight.Medium),
    )
}

private val CircuitoType =
    TypePair(
        display = ChakraPetch,
        displayWeight = FontWeight.Bold,
        title = ChakraPetch,
        titleWeight = FontWeight.SemiBold,
        body = PlexSans,
        button = ChakraPetch,
        buttonWeight = FontWeight.SemiBold,
    ).toTypography()

private val SalaType =
    TypePair(
        display = Bungee,
        displayWeight = FontWeight.Normal,
        title = Rubik,
        titleWeight = FontWeight.SemiBold,
        body = Rubik,
        button = Rubik,
        buttonWeight = FontWeight.Bold,
        displayScale = 0.8f,
        displayTracking = 0.02.em,
    ).toTypography()

private val SchermoType =
    TypePair(
        display = Sora,
        displayWeight = FontWeight.SemiBold,
        title = Sora,
        titleWeight = FontWeight.SemiBold,
        body = Nunito,
        button = Nunito,
        buttonWeight = FontWeight.ExtraBold,
        displayTracking = (-0.01).em,
    ).toTypography()

internal fun typographyFor(direction: Direction) =
    when (direction) {
        Direction.Circuito -> CircuitoType
        Direction.SalaGiochi -> SalaType
        Direction.Schermo -> SchermoType
    }

// ---------- shapes ----------
// Circuito cuts two opposite corners, like a chip package; the other two keep the M3 rounding.
private val CircuitoShapes =
    Shapes(
        extraSmall = CutCornerShape(3.dp),
        small = CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp),
        medium = CutCornerShape(topStart = 12.dp, bottomEnd = 12.dp),
        large = CutCornerShape(topStart = 18.dp, bottomEnd = 18.dp),
        extraLarge = CutCornerShape(topStart = 24.dp, bottomEnd = 24.dp),
    )

private val SalaShapes =
    Shapes(
        extraSmall = RoundedCornerShape(10.dp),
        small = RoundedCornerShape(16.dp),
        medium = RoundedCornerShape(22.dp),
        large = RoundedCornerShape(28.dp),
        extraLarge = RoundedCornerShape(36.dp),
    )

private val SchermoShapes =
    Shapes(
        extraSmall = RoundedCornerShape(8.dp),
        small = RoundedCornerShape(12.dp),
        medium = RoundedCornerShape(20.dp),
        large = RoundedCornerShape(28.dp),
        extraLarge = RoundedCornerShape(32.dp),
    )

internal fun shapesFor(direction: Direction) =
    when (direction) {
        Direction.Circuito -> CircuitoShapes
        Direction.SalaGiochi -> SalaShapes
        Direction.Schermo -> SchermoShapes
    }

// ---------- icons: Sharp for Circuito, Filled for Sala giochi, Rounded for Schermo ----------
internal class IconSet(
    val start: ImageVector,
    val tiktok: ImageVector,
    val youtube: ImageVector,
    val facebook: ImageVector,
    val whatsapp: ImageVector,
    val chance: ImageVector,
    val hacker: ImageVector,
    val vpn: ImageVector,
    val blockPlayer: ImageVector,
    val blockContent: ImageVector,
    val brokenRouter: ImageVector,
    val home: ImageVector,
    val ranking: ImageVector,
    val scan: ImageVector,
    val profile: ImageVector,
    val settings: ImageVector,
    val ar: ImageVector,
    val back: ImageVector,
    val play: ImageVector,
    val move: ImageVector,
    val win: ImageVector,
    val loss: ImageVector,
)

private val SharpIcons =
    with(Icons.Sharp) {
        IconSet(
            Flag,
            MusicNote,
            SmartDisplay,
            Groups,
            Forum,
            QuestionMark,
            BugReport,
            VpnLock,
            PersonOff,
            Block,
            WifiOff,
            Home,
            Leaderboard,
            QrCodeScanner,
            Person,
            Settings,
            ViewInAr,
            Icons.AutoMirrored.Sharp.ArrowBack,
            PlayArrow,
            Icons.AutoMirrored.Sharp.ArrowForward,
            Check,
            Close,
        )
    }

private val FilledIcons =
    with(Icons.Filled) {
        IconSet(
            Flag,
            MusicNote,
            SmartDisplay,
            Groups,
            Forum,
            QuestionMark,
            BugReport,
            VpnLock,
            PersonOff,
            Block,
            WifiOff,
            Home,
            Leaderboard,
            QrCodeScanner,
            Person,
            Settings,
            ViewInAr,
            Icons.AutoMirrored.Filled.ArrowBack,
            PlayArrow,
            Icons.AutoMirrored.Filled.ArrowForward,
            Check,
            Close,
        )
    }

private val RoundedIcons =
    with(Icons.Rounded) {
        IconSet(
            Flag,
            MusicNote,
            SmartDisplay,
            Groups,
            Forum,
            QuestionMark,
            BugReport,
            VpnLock,
            PersonOff,
            Block,
            WifiOff,
            Home,
            Leaderboard,
            QrCodeScanner,
            Person,
            Settings,
            ViewInAr,
            Icons.AutoMirrored.Rounded.ArrowBack,
            PlayArrow,
            Icons.AutoMirrored.Rounded.ArrowForward,
            Check,
            Close,
        )
    }

internal fun iconsFor(direction: Direction) =
    when (direction) {
        Direction.Circuito -> SharpIcons
        Direction.SalaGiochi -> FilledIcons
        Direction.Schermo -> RoundedIcons
    }

/** What a cell does, which decides its accent colour in every direction. */
internal enum class CellKind { Start, Social, Chance, Danger, Shield, Empty }

internal fun kindOf(type: GameTypeCell): CellKind =
    when (type) {
        GameTypeCell.START -> CellKind.Start
        GameTypeCell.YOUTUBE, GameTypeCell.WHATSAPP, GameTypeCell.TIKTOK, GameTypeCell.INSTAGRAM,
        GameTypeCell.FACEBOOK, GameTypeCell.TELEGRAM, GameTypeCell.DISCORD, GameTypeCell.TWITCH,
        -> CellKind.Social
        GameTypeCell.CHANCE -> CellKind.Chance
        GameTypeCell.HACKER, GameTypeCell.BLOCK_CONTENT, GameTypeCell.BLOCK_PLAYER, GameTypeCell.BROKEN_ROUTER,
        -> CellKind.Danger
        GameTypeCell.VPN -> CellKind.Shield
        GameTypeCell.OCCUPIED, GameTypeCell.COMMON -> CellKind.Empty
    }

internal fun IconSet.forCell(type: GameTypeCell): ImageVector? =
    when (type) {
        GameTypeCell.START -> start
        GameTypeCell.TIKTOK -> tiktok
        GameTypeCell.YOUTUBE -> youtube
        GameTypeCell.FACEBOOK, GameTypeCell.INSTAGRAM, GameTypeCell.DISCORD, GameTypeCell.TELEGRAM -> facebook
        GameTypeCell.WHATSAPP -> whatsapp
        GameTypeCell.TWITCH -> youtube
        GameTypeCell.CHANCE -> chance
        GameTypeCell.HACKER -> hacker
        GameTypeCell.VPN -> vpn
        GameTypeCell.BLOCK_PLAYER -> blockPlayer
        GameTypeCell.BLOCK_CONTENT -> blockContent
        GameTypeCell.BROKEN_ROUTER -> brokenRouter
        GameTypeCell.OCCUPIED, GameTypeCell.COMMON -> null
    }

// ---------- sample content: real strings and board, made-up players ----------

/** Each player colour also gets its own shape, so pawns never rely on colour alone. */
internal enum class Token { Hexagon, Triangle, Circle, Diamond, Square }

internal data class MockPlayer(
    val name: String,
    val color: Color,
    val token: Token,
    @param:DrawableRes val avatar: Int,
    val points: Int,
    val cell: Int,
)

/** Same order as PlayerColorUtils: purple, red, green, yellow, blue. */
internal val mockPalette =
    listOf(
        PlayerPurple to Token.Hexagon,
        PlayerRed to Token.Triangle,
        PlayerGreen to Token.Circle,
        PlayerYellow to Token.Diamond,
        PlayerBlue to Token.Square,
    )

internal val mockPlayers =
    listOf(
        MockPlayer("Bea", PlayerPurple, Token.Hexagon, R.drawable.avatar_female_2, points = 95, cell = 26),
        MockPlayer("Ciro", PlayerRed, Token.Triangle, R.drawable.avatar_male_1, points = 80, cell = 29),
        MockPlayer("Ada", PlayerGreen, Token.Circle, R.drawable.avatar_female_1, points = 120, cell = 9),
        MockPlayer("Dario", PlayerYellow, Token.Diamond, R.drawable.avatar_male_2, points = 60, cell = 29),
    )

internal const val MOCK_ME = 2
internal const val MOCK_DICE = 4
internal const val MOCK_TOTAL_POINTS = 1240
internal const val MOCK_LOBBY = "K7Q2"

/** Cells the current player crosses with the dice roll, destination last. */
internal val mockRoute: List<Int> =
    PERIMETER_PATH.indexOf(mockPlayers[MOCK_ME].cell).let { from ->
        (1..MOCK_DICE).map { PERIMETER_PATH[(from + it) % PERIMETER_PATH.size] }
    }

internal val mockApps = listOf("TikTok" to 9.5, "YouTube" to 6.2, "WhatsApp" to 4.8)

internal data class MockMatch(
    val date: LocalDateTime,
    val points: Int,
    val won: Boolean,
)

internal val mockMatches =
    listOf(
        MockMatch(LocalDateTime.of(2026, 12, 6, 18, 40), points = 140, won = true),
        MockMatch(LocalDateTime.of(2026, 12, 3, 21, 15), points = 85, won = false),
        MockMatch(LocalDateTime.of(2026, 11, 29, 17, 5), points = 120, won = true),
    )
