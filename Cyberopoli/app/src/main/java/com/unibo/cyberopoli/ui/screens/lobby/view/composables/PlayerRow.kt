package com.unibo.cyberopoli.ui.screens.lobby.view.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.unibo.cyberopoli.data.models.lobby.LobbyMember
import com.unibo.cyberopoli.ui.components.Avatar
import com.unibo.cyberopoli.ui.components.PawnGlyph
import com.unibo.cyberopoli.ui.components.ReadyChip
import com.unibo.cyberopoli.util.PlayerLook

/** A player waiting for the match, with the pawn they will move on the board. */
@Composable
fun PlayerRow(
    member: LobbyMember,
    look: PlayerLook,
) {
    Row(
        Modifier.semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box {
            Avatar(member.user?.avatarUrl, size = 40.dp, modifier = Modifier.padding(end = 4.dp, bottom = 4.dp))
            PawnGlyph(look.color, look.shape, Modifier.align(Alignment.BottomEnd).size(20.dp))
        }
        // A long name or large text sends the chip to the next line.
        FlowRow(
            Modifier.weight(1f),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(4.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                member.user?.username ?: member.userId,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(end = 12.dp),
            )
            ReadyChip(member.isReady)
        }
    }
}
