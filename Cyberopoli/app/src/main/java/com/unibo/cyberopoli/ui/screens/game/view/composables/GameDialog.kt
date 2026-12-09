package com.unibo.cyberopoli.ui.screens.game.view.composables

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.data.models.game.GameTypeCell
import com.unibo.cyberopoli.ui.theme.CyberopoliTheme

@Composable
fun GameDialog(
    title: String,
    message: String,
    options: List<String> = emptyList(),
    style: DialogStyle = DialogStyle.Choice,
    cellType: GameTypeCell? = null,
    helpTitle: String? = null,
    helpMessage: String? = null,
    onOptionSelected: (Int) -> Unit = {},
    onDismiss: () -> Unit,
) {
    var showHelp by remember { mutableStateOf(false) }

    if (showHelp && helpMessage != null) {
        AlertDialog(
            onDismissRequest = { showHelp = false },
            title = helpTitle?.let { { Text(it) } },
            text = { Text(helpMessage) },
            confirmButton = {
                TextButton(onClick = { showHelp = false }) { Text(stringResource(R.string.ok)) }
            },
        )
    }

    GameDialogFrame(onDismiss) {
        Box(Modifier.fillMaxWidth()) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (helpMessage != null) 48.dp else 0.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                cellType?.let { CellTile(it) }
                Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
            }
            if (helpMessage != null) {
                IconButton(onClick = { showHelp = true }, modifier = Modifier.align(Alignment.TopEnd).size(48.dp)) {
                    Icon(
                        Icons.AutoMirrored.Filled.HelpOutline,
                        contentDescription = stringResource(R.string.help),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
        if (message.isNotEmpty()) {
            Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        }
        if (options.isEmpty()) {
            Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(stringResource(R.string.ok)) }
        } else if (style == DialogStyle.Answers) {
            options.forEachIndexed { index, label ->
                FilledTonalButton(
                    onClick = { onOptionSelected(index) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                ) {
                    Text(label, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Start)
                }
            }
        } else {
            ChoiceButtons(options, onOptionSelected)
        }
    }
}

@Composable
private fun ChoiceButtons(
    options: List<String>,
    onOptionSelected: (Int) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    FlowRow(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEachIndexed { index, label ->
            val modifier = Modifier.heightIn(min = 48.dp)
            if (index == 0) {
                Button(onClick = { onOptionSelected(index) }, modifier = modifier) { Text(label, textAlign = TextAlign.Center) }
            } else {
                OutlinedButton(
                    onClick = { onOptionSelected(index) },
                    modifier = modifier,
                    border = BorderStroke(2.dp, colors.secondary),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.secondary),
                ) { Text(label, textAlign = TextAlign.Center) }
            }
        }
    }
}

/** The pictogram of the cell the dialog comes from, on its category container. */
@Composable
private fun CellTile(type: GameTypeCell) {
    val resource = type.resource ?: return
    val colors = cellColors(type)
    Box(
        Modifier
            .size(48.dp)
            .background(colors.container, MaterialTheme.shapes.small),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(resource), contentDescription = null, tint = colors.onContainer)
    }
}

/** The frame of every game dialog: it grows in from 90% while fading in, and cannot be dismissed by mistake. */
@Composable
internal fun GameDialogFrame(
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties =
            DialogProperties(
                dismissOnClickOutside = false,
                dismissOnBackPress = false,
                usePlatformDefaultWidth = false,
            ),
    ) {
        val visible = remember { MutableTransitionState(false).apply { targetState = true } }
        AnimatedVisibility(
            visibleState = visible,
            enter =
                scaleIn(MaterialTheme.motionScheme.defaultSpatialSpec(), initialScale = 0.9f) +
                    fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()),
        ) {
            Surface(
                modifier = Modifier.padding(24.dp).widthIn(min = 280.dp, max = 560.dp),
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                // Long questions and large text scroll instead of squeezing the answers.
                Column(
                    Modifier.verticalScroll(rememberScrollState()).padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    content = content,
                )
            }
        }
    }
}

// A real question, so the previews show answers of real length.
internal val previewAnswers =
    listOf(
        R.string.chance_question_option_6_1,
        R.string.chance_question_option_6_2,
        R.string.chance_question_option_6_3,
        R.string.chance_question_option_6_4,
    )

@PreviewLightDark
@Composable
internal fun ChoiceDialogPreview() {
    CyberopoliTheme {
        GameDialog(
            title = stringResource(R.string.subscribe),
            message = stringResource(R.string.subscribe_desc, "5"),
            options = listOf(stringResource(R.string.subscribe), stringResource(R.string.turn_pass)),
            cellType = GameTypeCell.YOUTUBE,
            onDismiss = {},
        )
    }
}

@PreviewLightDark
@Composable
internal fun AnswersDialogPreview() {
    CyberopoliTheme {
        GameDialog(
            title = stringResource(R.string.chance_question_title_6),
            message = stringResource(R.string.chance_question_prompt_6),
            options = previewAnswers.map { stringResource(it) },
            style = DialogStyle.Answers,
            cellType = GameTypeCell.CHANCE,
            helpTitle = "?",
            helpMessage = "?",
            onDismiss = {},
        )
    }
}
