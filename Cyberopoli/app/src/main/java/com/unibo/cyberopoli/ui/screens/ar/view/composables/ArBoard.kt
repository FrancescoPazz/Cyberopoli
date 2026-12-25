package com.unibo.cyberopoli.ui.screens.ar.view.composables

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import com.unibo.cyberopoli.data.models.game.GamePlayer
import com.unibo.cyberopoli.util.PAWN_SCALE
import com.unibo.cyberopoli.util.PlayerColorUtils
import com.unibo.cyberopoli.util.pawnPosition
import dev.romainguy.kotlin.math.Float3
import io.github.sceneview.NodeScope
import io.github.sceneview.node.CubeNode
import io.github.sceneview.rememberModelInstance

internal const val BOARD_MODEL = "models/board2.glb"
private const val BOARD_SIZE_METERS = 0.2f

// The box around the board while it is moved, turned or scaled: see-through, or it would hide the board.
private const val BOX_ALPHA = 0.3f

// How high the tiles of the board are in its model: TILE_TOP in design/blender/scripts/board.py.
internal const val BOARD_TILE_TOP = 0.4f

/** The board with the pawns of the [players], which follow it when it is moved, turned or scaled. */
@Composable
internal fun NodeScope.ArBoard(players: List<GamePlayer>) {
    val boxColor = MaterialTheme.colorScheme.secondary.copy(alpha = BOX_ALPHA)
    val board = rememberModelInstance(modelLoader, BOARD_MODEL) ?: return
    ModelNode(
        modelInstance = board,
        scaleToUnits = BOARD_SIZE_METERS,
        isEditable = true,
        apply = {
            val boundingBox =
                CubeNode(
                    engine = engine,
                    size = extents,
                    center = center,
                    materialInstance = materialLoader.createColorInstance(boxColor),
                ).apply { isVisible = false }
            addChildNode(boundingBox)
            // Two fingers turn and scale the board, one finger moves the node that holds it.
            listOf(this, parentNode).forEach { node ->
                node.onEditingChanged = { boundingBox.isVisible = it.isNotEmpty() }
            }
        },
    ) {
        players.forEach { player ->
            key(player.userId) {
                val (x, z) = pawnPosition(player, players)
                rememberModelInstance(modelLoader, PlayerColorUtils.getPawnModelForPlayer(player, players))?.let { pawn ->
                    ModelNode(modelInstance = pawn, position = Float3(x, BOARD_TILE_TOP, z), scale = Float3(PAWN_SCALE))
                }
            }
        }
    }
}
