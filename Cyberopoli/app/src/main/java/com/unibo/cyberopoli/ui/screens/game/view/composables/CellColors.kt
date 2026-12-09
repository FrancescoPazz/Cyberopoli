package com.unibo.cyberopoli.ui.screens.game.view.composables

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import com.unibo.cyberopoli.data.models.game.GameTypeCell

/** The four roles of a cell category's colour, as in the “Categorie di casella” table of the design system. */
data class CellColors(
    val color: Color,
    val onColor: Color,
    val container: Color,
    val onContainer: Color,
)

@Composable
@ReadOnlyComposable
fun cellColors(type: GameTypeCell): CellColors {
    val s = MaterialTheme.colorScheme
    return when (type) {
        GameTypeCell.START, GameTypeCell.VPN ->
            CellColors(s.primary, s.onPrimary, s.primaryContainer, s.onPrimaryContainer)
        GameTypeCell.YOUTUBE, GameTypeCell.TIKTOK, GameTypeCell.WHATSAPP, GameTypeCell.INSTAGRAM,
        GameTypeCell.FACEBOOK, GameTypeCell.TELEGRAM, GameTypeCell.DISCORD, GameTypeCell.TWITCH,
        GameTypeCell.OCCUPIED,
        ->
            CellColors(s.secondary, s.onSecondary, s.secondaryContainer, s.onSecondaryContainer)
        GameTypeCell.CHANCE ->
            CellColors(s.tertiary, s.onTertiary, s.tertiaryContainer, s.onTertiaryContainer)
        GameTypeCell.HACKER, GameTypeCell.BLOCK_CONTENT, GameTypeCell.BLOCK_PLAYER, GameTypeCell.BROKEN_ROUTER ->
            CellColors(s.error, s.onError, s.errorContainer, s.onErrorContainer)
        // Empty cells are not drawn; neutral roles keep any future use readable.
        GameTypeCell.COMMON ->
            CellColors(s.outline, s.surface, s.surfaceContainerHighest, s.onSurfaceVariant)
    }
}
