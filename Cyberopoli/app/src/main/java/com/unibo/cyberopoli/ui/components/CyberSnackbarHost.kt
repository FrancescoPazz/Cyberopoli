package com.unibo.cyberopoli.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable

/** Where a screen shows its short messages. */
@Composable
fun CyberSnackbarHost(state: SnackbarHostState) {
    SnackbarHost(state) { Snackbar(it, shape = MaterialTheme.shapes.small) }
}
