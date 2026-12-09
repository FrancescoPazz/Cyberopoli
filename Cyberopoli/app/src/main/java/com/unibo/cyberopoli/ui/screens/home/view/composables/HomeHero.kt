package com.unibo.cyberopoli.ui.screens.home.view.composables

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.data.models.auth.User
import com.unibo.cyberopoli.ui.components.ArcadeButton
import com.unibo.cyberopoli.ui.components.MascotSticker
import com.unibo.cyberopoli.ui.theme.CyberopoliTheme
import com.unibo.cyberopoli.ui.theme.gameColors
import com.unibo.cyberopoli.ui.theme.isDark
import com.unibo.cyberopoli.ui.theme.isLargeText

// In the dark theme the points are secondary lit towards white, so the glow around them reads as neon.
private const val NEON_LIGHT = 0.25f
private const val NEON_BLUR = 24f

/** The front of the cabinet: who is playing, their points, and the button that starts a game. */
@Composable
fun HomeHero(
    user: User,
    onNewGame: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(2.dp, MaterialTheme.gameColors.ink),
    ) {
        Column(
            Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (isLargeText) {
                MascotSticker(size = 132.dp)
                Greeting(user, Modifier.fillMaxWidth())
            } else {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MascotSticker(size = 132.dp)
                    Greeting(user, Modifier.weight(1f))
                }
            }
            ArcadeButton(stringResource(R.string.new_game_button), onNewGame, icon = rememberVectorPainter(Icons.Filled.PlayArrow))
        }
    }
}

@Composable
private fun Greeting(
    user: User,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val dark = colors.isDark
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            stringResource(R.string.welcome_back_user, user.username),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.semantics { heading() },
        )
        Column(Modifier.semantics(mergeDescendants = true) {}) {
            Text(stringResource(R.string.internet_points), style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
            Text(
                "%,d".format(LocalLocale.current.platformLocale, user.totalScore),
                style =
                    MaterialTheme.typography.displaySmall.copy(
                        color = if (dark) lerp(colors.secondary, Color.White, NEON_LIGHT) else colors.secondary,
                        shadow = if (dark) Shadow(colors.secondary, blurRadius = NEON_BLUR) else null,
                    ),
            )
        }
    }
}

@PreviewLightDark
@Composable
internal fun HomeHeroPreview() {
    CyberopoliTheme {
        Surface { HomeHero(User(id = "ada", username = "Ada", totalScore = 1240), onNewGame = {}, modifier = Modifier.padding(16.dp)) }
    }
}
