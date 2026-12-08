package com.unibo.cyberopoli.design

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.unibo.cyberopoli.R
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/** Near-black with a hint of purple: Sala giochi's outline ink. */
internal val ink = Color(0xFF14091F)

// ---------- backgrounds ----------
@Composable
internal fun DirectionBackground(modifier: Modifier = Modifier) {
    val s = MaterialTheme.colorScheme
    val dark = LocalIsDark.current
    when (LocalDirection.current) {
        Direction.Circuito -> Box(modifier.fillMaxSize().background(s.surface))
        Direction.SalaGiochi ->
            Box(
                modifier
                    .fillMaxSize()
                    .background(s.surface)
                    .drawBehind {
                        drawRect(
                            Brush.radialGradient(
                                listOf(s.primary.copy(alpha = if (dark) 0.22f else 0.10f), Color.Transparent),
                                center = Offset(size.width * 0.5f, 0f),
                                radius = size.width,
                            ),
                        )
                    },
            )
        Direction.Schermo -> Box(modifier.fillMaxSize().background(wallpaper()))
    }
}

/** Schermo's wallpaper: the one gradient of the direction, because a phone has one. */
@Composable
internal fun wallpaper(strength: Float = 0.5f): Brush {
    val s = MaterialTheme.colorScheme
    return Brush.linearGradient(
        listOf(
            lerp(s.surface, s.primaryContainer, strength),
            lerp(s.surface, s.secondaryContainer, strength),
            lerp(s.surface, s.tertiaryContainer, strength * 0.8f),
        ),
        start = Offset.Zero,
        end = Offset.Infinite,
    )
}

/** Copper traces with vias, the Circuito motif; points are fractions of the area. */
internal fun DrawScope.traces(
    lines: List<List<Offset>>,
    color: Color,
    width: Dp = 1.5.dp,
) {
    val stroke = width.toPx()
    lines.forEach { line ->
        val path = Path()
        line.forEachIndexed { i, p ->
            val x = p.x * size.width
            val y = p.y * size.height
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path, color, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
        line.last().let { end ->
            val c = Offset(end.x * size.width, end.y * size.height)
            drawCircle(color, radius = stroke * 2.2f, center = c, style = Stroke(stroke))
        }
    }
}

// ---------- brand ----------
@Composable
internal fun Wordmark(modifier: Modifier = Modifier) {
    val s = MaterialTheme.colorScheme
    val dark = LocalIsDark.current
    val name = stringResource(R.string.app_name)
    when (LocalDirection.current) {
        Direction.Circuito ->
            Text(
                name,
                modifier = modifier,
                style =
                    MaterialTheme.typography.headlineSmall.copy(color = s.primary),
            )
        Direction.SalaGiochi ->
            Text(
                name,
                modifier = modifier,
                style =
                    MaterialTheme.typography.headlineSmall.copy(
                        color = if (dark) lerp(s.primary, Color.White, 0.55f) else s.primary,
                        shadow = Shadow(s.primary.copy(alpha = if (dark) 0.95f else 0.35f), blurRadius = if (dark) 26f else 8f),
                    ),
            )
        Direction.Schermo ->
            Row(modifier, verticalAlignment = Alignment.CenterVertically) {
                MascotAppIcon(size = 34.dp)
                Spacer(Modifier.width(10.dp))
                Text(name, style = MaterialTheme.typography.titleLarge, color = s.onSurface)
            }
    }
}

// ---------- mascot ----------
private fun duotone(
    shadow: Color,
    light: Color,
): ColorFilter {
    val dr = light.red - shadow.red
    val dg = light.green - shadow.green
    val db = light.blue - shadow.blue
    return ColorFilter.colorMatrix(
        ColorMatrix(
            floatArrayOf(
                0.2126f * dr,
                0.7152f * dr,
                0.0722f * dr,
                0f,
                shadow.red * 255f,
                0.2126f * dg,
                0.7152f * dg,
                0.0722f * dg,
                0f,
                shadow.green * 255f,
                0.2126f * db,
                0.7152f * db,
                0.0722f * db,
                0f,
                shadow.blue * 255f,
                0f,
                0f,
                0f,
                1f,
                0f,
            ),
        ),
    )
}

/** The masked gentleman, treated per direction: silkscreen duotone, neon sticker, or app icon. */
@Composable
internal fun MascotArt(modifier: Modifier = Modifier) {
    val s = MaterialTheme.colorScheme
    val dark = LocalIsDark.current
    val painter = painterResource(R.drawable.logo)
    when (LocalDirection.current) {
        Direction.Circuito ->
            Image(
                painter,
                contentDescription = null,
                modifier = modifier,
                colorFilter =
                    if (dark) duotone(s.primaryContainer, s.primary) else duotone(s.onPrimaryContainer, s.primaryContainer),
            )
        Direction.SalaGiochi -> {
            val outline = if (dark) s.primary else s.primary
            Canvas(modifier) {
                val step = 2.5.dp.toPx()
                if (dark) {
                    repeat(16) { i ->
                        val a = i * Math.PI / 8
                        translate((cos(a) * step * 3).toFloat(), (sin(a) * step * 3).toFloat()) {
                            with(painter) { draw(size, alpha = 0.10f, colorFilter = ColorFilter.tint(outline, BlendMode.SrcIn)) }
                        }
                    }
                }
                repeat(16) { i ->
                    val a = i * Math.PI / 8
                    translate((cos(a) * step).toFloat(), (sin(a) * step).toFloat()) {
                        with(painter) { draw(size, colorFilter = ColorFilter.tint(outline, BlendMode.SrcIn)) }
                    }
                }
                with(painter) { draw(size) }
            }
        }
        Direction.Schermo -> Image(painter, contentDescription = null, modifier = modifier)
    }
}

/** The mascot's face cropped into an app-icon squircle (Schermo). */
@Composable
internal fun MascotAppIcon(
    size: Dp,
    modifier: Modifier = Modifier,
) {
    val s = MaterialTheme.colorScheme
    Box(
        modifier
            .size(size)
            .clip(RoundedCornerShape(percent = 28))
            .background(Brush.linearGradient(listOf(s.primaryContainer, s.secondaryContainer))),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painterResource(R.drawable.logo),
            contentDescription = null,
            modifier = Modifier.requiredSize(size * 2.6f).offset(y = size * 0.66f),
        )
    }
}

// ---------- actions ----------
@Composable
internal fun PrimaryAction(
    text: String,
    icon: ImageVector?,
    modifier: Modifier = Modifier,
) {
    val s = MaterialTheme.colorScheme
    val dark = LocalIsDark.current
    val label = MaterialTheme.typography.labelLarge.copy(fontSize = 17.sp)
    when (LocalDirection.current) {
        Direction.Circuito -> {
            val shape = CutCornerShape(topStart = 14.dp, bottomEnd = 14.dp)
            Button(
                onClick = {},
                modifier =
                    modifier
                        .heightIn(min = 56.dp)
                        .then(if (dark) Modifier.shadow(16.dp, shape, ambientColor = s.primary, spotColor = s.primary) else Modifier),
                shape = shape,
                colors = ButtonDefaults.buttonColors(containerColor = s.primary, contentColor = s.onPrimary),
            ) { ActionContent(text, icon, label) }
        }
        Direction.SalaGiochi -> {
            // A physical arcade button: a darker plinth under the face.
            val plinth = lerp(s.primary, Color.Black, 0.45f)
            Box(
                modifier
                    .height(64.dp)
                    .then(if (dark) Modifier.shadow(18.dp, CircleShape, ambientColor = s.primary, spotColor = s.primary) else Modifier),
            ) {
                Box(Modifier.fillMaxSize().padding(top = 6.dp).background(plinth, CircleShape))
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .background(s.primary, CircleShape)
                        .border(2.dp, lerp(s.primary, Color.White, 0.35f), CircleShape),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ActionContent(text, icon, label.copy(color = s.onPrimary), tint = s.onPrimary)
                }
            }
        }
        Direction.Schermo ->
            Button(
                onClick = {},
                modifier = modifier.heightIn(min = 56.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = s.primary, contentColor = s.onPrimary),
            ) { ActionContent(text, icon, label) }
    }
}

@Composable
private fun ActionContent(
    text: String,
    icon: ImageVector?,
    style: TextStyle,
    tint: Color? = null,
) {
    if (icon != null) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(22.dp), tint = tint ?: LocalContentColor.current)
        Spacer(Modifier.width(10.dp))
    }
    Text(text, style = style, maxLines = 1, overflow = TextOverflow.Ellipsis)
}

internal fun secondaryShape(direction: Direction): Shape =
    when (direction) {
        Direction.Circuito -> CutCornerShape(topStart = 10.dp, bottomEnd = 10.dp)
        Direction.SalaGiochi, Direction.Schermo -> CircleShape
    }

@Composable
internal fun SecondaryAction(
    text: String,
    modifier: Modifier = Modifier,
) {
    val s = MaterialTheme.colorScheme
    val direction = LocalDirection.current
    val sala = direction == Direction.SalaGiochi
    OutlinedButton(
        onClick = {},
        modifier = modifier.heightIn(min = 48.dp),
        shape = secondaryShape(direction),
        border = if (sala) BorderStroke(2.dp, s.secondary) else BorderStroke(1.dp, s.outline),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = if (sala) s.secondary else s.primary),
        contentPadding = PaddingValues(horizontal = 16.dp),
    ) { Text(text, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis) }
}

@Composable
internal fun DestructiveAction(
    text: String,
    modifier: Modifier = Modifier,
) {
    val s = MaterialTheme.colorScheme
    Button(
        onClick = {},
        modifier = modifier.heightIn(min = 48.dp),
        shape = secondaryShape(LocalDirection.current),
        colors = ButtonDefaults.buttonColors(containerColor = s.error, contentColor = s.onError),
        contentPadding = PaddingValues(horizontal = 16.dp),
    ) { Text(text, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis) }
}

// ---------- containers ----------
@Composable
internal fun Section(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val s = MaterialTheme.colorScheme
    val direction = LocalDirection.current
    val shape = if (direction == Direction.Circuito) MaterialTheme.shapes.medium else MaterialTheme.shapes.large
    val color =
        when (direction) {
            Direction.Circuito -> s.surfaceContainerLow
            Direction.SalaGiochi -> s.surfaceContainer
            Direction.Schermo -> s.surfaceContainerLowest.copy(alpha = 0.88f)
        }
    val border =
        when (direction) {
            Direction.Circuito -> BorderStroke(1.dp, s.outlineVariant)
            Direction.SalaGiochi -> BorderStroke(2.dp, s.outlineVariant)
            Direction.Schermo -> null
        }
    Surface(modifier.fillMaxWidth(), shape = shape, color = color, border = border) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = s.onSurface)
            content()
        }
    }
}

@Composable
internal fun UsageBar(
    fraction: Float,
    modifier: Modifier = Modifier,
) {
    val s = MaterialTheme.colorScheme
    when (LocalDirection.current) {
        Direction.Circuito ->
            Canvas(modifier.fillMaxWidth().height(10.dp)) {
                val segments = 24
                val gap = 2.dp.toPx()
                val w = (size.width - gap * (segments - 1)) / segments
                val lit = (fraction * segments).roundToInt()
                repeat(segments) { i ->
                    drawRect(
                        if (i < lit) s.primary else s.outlineVariant.copy(alpha = 0.55f),
                        topLeft = Offset(i * (w + gap), 0f),
                        size = Size(w, size.height),
                    )
                }
            }
        Direction.SalaGiochi ->
            Box(modifier.fillMaxWidth().height(14.dp).background(s.surfaceContainerHighest, CircleShape)) {
                Box(Modifier.fillMaxWidth(fraction).fillMaxHeight().background(s.secondary, CircleShape))
            }
        Direction.Schermo ->
            Box(modifier.fillMaxWidth().height(8.dp).background(s.surfaceContainerHigh, CircleShape)) {
                Box(Modifier.fillMaxWidth(fraction).fillMaxHeight().background(s.primary, CircleShape))
            }
    }
}

@Composable
internal fun ResultChip(won: Boolean) {
    val s = MaterialTheme.colorScheme
    val icons = iconsFor(LocalDirection.current)
    val container = if (won) s.primaryContainer else s.errorContainer
    val content = if (won) s.onPrimaryContainer else s.onErrorContainer
    val shape = if (LocalDirection.current == Direction.Circuito) CutCornerShape(5.dp) else CircleShape
    Row(
        Modifier.background(container, shape).padding(start = 8.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(if (won) icons.win else icons.loss, contentDescription = null, tint = content, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text(stringResource(if (won) R.string.win else R.string.loss), style = MaterialTheme.typography.labelLarge, color = content)
    }
}

// ---------- players ----------
private fun tokenPath(
    token: Token,
    size: Size,
    inset: Float,
): Path {
    val l = inset
    val t = inset
    val r = size.width - inset
    val b = size.height - inset
    val cx = size.width / 2
    val cy = size.height / 2
    val rad = (r - l) / 2
    return Path().apply {
        when (token) {
            Token.Circle -> addOval(Rect(l, t, r, b))
            Token.Square -> {
                val k = rad * 0.12f
                addRoundRect(RoundRect(l + k, t + k, r - k, b - k, CornerRadius(rad * 0.22f)))
            }
            Token.Diamond -> {
                moveTo(cx, t)
                lineTo(r, cy)
                lineTo(cx, b)
                lineTo(l, cy)
                close()
            }
            Token.Triangle -> {
                moveTo(cx, t)
                lineTo(r, b - rad * 0.08f)
                lineTo(l, b - rad * 0.08f)
                close()
            }
            Token.Hexagon -> {
                repeat(6) { i ->
                    val a = Math.toRadians(-90.0 + 60 * i)
                    val x = cx + rad * cos(a).toFloat()
                    val y = cy + rad * sin(a).toFloat()
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
            }
        }
    }
}

/** A player's pawn in 2D: colour plus shape, ringed in the text colour so light and dark pawns both stand out. */
@Composable
internal fun TokenGlyph(
    token: Token,
    color: Color,
    size: Dp,
    modifier: Modifier = Modifier,
    highlight: Boolean = false,
) {
    val ring = MaterialTheme.colorScheme.onSurface
    val direction = LocalDirection.current
    Canvas(modifier.size(size)) {
        val ringWidth = (if (direction == Direction.SalaGiochi) 2.5.dp else 2.dp).toPx()
        val path = tokenPath(token, this.size, inset = ringWidth)
        if (highlight) {
            drawPath(path, color.copy(alpha = 0.30f), style = Stroke(ringWidth * 7, join = StrokeJoin.Round))
        }
        drawPath(path, ring, style = Stroke(ringWidth * 2, join = StrokeJoin.Round))
        drawPath(path, color)
        if (direction == Direction.SalaGiochi) {
            drawCircle(
                Color.White.copy(alpha = 0.6f),
                radius = this.size.minDimension * 0.09f,
                center = Offset(this.size.width * 0.4f, this.size.height * 0.38f),
            )
        }
    }
}

internal fun avatarShape(direction: Direction): Shape =
    when (direction) {
        Direction.Circuito -> CutCornerShape(percent = 22)
        Direction.SalaGiochi -> CircleShape
        Direction.Schermo -> RoundedCornerShape(percent = 28)
    }

@Composable
internal fun Avatar(
    @DrawableRes res: Int,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    val shape = avatarShape(LocalDirection.current)
    Image(
        painterResource(res),
        contentDescription = null,
        modifier = modifier.size(size).clip(shape).background(MaterialTheme.colorScheme.surfaceContainerHighest, shape),
        contentScale = ContentScale.Crop,
    )
}

// ---------- dice ----------
private fun pips(value: Int): List<Offset> {
    val lo = 0.27f
    val mid = 0.5f
    val hi = 0.73f
    return when (value) {
        1 -> listOf(Offset(mid, mid))
        2 -> listOf(Offset(lo, lo), Offset(hi, hi))
        3 -> listOf(Offset(lo, lo), Offset(mid, mid), Offset(hi, hi))
        4 -> listOf(Offset(lo, lo), Offset(hi, lo), Offset(lo, hi), Offset(hi, hi))
        5 -> listOf(Offset(lo, lo), Offset(hi, lo), Offset(mid, mid), Offset(lo, hi), Offset(hi, hi))
        else -> listOf(Offset(lo, lo), Offset(hi, lo), Offset(lo, mid), Offset(hi, mid), Offset(lo, hi), Offset(hi, hi))
    }
}

@Composable
internal fun DiceFace(
    value: Int,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    val s = MaterialTheme.colorScheme
    val dark = LocalIsDark.current
    when (LocalDirection.current) {
        Direction.Circuito ->
            // The die is a chip: copper pins, a chamfered package, LED pips.
            Canvas(modifier.size(size)) {
                val pin = this.size.width * 0.09f
                repeat(4) { i ->
                    val y = this.size.height * (0.2f + i * 0.2f)
                    drawRect(s.secondary, Offset(0f, y - pin * 0.35f), Size(pin, pin * 0.7f))
                    drawRect(s.secondary, Offset(this.size.width - pin, y - pin * 0.35f), Size(pin, pin * 0.7f))
                }
                val body = Size(this.size.width - pin * 2, this.size.height)
                val cut = body.width * 0.16f
                val chip =
                    Path().apply {
                        moveTo(pin + cut, 0f)
                        lineTo(pin + body.width, 0f)
                        lineTo(pin + body.width, body.height - cut)
                        lineTo(pin + body.width - cut, body.height)
                        lineTo(pin, body.height)
                        lineTo(pin, cut)
                        close()
                    }
                drawPath(chip, s.surfaceContainerHighest)
                drawPath(chip, s.outline, style = Stroke(1.5.dp.toPx()))
                val r = body.width * 0.075f
                pips(value).forEach { p ->
                    val c = Offset(pin + p.x * body.width, p.y * body.height)
                    if (dark) drawCircle(s.primary.copy(alpha = 0.28f), r * 2.4f, c)
                    drawCircle(s.primary, r, c)
                }
            }
        Direction.SalaGiochi -> {
            val pip = if (dark) s.primaryContainer else s.primary
            Box(modifier.size(size).rotate(-8f)) {
                Box(Modifier.fillMaxSize().padding(top = 6.dp).background(lerp(s.primary, Color.Black, 0.5f), RoundedCornerShape(22)))
                Canvas(
                    Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.93f)
                        .background(Color.White, RoundedCornerShape(22))
                        .border(2.5.dp, ink, RoundedCornerShape(22)),
                ) {
                    pips(value).forEach { p ->
                        drawCircle(pip, this.size.width * 0.085f, Offset(p.x * this.size.width, p.y * this.size.height))
                    }
                }
            }
        }
        Direction.Schermo ->
            Canvas(modifier.size(size).background(s.primaryContainer, RoundedCornerShape(26))) {
                pips(value).forEach { p ->
                    drawCircle(s.onPrimaryContainer, this.size.width * 0.08f, Offset(p.x * this.size.width, p.y * this.size.height))
                }
            }
    }
}

// ---------- navigation ----------
@Composable
internal fun MockNavBar(selected: Int) {
    val s = MaterialTheme.colorScheme
    val direction = LocalDirection.current
    val icons = iconsFor(direction)
    val items =
        listOf(
            R.string.home to icons.home,
            R.string.ranking to icons.ranking,
            R.string.scan to icons.scan,
            R.string.profile to icons.profile,
            R.string.settings to icons.settings,
        )
    val container: Color
    val indicator: Color
    val selectedIcon: Color
    val selectedText: Color
    when (direction) {
        Direction.Circuito -> {
            container = s.surfaceContainerLow
            indicator = s.primaryContainer
            selectedIcon = s.onPrimaryContainer
            selectedText = s.primary
        }
        Direction.SalaGiochi -> {
            container = s.surfaceContainer
            indicator = s.primary
            selectedIcon = s.onPrimary
            selectedText = s.primary
        }
        Direction.Schermo -> {
            container = s.surfaceContainerLowest.copy(alpha = 0.92f)
            indicator = s.secondaryContainer
            selectedIcon = s.onSecondaryContainer
            selectedText = s.onSurface
        }
    }
    NavigationBar(
        modifier =
            Modifier.drawBehind {
                if (direction == Direction.Circuito) drawLine(s.outlineVariant, Offset.Zero, Offset(size.width, 0f), 1.dp.toPx())
            },
        containerColor = container,
        tonalElevation = 0.dp,
        windowInsets = WindowInsets(0),
    ) {
        items.forEachIndexed { i, (label, icon) ->
            NavigationBarItem(
                selected = i == selected,
                onClick = {},
                icon = { Icon(icon, contentDescription = null) },
                label = { Text(stringResource(label), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                colors =
                    NavigationBarItemDefaults.colors(
                        selectedIconColor = selectedIcon,
                        selectedTextColor = selectedText,
                        indicatorColor = indicator,
                        unselectedIconColor = s.onSurfaceVariant,
                        unselectedTextColor = s.onSurfaceVariant,
                    ),
            )
        }
    }
}
