package com.unibo.cyberopoli.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.ui.theme.CyberopoliTheme
import com.unibo.cyberopoli.ui.theme.isDark

private val PlinthHeight = 6.dp

// The face's edge is primary lit towards white, the plinth primary shaded towards black.
private const val EDGE_LIGHT = 0.35f
private const val PLINTH_SHADE = 0.45f

/** The main action of a screen: a pill face on a darker plinth, which sinks 4 dp while pressed. */
@Composable
fun ArcadeButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: Painter? = null,
    enabled: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val focused by interaction.collectIsFocusedAsState()
    val sink by animateDpAsState(
        targetValue = if (pressed) 4.dp else 0.dp,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "arcadeSink",
    )
    val content = if (enabled) colors.onPrimary else colors.onSurface.copy(alpha = 0.38f)
    val edge =
        when {
            focused -> colors.secondary
            enabled -> lerp(colors.primary, Color.White, EDGE_LIGHT)
            else -> Color.Transparent
        }

    Box(
        modifier
            .fillMaxWidth()
            .then(
                if (enabled && colors.isDark) {
                    Modifier.shadow(18.dp, CircleShape, ambientColor = colors.primary, spotColor = colors.primary)
                } else {
                    Modifier
                },
            ).clickable(interactionSource = interaction, indication = null, enabled = enabled, role = Role.Button, onClick = onClick),
    ) {
        if (enabled) {
            Box(
                Modifier
                    .matchParentSize()
                    .padding(top = PlinthHeight)
                    .background(lerp(colors.primary, Color.Black, PLINTH_SHADE), CircleShape),
            )
        }
        Row(
            Modifier
                .padding(bottom = PlinthHeight)
                .offset { IntOffset(0, sink.roundToPx()) }
                .fillMaxWidth()
                .heightIn(min = 58.dp)
                .background(if (enabled) colors.primary else colors.surfaceContainerHighest, CircleShape)
                .border(if (focused) 3.dp else 2.dp, edge, CircleShape)
                .padding(horizontal = 24.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(10.dp))
            }
            Text(text, color = content, style = ArcadeLabel, textAlign = TextAlign.Center)
        }
    }
}

private val ArcadeLabel
    @Composable get() = MaterialTheme.typography.labelLarge.copy(fontSize = 17.sp, lineHeight = 24.sp)

@PreviewLightDark
@Composable
internal fun ArcadeButtonPreview() {
    CyberopoliTheme {
        Surface {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                ArcadeButton(stringResource(R.string.roll_dice), {}, icon = painterResource(R.drawable.ic_dice))
                ArcadeButton(stringResource(R.string.wait_your_turn), {}, icon = painterResource(R.drawable.ic_stop_hand), enabled = false)
            }
        }
    }
}
