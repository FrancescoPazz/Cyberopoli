package com.unibo.cyberopoli.ui.screens.ranking.view.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.data.models.auth.User
import com.unibo.cyberopoli.ui.components.Avatar
import com.unibo.cyberopoli.ui.theme.CyberopoliTheme

@Composable
fun MyRankingPositionCard(
    user: User,
    myRank: Int,
    modifier: Modifier = Modifier,
) {
    Surface(modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.primaryContainer) {
        Row(
            Modifier.padding(16.dp).semantics(mergeDescendants = true) {},
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(R.string.rank_value, myRank), style = MaterialTheme.typography.headlineLarge)
            Avatar(user.avatarUrl, size = 56.dp)
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.my_rank), style = MaterialTheme.typography.labelMedium)
                Text(user.username, style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.points_short, user.totalScore), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@PreviewLightDark
@Composable
internal fun MyRankingPositionPreview() {
    CyberopoliTheme {
        Surface { MyRankingPositionCard(User(id = "ada", username = "Ada", totalScore = 120), myRank = 2, Modifier.padding(16.dp)) }
    }
}
