package com.unibo.cyberopoli.ui.screens.auth.view

import android.annotation.SuppressLint
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.data.models.auth.AuthErrorContext
import com.unibo.cyberopoli.data.models.auth.AuthState
import com.unibo.cyberopoli.ui.components.BottomBar
import com.unibo.cyberopoli.ui.components.CyberSnackbarHost
import com.unibo.cyberopoli.ui.components.TopBar
import com.unibo.cyberopoli.ui.screens.auth.view.composables.AuthHeader
import com.unibo.cyberopoli.ui.screens.auth.view.composables.AuthTabs
import com.unibo.cyberopoli.ui.screens.auth.view.composables.GuestCard
import com.unibo.cyberopoli.ui.screens.auth.view.composables.LoginCard
import com.unibo.cyberopoli.ui.screens.auth.view.composables.SignUpCard
import com.unibo.cyberopoli.ui.screens.auth.viewmodel.AuthParams

private const val TAB_LOGIN = 0
private const val TAB_SIGNUP = 1
private const val TAB_GUEST = 2

@Composable
fun AuthScreen(
    navController: NavController,
    authParams: AuthParams,
) {
    val authState = authParams.authState
    val snackbar = remember { SnackbarHostState() }
    var selectedTab by rememberSaveable { mutableIntStateOf(TAB_LOGIN) }

    AuthMessages(authState.value, snackbar, onOpenTab = { selectedTab = it })

    Scaffold(
        topBar = { TopBar(navController, showSettings = authState.value != AuthState.Authenticated) },
        bottomBar = {
            if (authState.value == AuthState.Authenticated) {
                BottomBar(navController)
            }
        },
        snackbarHost = { CyberSnackbarHost(snackbar) },
        containerColor = MaterialTheme.colorScheme.surface,
    ) { paddingValues ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .consumeWindowInsets(paddingValues)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
        ) {
            AuthHeader()
            AuthTabs(selectedTab, onSelect = { selectedTab = it })
            // The forms differ in height: the tabs glide to their new place instead of jumping.
            Box(Modifier.animateContentSize(MaterialTheme.motionScheme.defaultSpatialSpec())) {
                when (selectedTab) {
                    TAB_LOGIN ->
                        LoginCard(
                            authParams.authState,
                            authParams.login,
                            authParams.loginGoogleUser,
                            authParams.sendPasswordReset,
                            authParams.sendOtp,
                        )
                    TAB_SIGNUP -> SignUpCard(authParams.authState, authParams.signUp)
                    TAB_GUEST -> GuestCard(navController, authParams.loginAnonymously)
                }
            }
        }
    }
}

/** Says how the last attempt went, and opens the tab it came from. */
@SuppressLint("DiscouragedApi")
@Composable
private fun AuthMessages(
    state: AuthState?,
    snackbar: SnackbarHostState,
    onOpenTab: (Int) -> Unit,
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val signupSuccess = stringResource(R.string.signup_success)

    LaunchedEffect(state) {
        when (state) {
            is AuthState.Error -> {
                when (state.context) {
                    AuthErrorContext.LOGIN -> onOpenTab(TAB_LOGIN)
                    AuthErrorContext.SIGNUP -> onOpenTab(TAB_SIGNUP)
                    AuthErrorContext.ANONYMOUS_LOGIN -> onOpenTab(TAB_GUEST)
                    else -> {}
                }
                // Errors start with the name of the string that explains them, when there is one.
                val translated =
                    runCatching {
                        val resId = resources.getIdentifier(state.message.substringBefore(" "), "string", context.packageName)
                        if (resId != 0) resources.getString(resId) else null
                    }.getOrNull()
                snackbar.showSnackbar(translated?.takeIf { it.isNotBlank() } ?: state.message, duration = SnackbarDuration.Long)
            }
            is AuthState.RegistrationSuccess -> {
                onOpenTab(TAB_LOGIN)
                snackbar.showSnackbar(signupSuccess, duration = SnackbarDuration.Long)
            }
            else -> {}
        }
    }
}
