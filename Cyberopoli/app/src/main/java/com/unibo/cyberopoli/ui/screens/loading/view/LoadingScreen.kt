package com.unibo.cyberopoli.ui.screens.loading.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.ui.components.MascotSticker
import com.unibo.cyberopoli.ui.components.Wordmark

@Composable
fun LoadingScreen() {
    val colors = MaterialTheme.colorScheme
    val loading = stringResource(R.string.loading)
    Column(
        Modifier
            .fillMaxSize()
            .background(colors.surface)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
    ) {
        MascotSticker(size = 160.dp)
        Wordmark()
        LinearProgressIndicator(
            modifier = Modifier.semantics { contentDescription = loading },
            color = colors.primary,
            trackColor = colors.surfaceContainerHighest,
        )
    }
}
