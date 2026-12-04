package com.unibo.cyberopoli

import com.unibo.cyberopoli.data.models.game.BOARD_SIZE
import com.unibo.cyberopoli.data.models.game.getAssetPositionFromPerimeterPosition
import com.unibo.cyberopoli.util.getOffsetForPerimeterIndex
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

    @Test
    fun pawnOffsetsMatchTheBoardModel() {
        assertEquals(Pair(-0.066f, -0.0652f), getOffsetForPerimeterIndex(8))
        assertEquals(Pair(+0.05098f, -0.0652f), getOffsetForPerimeterIndex(12))
        assertEquals(Pair(-0.066f, -0.00300f), getOffsetForPerimeterIndex(22))
        assertEquals(Pair(+0.05098f, +0.02400f), getOffsetForPerimeterIndex(33))
        assertEquals(Pair(-0.00752f, +0.05098f), getOffsetForPerimeterIndex(38))
        assertEquals(Pair(0f, 0f), getOffsetForPerimeterIndex(0))
    }
}
