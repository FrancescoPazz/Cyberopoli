package com.unibo.cyberopoli.ui.screens.lobby.view.composables

import android.content.ClipData
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.ui.components.Section
import com.unibo.cyberopoli.ui.theme.Rubik
import kotlinx.coroutines.launch

/** The code the other players type to join, large enough to be read across the table. */
@Composable
fun LobbyCode(
    code: String,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    val label = stringResource(R.string.lobby_code)
    val copied = stringResource(R.string.code_copied)

    // Codes are case sensitive, and Bungee draws lowercase letters as capitals: those codes are written in Rubik.
    val sign = MaterialTheme.typography.displaySmall
    val style = if (code == code.uppercase()) sign else sign.copy(fontFamily = Rubik, fontWeight = FontWeight.Bold)

    Section(modifier, title = label) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                code,
                style = style,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.weight(1f),
            )
            IconButton(
                onClick = {
                    scope.launch {
                        clipboard.setClipEntry(ClipEntry(ClipData.newPlainText(label, code)))
                        // From Android 13 the system confirms the copy by itself.
                        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                            Toast.makeText(context, copied, Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                modifier = Modifier.size(48.dp),
            ) {
                Icon(Icons.Filled.ContentCopy, contentDescription = stringResource(R.string.copy_code))
            }
        }
    }
}
