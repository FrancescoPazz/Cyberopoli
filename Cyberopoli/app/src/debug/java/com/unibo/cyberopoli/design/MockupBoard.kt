package com.unibo.cyberopoli.design

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.data.models.game.BOARD_COLS
import com.unibo.cyberopoli.data.models.game.GameTypeCell
import com.unibo.cyberopoli.data.models.game.PERIMETER_CELLS
import com.unibo.cyberopoli.data.models.game.PERIMETER_PATH

private val bulbWarm = Color(0xFFFFE08A)
private val bulbDay = Color(0xFFE0A100)

private class Accent(
    val color: Color,
    val on: Color,
    val container: Color,
    val onContainer: Color,
)

@Composable
private fun accentOf(kind: CellKind): Accent {
    val s = MaterialTheme.colorScheme
    return when (kind) {
        CellKind.Start, CellKind.Shield -> Accent(s.primary, s.onPrimary, s.primaryContainer, s.onPrimaryContainer)
        CellKind.Social -> Accent(s.secondary, s.onSecondary, s.secondaryContainer, s.onSecondaryContainer)
        CellKind.Chance -> Accent(s.tertiary, s.onTertiary, s.tertiaryContainer, s.onTertiaryContainer)
        CellKind.Danger -> Accent(s.error, s.onError, s.errorContainer, s.onErrorContainer)
        CellKind.Empty -> Accent(s.outline, s.surface, s.surfaceContainerHigh, s.onSurface)
    }
}

/** The 7×7 board from BoardConfig: the path ring, a frame around it and the dice in the middle. */
@Composable
internal fun MockBoard(modifier: Modifier = Modifier) {
    val direction = LocalDirection.current
    val s = MaterialTheme.colorScheme
    val dark = LocalIsDark.current
    val icons = iconsFor(direction)
    val me = mockPlayers[MOCK_ME]
    BoxWithConstraints(modifier.aspectRatio(1f)) {
        val cell = maxWidth / BOARD_COLS
        when (direction) {
            Direction.Circuito -> {
                val shape = CutCornerShape(topStart = 22.dp, bottomEnd = 22.dp)
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(if (dark) s.surfaceContainerLowest else s.surfaceContainerLow, shape)
                        .border(1.dp, s.outlineVariant, shape),
                )
            }
            Direction.SalaGiochi -> {
                val shape = RoundedCornerShape(30.dp)
                Box(
                    Modifier
                        .fillMaxSize()
                        .then(if (dark) Modifier.shadow(20.dp, shape, ambientColor = s.primary, spotColor = s.primary) else Modifier)
                        .background(s.surfaceContainerLowest, shape)
                        .border(3.dp, if (dark) s.primary else ink, shape),
                )
            }
            Direction.Schermo -> {
                val shape = RoundedCornerShape(34.dp)
                Box(
                    Modifier
                        .fillMaxSize()
                        .clip(shape)
                        .background(wallpaper(strength = 0.9f))
                        .border(1.dp, s.outlineVariant, shape),
                )
            }
        }

        Canvas(Modifier.fillMaxSize()) {
            val c = size.width / BOARD_COLS

            fun center(idx: Int) = Offset((idx % BOARD_COLS + 0.5f) * c, (idx / BOARD_COLS + 0.5f) * c)
            val route = listOf(center(me.cell)) + mockRoute.map(::center)
            when (direction) {
                Direction.Circuito -> circuitOverlay(c, ::center, route, s.secondary, s.primary, dark)
                Direction.SalaGiochi -> marquee(c, if (dark) bulbWarm else bulbDay, dim = s.onSurface.copy(alpha = 0.14f), dark)
                Direction.Schermo -> dottedRoute(route, s.primary)
            }
        }

        PERIMETER_PATH.forEach { idx ->
            val type = PERIMETER_CELLS[idx]?.type ?: return@forEach
            Box(Modifier.offset(cell * (idx % BOARD_COLS), cell * (idx / BOARD_COLS)).size(cell)) {
                MockCell(type, cell, onRoute = idx in mockRoute, destination = idx == mockRoute.last(), icons = icons)
            }
        }

        Box(Modifier.offset(cell * 2, cell * 2).size(cell * 3), contentAlignment = Alignment.Center) {
            BoardCenter(cell)
        }

        val corners = listOf(Offset(0f, 0f), Offset(1f, 0f), Offset(0f, 1f), Offset(1f, 1f))
        mockPlayers.groupBy { it.cell }.forEach { (idx, here) ->
            here.forEachIndexed { i, p ->
                val current = p == me
                val size = cell * if (current) 0.40f else 0.34f
                val corner = corners[i]
                val inset = 2.dp
                val x = cell * (idx % BOARD_COLS) + inset + (cell - size - inset * 2) * corner.x
                val y = cell * (idx / BOARD_COLS) + inset + (cell - size - inset * 2) * corner.y
                TokenGlyph(p.token, p.color, size, Modifier.offset(x, y), highlight = current)
            }
        }
    }
}

/** Which way a pin leaves the ring: −1 towards the first edge, 1 towards the last, 0 for inner rows/columns. */
private fun outward(index: Int) =
    when (index) {
        1 -> -1
        BOARD_COLS - 2 -> 1
        else -> 0
    }

private fun DrawScope.circuitOverlay(
    c: Float,
    center: (Int) -> Offset,
    route: List<Offset>,
    copper: Color,
    neon: Color,
    dark: Boolean,
) {
    // the ring itself is one copper trace through every cell
    val ring = Path()
    PERIMETER_PATH.forEachIndexed { i, idx -> center(idx).let { if (i == 0) ring.moveTo(it.x, it.y) else ring.lineTo(it.x, it.y) } }
    ring.close()
    drawPath(ring, copper.copy(alpha = 0.55f), style = Stroke(3.dp.toPx(), join = StrokeJoin.Round))
    // pins out to the frame, ending in vias
    val stroke = 1.5.dp.toPx()
    PERIMETER_PATH.forEach { idx ->
        val r = idx / BOARD_COLS
        val col = idx % BOARD_COLS
        val dx = outward(col)
        val dy = outward(r)
        val from = center(idx)
        val to = Offset(from.x + dx * c * 0.95f, from.y + dy * c * 0.95f)
        drawLine(copper.copy(alpha = 0.45f), from, to, stroke)
        drawCircle(copper.copy(alpha = 0.7f), stroke * 2.4f, to, style = Stroke(stroke))
    }
    // the move: the trace lights up from the pawn to its destination
    val path = Path()
    route.forEachIndexed { i, p -> if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y) }
    if (dark) {
        drawPath(path, neon.copy(alpha = 0.12f), style = Stroke(18.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawPath(path, neon.copy(alpha = 0.25f), style = Stroke(9.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
    drawPath(path, neon, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.marquee(
    c: Float,
    lit: Color,
    dim: Color,
    dark: Boolean,
) {
    // bulbs along the frame, every other one lit, like a cabinet marquee
    val inset = c * 0.5f
    val side = size.width - 2 * inset
    val perSide = 12
    val radius = 3.5.dp.toPx()
    var n = 0
    for (edge in 0 until 4) {
        for (i in 0 until perSide) {
            val t = i * side / perSide
            val p =
                when (edge) {
                    0 -> Offset(inset + t, inset)
                    1 -> Offset(inset + side, inset + t)
                    2 -> Offset(inset + side - t, inset + side)
                    else -> Offset(inset, inset + side - t)
                }
            val on = n % 2 == 0
            if (on && dark) drawCircle(lit.copy(alpha = 0.28f), radius * 2.6f, p)
            drawCircle(if (on) lit else dim, radius, p)
            if (on && !dark) drawCircle(ink.copy(alpha = 0.5f), radius, p, style = Stroke(1.dp.toPx()))
            n++
        }
    }
}

private fun DrawScope.dottedRoute(
    route: List<Offset>,
    color: Color,
) {
    val path = Path()
    route.forEachIndexed { i, p -> if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y) }
    val measure = PathMeasure().apply { setPath(path, false) }
    val step = 10.dp.toPx()
    var d = step
    while (d < measure.length - step / 2) {
        drawCircle(color, 2.6.dp.toPx(), measure.getPosition(d))
        d += step
    }
}

@Composable
private fun MockCell(
    type: GameTypeCell,
    cell: Dp,
    onRoute: Boolean,
    destination: Boolean,
    icons: IconSet,
) {
    val s = MaterialTheme.colorScheme
    val dark = LocalIsDark.current
    val accent = accentOf(kindOf(type))
    val icon = icons.forCell(type) ?: return
    val glyph = cell * 0.44f
    when (LocalDirection.current) {
        Direction.Circuito -> {
            val shape = CutCornerShape(topStart = 7.dp, bottomEnd = 7.dp)
            val lit = destination || onRoute
            val glow = if (destination && dark) Modifier.shadow(14.dp, shape, ambientColor = s.primary, spotColor = s.primary) else Modifier
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(6.dp)
                    .then(glow)
                    .background(if (destination) s.primaryContainer else s.surfaceContainerHigh, shape)
                    .border(if (lit) 2.dp else 1.5.dp, if (lit) s.primary else accent.color.copy(alpha = 0.9f), shape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = if (destination) s.onPrimaryContainer else accent.color,
                    modifier = Modifier.size(glyph),
                )
            }
        }
        Direction.SalaGiochi -> {
            val shape = RoundedCornerShape(12.dp)
            val face =
                when {
                    destination -> accent.color
                    dark -> s.surfaceContainerHigh
                    else -> accent.container
                }
            val tint =
                when {
                    destination -> accent.on
                    dark -> accent.color
                    else -> accent.onContainer
                }
            val rim = if (destination || onRoute) (if (dark) s.primary else ink) else accent.color
            Box(Modifier.fillMaxSize().padding(4.dp)) {
                Box(Modifier.fillMaxSize().padding(top = 4.dp).background(lerp(accent.color, Color.Black, 0.5f), shape))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.9f)
                        .background(face, shape)
                        .border(if (destination || onRoute) 3.dp else 2.dp, rim, shape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(glyph))
                }
            }
        }
        Direction.Schermo -> {
            val shape = RoundedCornerShape(percent = 28)
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(3.dp)
                    .then(if (destination) Modifier.border(2.5.dp, s.onSurface, shape) else Modifier)
                    .padding(3.dp)
                    .clip(shape)
                    .background(Brush.linearGradient(listOf(accent.color, lerp(accent.color, accent.container, 0.35f)))),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = accent.on, modifier = Modifier.size(glyph))
            }
        }
    }
}

@Composable
private fun BoardCenter(cell: Dp) {
    val s = MaterialTheme.colorScheme
    val dark = LocalIsDark.current
    val turn = stringResource(R.string.mock_your_turn)
    val rolled = stringResource(R.string.mock_rolled, MOCK_DICE)
    when (LocalDirection.current) {
        Direction.Circuito ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                DiceFace(MOCK_DICE, cell * 1.3f)
                Spacer(Modifier.height(8.dp))
                Text(turn, style = MaterialTheme.typography.titleLarge, color = s.primary)
                Text(rolled, style = MaterialTheme.typography.bodyMedium, color = s.onSurfaceVariant)
            }
        Direction.SalaGiochi ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                DiceFace(MOCK_DICE, cell * 1.25f)
                Spacer(Modifier.height(10.dp))
                Text(
                    turn,
                    textAlign = TextAlign.Center,
                    style =
                        MaterialTheme.typography.headlineSmall.copy(
                            color = if (dark) lerp(s.secondary, Color.White, 0.3f) else s.secondary,
                            shadow = if (dark) Shadow(s.secondary, blurRadius = 22f) else null,
                        ),
                )
                Text(rolled, style = MaterialTheme.typography.bodyMedium, color = s.onSurfaceVariant)
            }
        Direction.Schermo ->
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = s.surfaceContainerLowest.copy(alpha = 0.92f),
                border = if (dark) BorderStroke(1.dp, s.outlineVariant) else null,
            ) {
                Column(Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    DiceFace(MOCK_DICE, cell * 1.05f)
                    Spacer(Modifier.height(8.dp))
                    Text(turn, style = MaterialTheme.typography.titleMedium, color = s.onSurface)
                    Text(rolled, style = MaterialTheme.typography.bodyMedium, color = s.onSurfaceVariant)
                }
            }
    }
}

/** One chip per player: avatar, pawn, name and points; the player whose turn it is stands out. */
@Composable
internal fun PlayersStrip(modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        mockPlayers.forEach { PlayerChip(it, current = it == mockPlayers[MOCK_ME], modifier = Modifier.weight(1f)) }
    }
}

@Composable
private fun PlayerChip(
    player: MockPlayer,
    current: Boolean,
    modifier: Modifier = Modifier,
) {
    val s = MaterialTheme.colorScheme
    val direction = LocalDirection.current
    val shape = if (direction == Direction.Circuito) MaterialTheme.shapes.small else MaterialTheme.shapes.medium
    val container =
        when {
            current -> s.primaryContainer
            direction == Direction.Schermo -> s.surfaceContainerLowest.copy(alpha = 0.88f)
            else -> s.surfaceContainerHigh
        }
    val border =
        when (direction) {
            Direction.Circuito -> BorderStroke(if (current) 1.5.dp else 1.dp, if (current) s.primary else s.outlineVariant)
            Direction.SalaGiochi -> BorderStroke(2.dp, if (current) s.primary else s.outlineVariant)
            Direction.Schermo -> null
        }
    val content = if (current) s.onPrimaryContainer else s.onSurface
    Surface(modifier, shape = shape, color = container, border = border) {
        Column(Modifier.padding(vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box {
                Avatar(player.avatar, 40.dp)
                TokenGlyph(player.token, player.color, 20.dp, Modifier.align(Alignment.BottomEnd).offset(6.dp, 4.dp))
            }
            Spacer(Modifier.height(6.dp))
            Text(player.name, style = MaterialTheme.typography.labelLarge, color = content, maxLines = 1)
            Text(
                stringResource(R.string.mock_points, player.points),
                style = MaterialTheme.typography.labelMedium,
                color = if (current) content else s.onSurfaceVariant,
            )
        }
    }
}
