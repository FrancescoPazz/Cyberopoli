package com.unibo.cyberopoli.ui.screens.ar.view.composables

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.google.ar.core.TrackingFailureReason
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.ui.theme.CyberopoliTheme

/** What sits over the camera: why AR cannot see the room, if it cannot, and the button that places the board. */
@Composable
internal fun ArControls(
    failure: TrackingFailureReason?,
    onPlaceBoard: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        failure?.message()?.let {
            Surface(
                Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                shape = MaterialTheme.shapes.medium,
                color = colors.inverseSurface,
                contentColor = colors.inverseOnSurface,
            ) {
                Text(
                    stringResource(it),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                )
            }
        }
        Button(onClick = onPlaceBoard, modifier = Modifier.heightIn(min = 48.dp)) {
            Text(stringResource(R.string.place_board), textAlign = TextAlign.Center)
        }
    }
}

@StringRes
private fun TrackingFailureReason.message(): Int? =
    when (this) {
        TrackingFailureReason.NONE -> null
        TrackingFailureReason.INSUFFICIENT_LIGHT -> R.string.ar_too_dark
        TrackingFailureReason.EXCESSIVE_MOTION -> R.string.ar_too_fast
        TrackingFailureReason.INSUFFICIENT_FEATURES -> R.string.ar_too_plain
        TrackingFailureReason.CAMERA_UNAVAILABLE -> R.string.ar_camera_taken
        TrackingFailureReason.BAD_STATE -> R.string.ar_stuck
    }

@PreviewLightDark
@Composable
internal fun ArControlsPreview() {
    CyberopoliTheme {
        Surface { ArControls(TrackingFailureReason.INSUFFICIENT_FEATURES, onPlaceBoard = {}) }
    }
}
