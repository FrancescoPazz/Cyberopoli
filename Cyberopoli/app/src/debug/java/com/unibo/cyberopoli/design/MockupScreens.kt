package com.unibo.cyberopoli.design

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.unibo.cyberopoli.R
import java.text.NumberFormat
import java.time.format.DateTimeFormatter

private val heroTraces =
    listOf(
        listOf(Offset(1f, 0.10f), Offset(0.86f, 0.10f), Offset(0.79f, 0.19f), Offset(0.79f, 0.33f)),
        listOf(Offset(1f, 0.27f), Offset(0.93f, 0.27f), Offset(0.88f, 0.34f), Offset(0.88f, 0.52f)),
        listOf(Offset(1f, 0.58f), Offset(0.95f, 0.58f), Offset(0.91f, 0.63f)),
        listOf(Offset(0.58f, 0f), Offset(0.58f, 0.07f), Offset(0.64f, 0.13f)),
    )

@Composable
private fun locale() = LocalConfiguration.current.locales[0]

// ---------- Home ----------
@Composable
internal fun MockHome() {
    val icons = iconsFor(LocalDirection.current)
    Box(Modifier.fillMaxSize()) {
        DirectionBackground()
        Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            Row(
                Modifier.fillMaxWidth().height(64.dp).padding(start = 16.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Wordmark()
                Spacer(Modifier.weight(1f))
                Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                    Avatar(mockPlayers[MOCK_ME].avatar, 36.dp)
                }
            }
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                HomeHero(icons)
                Section(stringResource(R.string.most_used_apps_week)) {
                    val max = mockApps.maxOf { it.second }
                    mockApps.forEach { (app, hours) -> UsageRow(app, hours, (hours / max).toFloat()) }
                }
                Section(stringResource(R.string.latest_games)) {
                    mockMatches.forEach { MatchRow(it) }
                }
                Spacer(Modifier.height(4.dp))
            }
            MockNavBar(selected = 0)
        }
    }
}

@Composable
private fun HomeHero(icons: IconSet) {
    val s = MaterialTheme.colorScheme
    val dark = LocalIsDark.current
    val welcome = stringResource(R.string.welcome_back_user, mockPlayers[MOCK_ME].name)
    val pointsLabel = stringResource(R.string.internet_points)
    val points = NumberFormat.getIntegerInstance(locale()).format(MOCK_TOTAL_POINTS)
    val newGame = stringResource(R.string.new_game_button)
    when (LocalDirection.current) {
        Direction.Circuito ->
            Surface(shape = MaterialTheme.shapes.large, color = s.surfaceContainer, border = BorderStroke(1.dp, s.outlineVariant)) {
                Box {
                    Canvas(Modifier.matchParentSize()) { traces(heroTraces, s.secondary.copy(alpha = 0.5f)) }
                    Column(Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(welcome, style = MaterialTheme.typography.headlineSmall, color = s.onSurface)
                                Spacer(Modifier.height(14.dp))
                                Text(pointsLabel, style = MaterialTheme.typography.labelMedium, color = s.onSurfaceVariant)
                                Text(points, style = MaterialTheme.typography.displaySmall, color = s.primary)
                            }
                            MascotArt(Modifier.size(136.dp))
                        }
                        Spacer(Modifier.height(16.dp))
                        PrimaryAction(newGame, icons.play, Modifier.fillMaxWidth())
                    }
                }
            }
        Direction.SalaGiochi ->
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = s.surfaceContainer,
                border = BorderStroke(2.dp, if (dark) s.primary else ink),
            ) {
                Column(Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        MascotArt(Modifier.size(132.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(welcome, style = MaterialTheme.typography.titleLarge, color = s.onSurface)
                            Spacer(Modifier.height(10.dp))
                            Text(pointsLabel, style = MaterialTheme.typography.labelMedium, color = s.onSurfaceVariant)
                            Text(
                                points,
                                style =
                                    MaterialTheme.typography.displaySmall.copy(
                                        color = if (dark) lerp(s.secondary, Color.White, 0.25f) else s.secondary,
                                        shadow = if (dark) Shadow(s.secondary, blurRadius = 24f) else null,
                                    ),
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    PrimaryAction(newGame, icons.play, Modifier.fillMaxWidth())
                }
            }
        Direction.Schermo ->
            Surface(shape = MaterialTheme.shapes.extraLarge, color = s.surfaceContainerLowest.copy(alpha = 0.9f)) {
                Column(Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(welcome, style = MaterialTheme.typography.titleLarge, color = s.onSurface)
                            Spacer(Modifier.height(12.dp))
                            Text(points, style = MaterialTheme.typography.displaySmall, color = s.onSurface)
                            Text(pointsLabel, style = MaterialTheme.typography.bodyMedium, color = s.onSurfaceVariant)
                        }
                        MascotArt(Modifier.size(128.dp))
                    }
                    Spacer(Modifier.height(16.dp))
                    PrimaryAction(newGame, icons.play, Modifier.fillMaxWidth())
                }
            }
    }
}

@Composable
private fun UsageRow(
    app: String,
    hours: Double,
    fraction: Float,
) {
    val s = MaterialTheme.colorScheme
    val direction = LocalDirection.current
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (direction == Direction.Schermo) {
                Box(
                    Modifier.size(28.dp).background(s.secondaryContainer, RoundedCornerShape(percent = 28)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(app.take(1), style = MaterialTheme.typography.labelLarge, color = s.onSecondaryContainer)
                }
                Spacer(Modifier.width(10.dp))
            }
            Text(app, style = MaterialTheme.typography.bodyLarge, color = s.onSurface, modifier = Modifier.weight(1f))
            Text(
                stringResource(R.string.mock_hours, NumberFormat.getNumberInstance(locale()).format(hours)),
                style = MaterialTheme.typography.labelLarge,
                color = s.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(6.dp))
        UsageBar(fraction)
    }
}

@Composable
private fun MatchRow(match: MockMatch) {
    val s = MaterialTheme.colorScheme
    val date = DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", locale()).format(match.date)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(date, style = MaterialTheme.typography.titleSmall, color = s.onSurface)
            Text(
                "${stringResource(R.string.internet_points)}: ${match.points}",
                style = MaterialTheme.typography.bodyMedium,
                color = s.onSurfaceVariant,
            )
        }
        ResultChip(match.won)
    }
}

// ---------- Game ----------
@Composable
internal fun MockGame() {
    val s = MaterialTheme.colorScheme
    val direction = LocalDirection.current
    val icons = iconsFor(direction)
    Box(Modifier.fillMaxSize()) {
        DirectionBackground()
        Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            Row(
                Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = {}) { Icon(icons.back, contentDescription = stringResource(R.string.exit)) }
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge, color = s.onSurface)
                    Text(
                        stringResource(R.string.lobby_code_value, MOCK_LOBBY),
                        style = MaterialTheme.typography.bodySmall,
                        color = s.onSurfaceVariant,
                    )
                }
                FilledTonalIconButton(
                    onClick = {},
                    shape = secondaryShape(direction),
                    colors =
                        IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = s.secondaryContainer,
                            contentColor = s.onSecondaryContainer,
                        ),
                ) { Icon(icons.ar, contentDescription = stringResource(R.string.ar_mode)) }
                Spacer(Modifier.width(8.dp))
            }
            PlayersStrip(Modifier.padding(horizontal = 12.dp))
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                MockBoard(Modifier.padding(12.dp))
            }
            val bar =
                when (direction) {
                    Direction.Circuito -> s.surfaceContainerLow
                    Direction.SalaGiochi -> s.surfaceContainer
                    Direction.Schermo -> Color.Transparent
                }
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(bar)
                    .drawBehind {
                        if (direction == Direction.Circuito) drawLine(s.outlineVariant, Offset.Zero, Offset(size.width, 0f), 1.dp.toPx())
                    }.padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                PrimaryAction(stringResource(R.string.move_on), icons.move, Modifier.fillMaxWidth())
            }
        }
    }
}
