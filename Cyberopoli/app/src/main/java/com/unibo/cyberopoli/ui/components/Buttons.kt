package com.unibo.cyberopoli.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.ui.theme.CyberopoliTheme

/** The padding of buttons with an icon, or two to a row. */
val TightButtonPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)

/** A secondary action: secondary text in a 2 dp secondary border. */
@Composable
fun CyberOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit,
) {
    val color = MaterialTheme.colorScheme.secondary
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        enabled = enabled,
        border = if (enabled) BorderStroke(2.dp, color) else ButtonDefaults.outlinedButtonBorder(enabled = false),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = color),
        contentPadding = contentPadding,
        content = content,
    )
}

/** The icon and the text inside a button. */
@Composable
fun IconLabel(
    icon: ImageVector,
    text: String,
) {
    Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
    Spacer(Modifier.width(8.dp))
    Text(text, textAlign = TextAlign.Center)
}

@PreviewLightDark
@Composable
internal fun ButtonsPreview() {
    CyberopoliTheme {
        Surface {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {}, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(stringResource(R.string.login)) }
                CyberOutlinedButton(onClick = {}, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.exit)) }
                CyberOutlinedButton(onClick = {}, contentPadding = TightButtonPadding) {
                    IconLabel(Icons.Filled.Autorenew, stringResource(R.string.change_avatar))
                }
            }
        }
    }
}
