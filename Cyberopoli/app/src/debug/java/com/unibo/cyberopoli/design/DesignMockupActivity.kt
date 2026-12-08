package com.unibo.cyberopoli.design

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

/**
 * Debug-only screen that shows one mockup full screen, for screenshots:
 * adb shell am start -n com.unibo.cyberopoli/.design.DesignMockupActivity --es direction Circuito --es screen game --ez dark true
 */
class DesignMockupActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.getInsetsController(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
        val direction =
            Direction.entries.firstOrNull { it.name.equals(intent.getStringExtra("direction"), ignoreCase = true) }
                ?: Direction.Circuito
        val screen = intent.getStringExtra("screen")
        val dark = intent.getBooleanExtra("dark", false)
        setContent {
            when (screen) {
                "style" -> MockStyleSheet(direction)
                "game" -> DirectionTheme(direction, dark) { MockGame() }
                else -> DirectionTheme(direction, dark) { MockHome() }
            }
        }
    }
}
