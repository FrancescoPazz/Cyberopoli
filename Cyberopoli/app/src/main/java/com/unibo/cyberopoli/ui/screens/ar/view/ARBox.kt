package com.unibo.cyberopoli.ui.screens.ar.view

import android.util.Log
import android.view.MotionEvent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import com.google.ar.core.Anchor
import com.google.ar.core.Config
import com.google.ar.core.Frame
import com.google.ar.core.Session
import com.google.ar.core.TrackingFailureReason
import com.unibo.cyberopoli.data.models.game.GamePlayer
import com.unibo.cyberopoli.ui.screens.ar.view.composables.ArBoard
import com.unibo.cyberopoli.ui.screens.ar.view.composables.ArControls
import com.unibo.cyberopoli.ui.screens.ar.view.composables.Reticle
import io.github.sceneview.ar.ARSceneView
import io.github.sceneview.ar.arcore.createAnchorOrNull
import io.github.sceneview.ar.arcore.isValid
import io.github.sceneview.node.Node
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberMaterialLoader
import io.github.sceneview.rememberModelLoader
import io.github.sceneview.rememberOnGestureListener

@Composable
fun ARBox(players: List<GamePlayer>?) {
    val engine = rememberEngine()
    val modelLoader = rememberModelLoader(engine)
    val materialLoader = rememberMaterialLoader(engine)

    // Where the reticle is: the middle of the camera picture, which the bottom bar makes shorter than the screen.
    var viewSize by remember { mutableStateOf(IntSize.Zero) }

    var currentFrame by remember { mutableStateOf<Frame?>(null) }
    var trackingFailure by remember { mutableStateOf<TrackingFailureReason?>(null) }
    var boardAnchor by remember { mutableStateOf<Anchor?>(null) }
    // The dots on the surfaces are there to help place the board.
    var showSurfaces by remember { mutableStateOf(true) }

    val sessionConfig: (session: Session, config: Config) -> Unit = { session, config ->
        config.apply {
            depthMode =
                if (session.isDepthModeSupported(Config.DepthMode.AUTOMATIC)) {
                    Config.DepthMode.AUTOMATIC
                } else {
                    Config.DepthMode.DISABLED
                }
            lightEstimationMode = Config.LightEstimationMode.ENVIRONMENTAL_HDR
        }
    }

    fun placeBoardAtCenter() {
        val anchor = currentFrame?.surfaceAt(viewSize.width / 2f, viewSize.height / 2f)?.createAnchorOrNull()
        if (anchor != null) boardAnchor = anchor
        // No surface there: the dots come back to show where the board can go.
        showSurfaces = anchor == null
    }

    // Pawns follow `players` on their own; only place the board automatically if it is still missing.
    LaunchedEffect(players) {
        if (boardAnchor == null && !players.isNullOrEmpty()) placeBoardAtCenter()
    }

    val gestureListener =
        rememberOnGestureListener(onSingleTapConfirmed = { _: MotionEvent, node: Node? ->
            Log.d("ARBox", "Single tap detected on node: $node")
        })

    Box(modifier = Modifier.fillMaxSize().onSizeChanged { viewSize = it }) {
        ARSceneView(
            modifier = Modifier.fillMaxSize(),
            engine = engine,
            modelLoader = modelLoader,
            materialLoader = materialLoader,
            planeRenderer = showSurfaces,
            // A neon sign does not go out in a dark room.
            emissiveFollowsLightEstimate = false,
            onTrackingFailureChanged = { trackingFailure = it },
            onSessionUpdated = { _, frame -> currentFrame = frame },
            sessionConfiguration = sessionConfig,
            onGestureListener = gestureListener,
        ) {
            boardAnchor?.let { anchor ->
                // A new anchor is a new node, which takes the board of the old one away with it: build the board again.
                key(anchor) {
                    AnchorNode(
                        anchor = anchor,
                        apply = {
                            // One finger moves the board, from surface to surface.
                            isEditable = true
                            moveHitTest = { frame, finger -> frame.surfaceAt(finger.x, finger.y) }
                        },
                    ) {
                        ArBoard(players.orEmpty())
                    }
                }
            }
        }

        Reticle(modifier = Modifier.align(Alignment.Center))

        ArControls(trackingFailure, onPlaceBoard = { placeBoardAtCenter() }, Modifier.align(Alignment.BottomCenter))
    }
}

/** The surface at a point of the camera picture: loose points do not count, the board would not lie flat on them. */
private fun Frame.surfaceAt(
    x: Float,
    y: Float,
) = hitTest(x, y).firstOrNull { it.isValid(depthPoint = false, point = false) }
