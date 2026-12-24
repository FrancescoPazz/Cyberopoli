package com.unibo.cyberopoli.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.unibo.cyberopoli.ui.theme.CyberopoliTheme
import com.unibo.cyberopoli.util.AvatarUtils

/** A player's picture in a circle. It has no description: the name is always next to it. */
@Composable
fun Avatar(
    avatarUrl: String?,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    Image(
        painterResource(AvatarUtils.getAvatarResource(avatarUrl)),
        contentDescription = null,
        modifier = modifier.size(size).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceContainerHighest),
        contentScale = ContentScale.Crop,
    )
}

@PreviewLightDark
@Composable
internal fun AvatarPreview() {
    CyberopoliTheme {
        Surface {
            Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Avatar("avatar_female_1", size = 40.dp)
                Avatar("avatar_male_2", size = 80.dp)
            }
        }
    }
}
