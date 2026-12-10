package com.unibo.cyberopoli.ui.screens.game.view.composables

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.data.models.game.GameCell
import com.unibo.cyberopoli.data.models.game.GameTypeCell
import com.unibo.cyberopoli.ui.theme.gameColors
import com.unibo.cyberopoli.ui.theme.isDark

private val TileShape = RoundedCornerShape(12.dp)
private val TileMargin = 4.dp
private val PlinthHeight = 4.dp
private const val FACE_HEIGHT = 0.9f

// Pictograms take 44% of the cell side.
private const val ICON_FRACTION = 0.44f

// The plinths of the board and of the die are their colour mixed half and half with black.
internal const val PLINTH_SHADE = 0.5f

/** How far a move has come on a cell: the pawn crosses some, and stops on the last. */
internal enum class CellState { Idle, Crossed, Reached }

/** A tile of the board, [side] wide: a face in its category's colour on a darker plinth. */
@Composable
internal fun GameCell(
    cell: GameCell,
    side: Dp,
    modifier: Modifier = Modifier,
    state: CellState = CellState.Idle,
) {
    val icon = cell.type.resource ?: return
    val colors = MaterialTheme.colorScheme
    val accent = cellColors(cell.type)
    val spec = MaterialTheme.motionScheme.defaultEffectsSpec<Color>()
    val face by animateColorAsState(
        when {
            state == CellState.Reached -> accent.color
            colors.isDark -> colors.surfaceContainerHigh
            else -> accent.container
        },
        spec,
        label = "cellFace",
    )
    val tint by animateColorAsState(
        when {
            state == CellState.Reached -> accent.onColor
            colors.isDark -> accent.color
            else -> accent.onContainer
        },
        spec,
        label = "cellIcon",
    )
    val rim by animateColorAsState(if (state == CellState.Idle) accent.color else MaterialTheme.gameColors.ink, spec, label = "cellRim")
    Box(modifier.size(side).padding(TileMargin)) {
        Box(Modifier.fillMaxSize().padding(top = PlinthHeight).background(lerp(accent.color, Color.Black, PLINTH_SHADE), TileShape))
        Box(
            Modifier
                .fillMaxWidth()
                .fillMaxHeight(FACE_HEIGHT)
                .background(face, TileShape)
                .border(if (state == CellState.Idle) 2.dp else 3.dp, rim, TileShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(icon), contentDescription = null, tint = tint, modifier = Modifier.size(side * ICON_FRACTION))
        }
    }
}

/** What TalkBack calls a cell. The social networks keep their own name in every language. */
@Composable
internal fun cellName(cell: GameCell): String =
    when (cell.type) {
        GameTypeCell.START -> stringResource(R.string.cell_start)
        GameTypeCell.CHANCE -> stringResource(R.string.chance)
        GameTypeCell.HACKER -> stringResource(R.string.hacker)
        GameTypeCell.BLOCK_CONTENT -> stringResource(R.string.block_content_tooltip_title)
        GameTypeCell.BLOCK_PLAYER -> stringResource(R.string.block_player_tooltip_title)
        GameTypeCell.BROKEN_ROUTER -> stringResource(R.string.broken_router)
        GameTypeCell.OCCUPIED -> stringResource(R.string.cell_published_content)
        else -> cell.title
    }
