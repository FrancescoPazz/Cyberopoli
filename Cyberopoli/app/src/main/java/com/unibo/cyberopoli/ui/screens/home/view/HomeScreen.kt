package com.unibo.cyberopoli.ui.screens.home.view

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.navigation.NavController
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.ui.components.BottomBar
import com.unibo.cyberopoli.ui.components.primaryHalo
import com.unibo.cyberopoli.ui.navigation.CyberopoliRoute
import com.unibo.cyberopoli.ui.screens.home.view.composables.HomeHero
import com.unibo.cyberopoli.ui.screens.home.view.composables.HomeTopBar
import com.unibo.cyberopoli.ui.screens.home.view.composables.MatchHistoryCard
import com.unibo.cyberopoli.ui.screens.home.view.composables.MostUsedAppsCard
import com.unibo.cyberopoli.ui.screens.home.viewmodel.HomeParams
import com.unibo.cyberopoli.ui.screens.loading.view.LoadingScreen
import com.unibo.cyberopoli.util.openUsageAccessSettings

@Composable
fun HomeScreen(
    navController: NavController,
    homeParams: HomeParams,
) {
    val context = navController.context
    val user = homeParams.user.value
    val newGame = {
        if (homeParams.hasUsageStatsPermission()) {
            navController.navigate(CyberopoliRoute.Scan)
        } else {
            // A toast, because it has to stay readable over the settings that open next.
            Toast.makeText(context, context.getString(R.string.usage_access_stats), Toast.LENGTH_LONG).show()
            context.openUsageAccessSettings()
        }
    }

    LifecycleResumeEffect(Unit) {
        homeParams.refreshTopApps()
        homeParams.refreshGameHistory()
        onPauseOrDispose { }
    }

    Scaffold(
        modifier = Modifier.primaryHalo(MaterialTheme.colorScheme),
        topBar = { HomeTopBar(navController, user?.avatarUrl) },
        bottomBar = { BottomBar(navController) },
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) { paddingValues ->
        if (user == null) {
            LoadingScreen()
        } else {
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                HomeHero(user, onNewGame = newGame)
                MostUsedAppsCard(homeParams.topAppsUsage, onRequestPermission = { context.openUsageAccessSettings() })
                MatchHistoryCard(homeParams.gameHistories, onNewGame = newGame)
            }
        }
    }
}
