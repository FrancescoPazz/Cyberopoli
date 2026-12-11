package com.unibo.cyberopoli.ui.screens.ranking.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.data.models.auth.User
import com.unibo.cyberopoli.ui.components.BottomBar
import com.unibo.cyberopoli.ui.components.EmptyState
import com.unibo.cyberopoli.ui.components.TopBar
import com.unibo.cyberopoli.ui.navigation.CyberopoliRoute
import com.unibo.cyberopoli.ui.screens.loading.view.LoadingScreen
import com.unibo.cyberopoli.ui.screens.ranking.view.composables.MyRankingPositionCard
import com.unibo.cyberopoli.ui.screens.ranking.view.composables.RankingListItem
import com.unibo.cyberopoli.ui.screens.ranking.view.composables.Top3RankingSection
import com.unibo.cyberopoli.ui.screens.ranking.viewmodel.RankingParams

private const val PODIUM_SIZE = 3

@Composable
fun RankingScreen(
    navController: NavController,
    rankingParams: RankingParams,
) {
    val ranking = rankingParams.rankingData
    Scaffold(
        topBar = { TopBar(navController) },
        bottomBar = { BottomBar(navController) },
        containerColor = MaterialTheme.colorScheme.surface,
    ) { paddingValues ->
        if (ranking.isNotEmpty()) {
            RankingList(ranking, rankingParams.user.value, Modifier.padding(paddingValues))
        } else if (rankingParams.isLoading.value) {
            LoadingScreen()
        } else {
            Box(Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                EmptyState(
                    message = stringResource(R.string.ranking_empty),
                    actionLabel = stringResource(R.string.new_game_button),
                    onAction = { navController.navigate(CyberopoliRoute.Scan) },
                )
            }
        }
    }
}

@Composable
private fun RankingList(
    ranking: List<User>,
    currentUser: User?,
    modifier: Modifier = Modifier,
) {
    val me = ranking.indexOfFirst { it.id == currentUser?.id }
    LazyColumn(
        modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (me >= 0) {
            item { MyRankingPositionCard(ranking[me], myRank = me + 1, modifier = Modifier.padding(bottom = 12.dp)) }
        }
        item { Top3RankingSection(ranking.take(PODIUM_SIZE), Modifier.padding(bottom = 12.dp)) }
        itemsIndexed(ranking.drop(PODIUM_SIZE)) { index, user ->
            RankingListItem(user, rank = PODIUM_SIZE + index + 1, isCurrentUser = PODIUM_SIZE + index == me)
        }
    }
}
