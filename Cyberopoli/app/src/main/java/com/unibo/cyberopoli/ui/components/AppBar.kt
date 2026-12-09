package com.unibo.cyberopoli.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.currentBackStackEntryAsState
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.ui.navigation.CyberopoliRoute

private val routeTitles =
    listOf(
        CyberopoliRoute.Auth::class to R.string.app_name,
        CyberopoliRoute.Home::class to R.string.home,
        CyberopoliRoute.Lobby::class to R.string.lobby,
        CyberopoliRoute.Game::class to R.string.app_name,
        CyberopoliRoute.Ranking::class to R.string.ranking,
        CyberopoliRoute.Profile::class to R.string.profile,
        CyberopoliRoute.Scan::class to R.string.scan,
        CyberopoliRoute.Settings::class to R.string.settings,
    )

// From this text scale the five labels no longer fit in a fifth of the width each.
private const val LARGE_TEXT_SCALE = 1.3f

/**
 * The transparent bar on top of every screen.
 * [showSettings] adds the Settings button, for screens that are shown without the navigation bar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBar(
    navController: NavController,
    showSettings: Boolean = false,
    onBackPressed: (() -> Unit)? = null,
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val destination = navBackStackEntry?.destination

    CenterAlignedTopAppBar(
        title = {
            val title = destination?.let { d -> routeTitles.firstOrNull { d.hasRoute(it.first) }?.second }
            if (title != null) {
                Text(stringResource(title), style = MaterialTheme.typography.titleLarge)
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
        navigationIcon = {
            if (navController.previousBackStackEntry != null) {
                IconButton(onClick = { if (onBackPressed != null) onBackPressed() else navController.navigateUp() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                }
            }
        },
        actions = {
            if (showSettings) {
                IconButton(onClick = { navController.navigate(CyberopoliRoute.Settings) }) {
                    Icon(Icons.Filled.Settings, contentDescription = stringResource(R.string.settings))
                }
            }
        },
    )
}

data class BottomNavItem(
    val name: String,
    val route: CyberopoliRoute,
    val icon: ImageVector,
)

@Composable
fun BottomBar(navController: NavController) {
    val bottomNavItems =
        listOf(
            BottomNavItem(stringResource(R.string.home), CyberopoliRoute.Home, Icons.Filled.Home),
            BottomNavItem(stringResource(R.string.ranking), CyberopoliRoute.Ranking, Icons.Filled.Leaderboard),
            BottomNavItem(stringResource(R.string.scan), CyberopoliRoute.Scan, Icons.Filled.QrCodeScanner),
            BottomNavItem(stringResource(R.string.profile), CyberopoliRoute.Profile, Icons.Filled.Person),
            BottomNavItem(stringResource(R.string.settings), CyberopoliRoute.Settings, Icons.Filled.Settings),
        )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val destination = navBackStackEntry?.destination
    val colors = MaterialTheme.colorScheme
    // With large text only the current label shows; the others stay in the semantics for TalkBack.
    val showAllLabels = LocalDensity.current.fontScale < LARGE_TEXT_SCALE

    NavigationBar(containerColor = colors.surfaceContainer, tonalElevation = 0.dp) {
        bottomNavItems.forEach { item ->
            val isSelected = destination?.hasRoute(item.route::class) == true
            NavigationBarItem(
                selected = isSelected,
                onClick = {
                    if (!isSelected) {
                        navController.navigate(item.route) {
                            popUpTo(navController.graph.startDestinationId)
                            launchSingleTop = true
                        }
                    }
                },
                icon = { Icon(item.icon, contentDescription = null) },
                alwaysShowLabel = showAllLabels,
                label = {
                    Text(item.name, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                },
                colors =
                    NavigationBarItemDefaults.colors(
                        selectedIconColor = colors.onPrimary,
                        selectedTextColor = colors.primary,
                        indicatorColor = colors.primary,
                        unselectedIconColor = colors.onSurfaceVariant,
                        unselectedTextColor = colors.onSurfaceVariant,
                    ),
            )
        }
    }
}
