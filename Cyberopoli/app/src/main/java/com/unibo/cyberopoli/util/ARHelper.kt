package com.unibo.cyberopoli.util

// Pawn offsets (x, z) relative to the board anchor, measured on models/board2.glb.
private val PERIMETER_OFFSETS: Map<Int, Pair<Float, Float>> =
    mapOf(
        // First line
        8 to Pair(-0.066f, -0.0652f),
        9 to Pair(-0.03675f, -0.0652f),
        10 to Pair(-0.00752f, -0.0652f),
        11 to Pair(+0.02173f, -0.0652f),
        12 to Pair(+0.05098f, -0.0652f),
        // Left board
        15 to Pair(-0.066f, -0.03595f),
        22 to Pair(-0.066f, -0.00300f),
        29 to Pair(-0.066f, +0.02400f),
        // Right board
        19 to Pair(+0.05098f, -0.03595f),
        26 to Pair(+0.05098f, -0.00300f),
        33 to Pair(+0.05098f, +0.02400f),
        // Last line
        36 to Pair(-0.066f, +0.05098f),
        37 to Pair(-0.03675f, +0.05098f),
        38 to Pair(-0.00752f, +0.05098f),
        39 to Pair(+0.02173f, +0.05098f),
        40 to Pair(+0.05098f, +0.05098f),
    )

fun getOffsetForPerimeterIndex(perimeterIndex: Int): Pair<Float, Float> = PERIMETER_OFFSETS[perimeterIndex] ?: Pair(0f, 0f)
