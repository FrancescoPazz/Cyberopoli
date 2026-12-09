package com.unibo.cyberopoli.ui.screens.game.view.composables

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.unibo.cyberopoli.data.models.game.GameCell
import com.unibo.cyberopoli.data.models.game.GamePlayer

// Pictograms take 44% of the cell side.
private const val ICON_FRACTION = 0.44f

@Composable
fun GameCell(
    gameCell: GameCell,
    isBorder: Boolean,
    occupants: List<GamePlayer>,
    players: List<GamePlayer>,
) {
    Box(
        modifier =
            Modifier
                .aspectRatio(1f)
                .then(if (isBorder) Modifier.border(2.dp, Color.Gray) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        gameCell.type.resource?.let { resId ->
            Icon(
                painter = painterResource(resId),
                contentDescription = gameCell.title,
                tint = cellColors(gameCell.type).color,
                modifier = Modifier.fillMaxSize(ICON_FRACTION),
            )
        }
        CellOccupants(occupants, players)
    }
}
