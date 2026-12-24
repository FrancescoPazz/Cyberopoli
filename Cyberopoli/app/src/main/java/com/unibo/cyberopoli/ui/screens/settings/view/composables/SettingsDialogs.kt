package com.unibo.cyberopoli.ui.screens.settings.view.composables

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.data.models.settings.cyberopoliInstructions
import com.unibo.cyberopoli.ui.components.CyberOutlinedButton

@Composable
fun LogoutDialog(
    onLogout: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.logout_confirm), style = MaterialTheme.typography.titleLarge) },
        text = { Text(stringResource(R.string.logout_desc)) },
        confirmButton = { TextButton(onClick = onLogout) { Text(stringResource(R.string.logout)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
fun LanguageDialog(onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = {},
        title = { Text(stringResource(R.string.choose_language_confirm), style = MaterialTheme.typography.titleLarge) },
        text = { Text(stringResource(R.string.choose_language_confirm_desc)) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(stringResource(R.string.ok)) } },
        properties = DialogProperties(dismissOnClickOutside = false, dismissOnBackPress = false),
    )
}

/** The rules of the game, a page at a time; the text scrolls and the buttons stay in view. */
@Composable
fun RulesDialog(onDismiss: () -> Unit) {
    val pages = cyberopoliInstructions(LocalContext.current)
    var page by remember { mutableIntStateOf(0) }
    val isLast = page == pages.lastIndex

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                pages[page].first,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(pages[page].second, Modifier.weight(1f, fill = false).verticalScroll(remember(page) { ScrollState(0) }))
                PageDots(page, pages.size)
            }
        },
        confirmButton = {
            Button(onClick = { if (isLast) onDismiss() else page++ }, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(if (isLast) R.string.close else R.string.next))
            }
        },
        dismissButton = {
            if (page > 0) CyberOutlinedButton(onClick = { page-- }) { Text(stringResource(R.string.back)) }
        },
    )
}

@Composable
private fun PageDots(
    current: Int,
    count: Int,
) {
    val colors = MaterialTheme.colorScheme
    val description = stringResource(R.string.page_of, current + 1, count)
    Row(
        Modifier.fillMaxWidth().semantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
    ) {
        repeat(count) { index ->
            Box(Modifier.size(8.dp).background(if (index == current) colors.primary else colors.outlineVariant, CircleShape))
        }
    }
}
