package com.unibo.cyberopoli.ui.screens.scan.view.composables

import android.Manifest
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.ui.components.Section
import com.unibo.cyberopoli.ui.theme.CyberopoliTheme
import com.unibo.cyberopoli.util.PermissionHandler

/** The camera reading QR codes, or the reason why it needs a permission. */
@Composable
fun Viewfinder(onQRCodeScanned: (String) -> Unit) {
    val activity = LocalActivity.current as ComponentActivity
    val permissionHandler = remember { PermissionHandler(activity) }
    var hasCameraPermission by remember { mutableStateOf(permissionHandler.hasCameraPermission()) }
    val launcher =
        rememberLauncherForActivityResult(RequestPermission()) { granted ->
            hasCameraPermission = granted
            if (!granted) {
                Toast
                    .makeText(
                        activity,
                        activity.getString(R.string.camera_permission_denied),
                        Toast.LENGTH_SHORT,
                    ).show()
            }
        }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) launcher.launch(Manifest.permission.CAMERA)
    }

    if (hasCameraPermission) {
        ScanFrame { QRCodeScanner(onQRCodeScanned) }
    } else {
        Section {
            Text(stringResource(R.string.camera_permission_required), style = MaterialTheme.typography.bodyLarge)
            FilledTonalButton(
                onClick = { launcher.launch(Manifest.permission.CAMERA) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.request_camera), textAlign = TextAlign.Center)
            }
        }
    }
}

/** Four corner marks around a square [content], to aim a QR code in it. */
@Composable
private fun ScanFrame(content: @Composable () -> Unit) {
    val shape = MaterialTheme.shapes.large
    Box(Modifier.size(300.dp), propagateMinConstraints = true) {
        Box(Modifier.padding(8.dp).clip(shape), propagateMinConstraints = true) { content() }
        Spacer(
            Modifier
                .drawWithContent {
                    val mark = 56.dp.toPx()
                    clipRect(left = mark, right = size.width - mark, clipOp = ClipOp.Difference) {
                        clipRect(top = mark, bottom = size.height - mark, clipOp = ClipOp.Difference) {
                            this@drawWithContent.drawContent()
                        }
                    }
                }.border(4.dp, MaterialTheme.colorScheme.secondary, shape),
        )
    }
}

@PreviewLightDark
@Composable
internal fun ScanFramePreview() {
    CyberopoliTheme {
        ScanFrame { Spacer(Modifier) }
    }
}
