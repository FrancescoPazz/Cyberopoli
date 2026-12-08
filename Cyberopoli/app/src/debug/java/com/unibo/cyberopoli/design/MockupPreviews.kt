package com.unibo.cyberopoli.design

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider

/** Same size as the emulator used for the screenshots (1080×2400 at 420 dpi). */
private const val WIDTH = 412
private const val HEIGHT = 915

internal data class MockupTheme(
    val direction: Direction,
    val dark: Boolean,
)

internal class MockupThemes : PreviewParameterProvider<MockupTheme> {
    override val values =
        Direction.entries
            .flatMap { listOf(MockupTheme(it, dark = false), MockupTheme(it, dark = true)) }
            .asSequence()
}

internal class MockupDirections : PreviewParameterProvider<Direction> {
    override val values = Direction.entries.asSequence()
}

@Preview(name = "Home", widthDp = WIDTH, heightDp = HEIGHT, locale = "it")
@Composable
private fun HomeMockupPreview(
    @PreviewParameter(MockupThemes::class) theme: MockupTheme,
) {
    DirectionTheme(theme.direction, theme.dark) { MockHome() }
}

@Preview(name = "Partita", widthDp = WIDTH, heightDp = HEIGHT, locale = "it")
@Composable
private fun GameMockupPreview(
    @PreviewParameter(MockupThemes::class) theme: MockupTheme,
) {
    DirectionTheme(theme.direction, theme.dark) { MockGame() }
}

@Preview(name = "Stile", widthDp = WIDTH, heightDp = HEIGHT, locale = "it")
@Composable
private fun StyleSheetPreview(
    @PreviewParameter(MockupDirections::class) direction: Direction,
) {
    MockStyleSheet(direction)
}
