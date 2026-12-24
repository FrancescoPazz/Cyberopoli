package com.unibo.cyberopoli.ui.screens.auth.view.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import com.unibo.cyberopoli.ui.components.MascotSticker
import com.unibo.cyberopoli.ui.components.Wordmark

@Composable
fun AuthHeader() {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        MascotSticker(size = 160.dp)
        Wordmark()
    }
}
