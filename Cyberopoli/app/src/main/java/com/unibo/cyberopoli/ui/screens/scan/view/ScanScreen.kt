package com.unibo.cyberopoli.ui.screens.scan.view

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.navigation.NavHostController
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.data.models.auth.AuthState
import com.unibo.cyberopoli.ui.components.BottomBar
import com.unibo.cyberopoli.ui.components.CyberOutlinedButton
import com.unibo.cyberopoli.ui.components.CyberOutlinedTextField
import com.unibo.cyberopoli.ui.components.TopBar
import com.unibo.cyberopoli.ui.navigation.CyberopoliRoute
import com.unibo.cyberopoli.ui.screens.scan.view.composables.Viewfinder
import com.unibo.cyberopoli.ui.screens.scan.viewmodel.ScanParams
import com.unibo.cyberopoli.util.UsageStatsHelper
import com.unibo.cyberopoli.util.openUsageAccessSettings
import kotlin.random.Random

private const val MIN_LOBBY_CODE_LENGTH = 4
private const val RANDOM_LOBBY_CODE_LENGTH = 6
private val RANDOM_LOBBY_CODE_CHARS = ('A'..'Z') + ('0'..'9')

private fun generateRandomLobbyCode(length: Int = RANDOM_LOBBY_CODE_LENGTH): String =
    buildString(length) {
        repeat(length) {
            append(RANDOM_LOBBY_CODE_CHARS.random(Random))
        }
    }

@Composable
fun ScanScreen(
    navController: NavHostController,
    scanParams: ScanParams,
) {
    val invalidCode = stringResource(R.string.invalid_code)
    val usageAccessHint = stringResource(R.string.usage_access_stats)
    val context = navController.context
    val usageStatsHelper = remember(context) { UsageStatsHelper(context) }
    var hasUsageStatsPermission by remember { mutableStateOf(usageStatsHelper.hasUsageStatsPermission()) }
    val isAuthenticated = scanParams.authState.value === AuthState.Authenticated

    LifecycleResumeEffect(Unit) {
        hasUsageStatsPermission = usageStatsHelper.hasUsageStatsPermission()
        onPauseOrDispose { }
    }

    val enterLobby: (String) -> Unit = { rawCode ->
        val lobbyCode = rawCode.trim()
        if (lobbyCode.isBlank()) {
            Toast.makeText(context, invalidCode, Toast.LENGTH_SHORT).show()
        } else if (!hasUsageStatsPermission) {
            Toast.makeText(context, usageAccessHint, Toast.LENGTH_LONG).show()
            context.openUsageAccessSettings()
        } else {
            scanParams.setScannedValue(lobbyCode)
            navController.navigate(CyberopoliRoute.Lobby)
        }
    }

    Scaffold(
        topBar = { TopBar(navController, showSettings = !isAuthenticated) },
        bottomBar = { if (isAuthenticated) BottomBar(navController) },
        containerColor = MaterialTheme.colorScheme.surface,
    ) { paddingValues ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .consumeWindowInsets(paddingValues)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Viewfinder(onQRCodeScanned = enterLobby)
            Text(stringResource(R.string.qrcode_hint), Modifier.fillMaxWidth(), style = MaterialTheme.typography.bodyMedium)
            LobbyCodeForm(
                hasUsageStatsPermission = hasUsageStatsPermission,
                onEnter = enterLobby,
                onOpenSettings = context::openUsageAccessSettings,
            )
        }
    }
}

@Composable
private fun LobbyCodeForm(
    hasUsageStatsPermission: Boolean,
    onEnter: (String) -> Unit,
    onOpenSettings: () -> Unit,
) {
    val manualCode = remember { mutableStateOf("") }
    CyberOutlinedTextField(
        value = manualCode,
        placeholder = stringResource(R.string.lobby_code),
        imageVector = Icons.Default.QrCode,
        singleLine = true,
    )
    Button(
        enabled = manualCode.value.length >= MIN_LOBBY_CODE_LENGTH && hasUsageStatsPermission,
        onClick = { onEnter(manualCode.value) },
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
    ) {
        Text(stringResource(R.string.enter))
    }
    if (!hasUsageStatsPermission) {
        Column {
            Text(
                stringResource(R.string.usage_access_stats),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TextButton(onClick = onOpenSettings, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.open_settings))
            }
        }
    }
    CyberOutlinedButton(
        onClick = {
            val randomCode = generateRandomLobbyCode()
            manualCode.value = randomCode
            onEnter(randomCode)
        },
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(stringResource(R.string.enter_random_code), textAlign = TextAlign.Center)
    }
}
