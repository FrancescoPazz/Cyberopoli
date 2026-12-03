package com.unibo.cyberopoli.ui.screens.ar.view

import android.util.Log
import android.view.MotionEvent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.google.ar.core.Anchor
import com.google.ar.core.Config
import com.google.ar.core.Frame
import com.google.ar.core.Session
import com.google.ar.core.TrackingFailureReason
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.data.models.game.GamePlayer
import com.unibo.cyberopoli.ui.screens.ar.view.composables.Reticle
import com.unibo.cyberopoli.ui.screens.game.view.composables.PlayerLegend
import com.unibo.cyberopoli.util.PlayerColorUtils
import com.unibo.cyberopoli.util.getOffsetForPerimeterIndex
import dev.romainguy.kotlin.math.Float3
import io.github.sceneview.ar.ARSceneView
import io.github.sceneview.ar.arcore.createAnchorOrNull
import io.github.sceneview.ar.arcore.isValid
import io.github.sceneview.node.CubeNode
import io.github.sceneview.node.Node
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberMaterialLoader
import io.github.sceneview.rememberModelInstance
import io.github.sceneview.rememberModelLoader
import io.github.sceneview.rememberOnGestureListener

private const val BOARD_MODEL = "models/board2.glb"
private const val BOARD_SIZE_METERS = 0.2f
private const val PAWN_SCALE = 0.02f

@Composable
fun ARBox(players: List<GamePlayer>?) {
    val engine = rememberEngine()
    val modelLoader = rememberModelLoader(engine)
    val materialLoader = rememberMaterialLoader(engine)

    val density = LocalDensity.current
    val configuration = LocalConfiguration.current

    var currentFrame by remember { mutableStateOf<Frame?>(null) }
    var trackingFailure by remember { mutableStateOf<TrackingFailureReason?>(null) }
    var boardAnchor by remember { mutableStateOf<Anchor?>(null) }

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
        val frame = currentFrame ?: return
        val (centerX, centerY) =
            with(density) {
                configuration.screenWidthDp.dp.toPx() / 2f to configuration.screenHeightDp.dp.toPx() / 2f
            }
        frame
            .hitTest(centerX, centerY)
            .firstOrNull { it.isValid(depthPoint = false, point = false) }
            ?.createAnchorOrNull()
            ?.let { anchor ->
                boardAnchor?.detach()
                boardAnchor = anchor
            }
    }

    // Pawns follow `players` on their own; only place the board automatically if it is still missing.
    LaunchedEffect(players) {
        if (boardAnchor == null && !players.isNullOrEmpty()) placeBoardAtCenter()
    }

    val gestureListener =
        rememberOnGestureListener(onSingleTapConfirmed = { _: MotionEvent, node: Node? ->
            Log.d("ARBox", "Single tap detected on node: $node")
        })

    Box(modifier = Modifier.fillMaxSize()) {
        ARSceneView(
            modifier = Modifier.fillMaxSize(),
            engine = engine,
            modelLoader = modelLoader,
            materialLoader = materialLoader,
            planeRenderer = true,
            onTrackingFailureChanged = { trackingFailure = it },
            onSessionUpdated = { _, frame -> currentFrame = frame },
            sessionConfiguration = sessionConfig,
            onGestureListener = gestureListener,
        ) {
            boardAnchor?.let { anchor ->
                AnchorNode(anchor = anchor) {
                    rememberModelInstance(modelLoader, BOARD_MODEL)?.let { board ->
                        ModelNode(
                            modelInstance = board,
                            scaleToUnits = BOARD_SIZE_METERS,
                            isEditable = true,
                            apply = {
                                // White bounding box shown only while the board is being moved/scaled.
                                val boundingBox =
                                    CubeNode(
                                        engine = engine,
                                        size = extents,
                                        center = center,
                                        materialInstance = materialLoader.createColorInstance(Color.White),
                                    ).apply { isVisible = false }
                                addChildNode(boundingBox)
                                onEditingChanged = { boundingBox.isVisible = it.isNotEmpty() }
                            },
                        )
                    }
                    players?.forEach { player ->
                        key(player.userId) {
                            val (x, z) = getOffsetForPerimeterIndex(player.cellPosition)
                            rememberModelInstance(modelLoader, PlayerColorUtils.getPawnModelForPlayer(player, players))?.let { pawn ->
                                ModelNode(
                                    modelInstance = pawn,
                                    position = Float3(x, 0f, z),
                                    scale = Float3(PAWN_SCALE),
                                )
                            }
                        }
                    }
                }
            }
        }

        Reticle(modifier = Modifier.align(Alignment.Center))

        players?.let {
            PlayerLegend(
                players = it,
                modifier =
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp),
            )
        }

        FloatingActionButton(
            onClick = { placeBoardAtCenter() },
            modifier =
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(start = 24.dp, bottom = 140.dp),
        ) {
            Text(
                text = stringResource(R.string.place_board),
                modifier = Modifier.padding(8.dp),
            )
        }
    }
}
