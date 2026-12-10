package com.unibo.cyberopoli

import com.unibo.cyberopoli.data.models.game.BOARD_SIZE
import com.unibo.cyberopoli.data.models.game.getAssetPositionFromPerimeterPosition
import org.junit.Assert.assertEquals
import org.junit.Test

class BoardConfigTest {
    @Test
    fun assetPositionMatchesTheBoardLayout() {
        for (cell in 0 until BOARD_SIZE) {
            val expected =
                when (cell) {
                    in 8..12 -> cell - 7
                    in 36..40 -> cell + 7
                    15, 22, 29 -> cell - 1
                    19, 26, 33 -> cell + 1
                    else -> null
                }
            assertEquals("cell $cell", expected, getAssetPositionFromPerimeterPosition(cell))
        }
    }
}
