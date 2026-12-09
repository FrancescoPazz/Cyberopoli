package com.unibo.cyberopoli.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.ui.theme.CyberopoliTheme

/** The outcome of a match. */
@Composable
fun ResultChip(
    won: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    if (won) {
        StatusChip(Icons.Filled.Check, stringResource(R.string.win), colors.tertiaryContainer, colors.onTertiaryContainer, modifier)
    } else {
        StatusChip(Icons.Filled.Close, stringResource(R.string.loss), colors.errorContainer, colors.onErrorContainer, modifier)
    }
}

/** Whether a player in the lobby is ready to start. */
@Composable
fun ReadyChip(
    ready: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    if (ready) {
        StatusChip(Icons.Filled.Check, stringResource(R.string.ready), colors.tertiaryContainer, colors.onTertiaryContainer, modifier)
    } else {
        StatusChip(
            Icons.Filled.HourglassTop,
            stringResource(R.string.waiting),
            colors.surfaceContainerHighest,
            colors.onSurfaceVariant,
            modifier,
        )
    }
}

// A word and an icon, so the status never depends on colour alone.
@Composable
private fun StatusChip(
    icon: ImageVector,
    text: String,
    container: Color,
    content: Color,
    modifier: Modifier,
) {
    Row(
        modifier
            .background(container, CircleShape)
            .padding(start = 8.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text(text, style = MaterialTheme.typography.labelLarge, color = content)
    }
}

@PreviewLightDark
@Composable
internal fun StatusChipPreview() {
    CyberopoliTheme {
        Surface {
            Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ResultChip(won = true)
                ResultChip(won = false)
                ReadyChip(ready = true)
                ReadyChip(ready = false)
            }
        }
    }
}
