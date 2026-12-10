package com.unibo.cyberopoli.ui.screens.settings.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.data.models.auth.AuthState
import com.unibo.cyberopoli.data.models.theme.Theme
import com.unibo.cyberopoli.ui.components.BottomBar
import com.unibo.cyberopoli.ui.components.CyberOutlinedButton
import com.unibo.cyberopoli.ui.components.IconLabel
import com.unibo.cyberopoli.ui.components.TightButtonPadding
import com.unibo.cyberopoli.ui.components.TopBar
import com.unibo.cyberopoli.ui.navigation.CyberopoliRoute
import com.unibo.cyberopoli.ui.screens.settings.view.composables.LanguageDialog
import com.unibo.cyberopoli.ui.screens.settings.view.composables.LogoutDialog
import com.unibo.cyberopoli.ui.screens.settings.view.composables.RadioSection
import com.unibo.cyberopoli.ui.screens.settings.view.composables.RulesDialog
import com.unibo.cyberopoli.ui.screens.settings.viewmodel.SettingsParams

@Composable
fun SettingScreen(
    navController: NavController,
    settingsParams: SettingsParams,
) {
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by rememberSaveable { mutableStateOf(false) }
    var showRulesDialog by remember { mutableStateOf(false) }
    val isAuthenticated = settingsParams.authState.value == AuthState.Authenticated

    if (showLogoutDialog) {
        LogoutDialog(
            onLogout = {
                settingsParams.logout()
                showLogoutDialog = false
            },
            onDismiss = { showLogoutDialog = false },
        )
    }
    if (showRulesDialog) RulesDialog(onDismiss = { showRulesDialog = false })
    if (showLanguageDialog) {
        LanguageDialog(onConfirm = {
            showLanguageDialog = false
            navController.navigate(CyberopoliRoute.Settings) {
                launchSingleTop = true
                restoreState = true
            }
        })
    }

    Scaffold(
        topBar = { TopBar(navController) },
        bottomBar = { if (isAuthenticated) BottomBar(navController) },
        containerColor = MaterialTheme.colorScheme.surface,
    ) { paddingValues ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ThemeAndLanguage(settingsParams, onLanguageChanged = { showLanguageDialog = true })
            CyberOutlinedButton(
                onClick = { showRulesDialog = true },
                modifier = Modifier.fillMaxWidth(),
                contentPadding = TightButtonPadding,
            ) {
                IconLabel(Icons.AutoMirrored.Filled.MenuBook, stringResource(R.string.game_instructions))
            }
            if (isAuthenticated) LogoutButton(onClick = { showLogoutDialog = true })
        }
    }
}

@Composable
private fun ThemeAndLanguage(
    settingsParams: SettingsParams,
    onLanguageChanged: () -> Unit,
) {
    val language by settingsParams.language.collectAsState()
    RadioSection(
        title = stringResource(R.string.theme),
        options =
            listOf(
                Theme.Light to stringResource(R.string.light),
                Theme.Dark to stringResource(R.string.dark),
                Theme.System to stringResource(R.string.system),
            ),
        selected = settingsParams.themeState.theme,
        onSelect = settingsParams.changeTheme,
    )
    RadioSection(
        title = stringResource(R.string.choose_language),
        options = listOf("it" to stringResource(R.string.italian), "en" to stringResource(R.string.english)),
        selected = language,
        onSelect = {
            settingsParams.changeLanguage(it)
            onLanguageChanged()
        },
    )
}

@Composable
private fun LogoutButton(onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        colors = ButtonDefaults.buttonColors(containerColor = colors.error, contentColor = colors.onError),
        contentPadding = TightButtonPadding,
    ) {
        IconLabel(Icons.AutoMirrored.Filled.Logout, stringResource(R.string.logout))
    }
}
