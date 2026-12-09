package com.unibo.cyberopoli.ui.screens.ranking.view.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.data.models.auth.User
import com.unibo.cyberopoli.ui.components.Section
import com.unibo.cyberopoli.ui.theme.CyberopoliTheme

private val FIRST_HEIGHT = 120.dp
private val SECOND_HEIGHT = 90.dp
private val THIRD_HEIGHT = 60.dp

@Composable
fun Top3RankingSection(
    users: List<User>,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Section(modifier, title = stringResource(R.string.top_three)) {
        Row(
            Modifier.semantics { isTraversalGroup = true },
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            // Second, first, third, as on a podium; TalkBack reads them from the first.
            listOf(1, 0, 2).forEach { index ->
                val slot = Modifier.weight(1f).semantics { traversalIndex = index.toFloat() }
                val user = users.getOrNull(index)
                when {
                    user == null -> Spacer(slot)
                    index == 0 -> PodiumSlot(user, rank = 1, FIRST_HEIGHT, colors.primary, colors.onPrimary, slot)
                    index == 1 -> PodiumSlot(user, rank = 2, SECOND_HEIGHT, colors.secondary, colors.onSecondary, slot)
                    else -> PodiumSlot(user, rank = index + 1, THIRD_HEIGHT, colors.tertiary, colors.onTertiary, slot)
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
internal fun Top3RankingPreview() {
    CyberopoliTheme {
        Surface {
            val names = listOf("Bartolomeo_Cyberpunk99", "Ada", "Bea")
            Top3RankingSection(names.map { User(id = it, username = it, totalScore = 210) }, Modifier.padding(16.dp))
        }
    }
}
