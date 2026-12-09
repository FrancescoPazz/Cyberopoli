package com.unibo.cyberopoli.ui.screens.game.view.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.data.models.game.GameDialogData
import com.unibo.cyberopoli.ui.theme.CyberopoliTheme

/** The answers to a question after the choice: the right one and a wrong pick are labelled, not only coloured. */
@Composable
fun QuestionResultDialog(
    data: GameDialogData.QuestionResult,
    onDismiss: () -> Unit,
) {
    GameDialogFrame(onDismiss) {
        Text(
            stringResource(data.titleRes),
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        Text(
            data.messageArgs?.let { args -> stringResource(data.messageRes, *args.toTypedArray()) }
                ?: stringResource(data.messageRes),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            data.optionsRes.forEachIndexed { index, label ->
                AnswerRow(
                    text = stringResource(label),
                    isCorrect = index == data.correctIndex,
                    isWrongPick = index == data.selectedIndex && index != data.correctIndex,
                )
            }
        }
        Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(stringResource(R.string.ok)) }
    }
}

@Composable
private fun AnswerRow(
    text: String,
    isCorrect: Boolean,
    isWrongPick: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    val (container, content) =
        when {
            isCorrect -> colors.tertiaryContainer to colors.onTertiaryContainer
            isWrongPick -> colors.errorContainer to colors.onErrorContainer
            else -> colors.surfaceContainerHighest to colors.onSurface
        }
    Row(
        Modifier
            .fillMaxWidth()
            .background(container, MaterialTheme.shapes.small)
            .padding(12.dp)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isCorrect || isWrongPick) {
            Icon(
                if (isCorrect) Icons.Filled.Check else Icons.Filled.Close,
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.size(12.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(text, style = MaterialTheme.typography.bodyLarge, color = content)
            if (isCorrect) Text(stringResource(R.string.right_answer), style = MaterialTheme.typography.labelMedium, color = content)
            if (isWrongPick) Text(stringResource(R.string.your_answer), style = MaterialTheme.typography.labelMedium, color = content)
        }
    }
}

@PreviewLightDark
@Composable
internal fun QuestionResultDialogPreview() {
    CyberopoliTheme {
        QuestionResultDialog(
            data =
                GameDialogData.QuestionResult(
                    titleRes = R.string.wrong_answer,
                    messageRes = R.string.chance_question_prompt_6,
                    optionsRes = previewAnswers,
                    correctIndex = 1,
                    selectedIndex = 2,
                ),
            onDismiss = {},
        )
    }
}
