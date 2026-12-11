package com.unibo.cyberopoli.ui.screens.home.view.composables

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.ui.components.Avatar
import com.unibo.cyberopoli.ui.components.Wordmark
import com.unibo.cyberopoli.ui.navigation.CyberopoliRoute

/** The sign of the cabinet, with the player's picture as the way to their profile. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTopBar(
    navController: NavController,
    avatarUrl: String?,
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val profile = stringResource(R.string.profile)
    TopAppBar(
        title = { Wordmark() },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
        navigationIcon = {
            if (backStackEntry != null && navController.previousBackStackEntry != null) {
                IconButton(onClick = { navController.navigateUp() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                }
            }
        },
        actions = {
            IconButton(
                onClick = {
                    navController.navigate(CyberopoliRoute.Profile) {
                        popUpTo(navController.graph.startDestinationId)
                        launchSingleTop = true
                    }
                },
                modifier = Modifier.size(48.dp).semantics { contentDescription = profile },
            ) {
                Avatar(avatarUrl, size = 36.dp)
            }
        },
    )
}
