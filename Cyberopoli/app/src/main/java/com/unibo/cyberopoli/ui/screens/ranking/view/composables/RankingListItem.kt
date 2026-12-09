package com.unibo.cyberopoli.ui.screens.ranking.view.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.data.models.auth.User
import com.unibo.cyberopoli.ui.components.Avatar
import com.unibo.cyberopoli.ui.theme.CyberopoliTheme

/** A row of the ranking; the player's own row stands out. */
@Composable
fun RankingListItem(
    user: User,
    rank: Int,
    modifier: Modifier = Modifier,
    isCurrentUser: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    val description = stringResource(R.string.ranking_entry, rank, user.username, user.totalScore)
    Surface(
        modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = description },
        shape = MaterialTheme.shapes.medium,
        color = if (isCurrentUser) colors.primaryContainer else Color.Transparent,
        contentColor = if (isCurrentUser) colors.onPrimaryContainer else colors.onSurface,
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                stringResource(R.string.rank_value, rank),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.widthIn(min = 32.dp),
            )
            Avatar(user.avatarUrl, size = 40.dp)
            Text(user.username, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            Text(
                stringResource(R.string.points_short, user.totalScore),
                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
            )
        }
    }
}

@PreviewLightDark
@Composable
internal fun RankingListItemPreview() {
    CyberopoliTheme {
        Surface {
            RankingListItem(User(id = "ada", username = "Ada", totalScore = 60), rank = 4, Modifier.padding(16.dp), isCurrentUser = true)
        }
    }
}
