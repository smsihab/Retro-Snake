package com.example.model

import androidx.compose.ui.graphics.Color

data class Position(val x: Int, val y: Int)

enum class Direction {
    UP, DOWN, LEFT, RIGHT;

    fun isOpposite(other: Direction): Boolean {
        return (this == UP && other == DOWN) ||
                (this == DOWN && other == UP) ||
                (this == LEFT && other == RIGHT) ||
                (this == RIGHT && other == LEFT)
    }
}

enum class GameMode(val label: String, val shortBadge: String) {
    INFINITE(
        label = "Infinite (Zen)",
        shortBadge = "∞ INFINITE"
    ),
    CLASSIC(
        label = "Classic",
        shortBadge = "CLASSIC"
    )
}

enum class FoodType(val points: Int, val growSegments: Int) {
    APPLE(points = 10, growSegments = 1),
    BONUS_BUG(points = 50, growSegments = 2)
}

data class FoodItem(
    val position: Position,
    val type: FoodType,
    val ticksRemaining: Int = 120
)

enum class GameSpeed(val label: String, val delayMs: Long) {
    SLOW("Slow", 200L),
    NORMAL("Normal", 130L),
    FAST("Fast", 85L),
    TURBO("Turbo", 50L)
}

enum class GameTheme(
    val title: String,
    val lcdBackground: Color,
    val pixelColor: Color,
    val gridLineColor: Color,
    val phoneChassis: Color,
    val keypadFace: Color
) {
    PHONEKY_DARK(
        title = "Charcoal Phoneky",
        lcdBackground = Color(0xFF13171D),
        pixelColor = Color(0xFF22C55E), // Emerald neon
        gridLineColor = Color(0x1F22C55E),
        phoneChassis = Color(0xFF1E222A),
        keypadFace = Color(0xFF2B303C)
    ),
    NOKIA_3310(
        title = "3310 Green",
        lcdBackground = Color(0xFF9EA983),
        pixelColor = Color(0xFF26351B),
        gridLineColor = Color(0x1826351B),
        phoneChassis = Color(0xFF243B53),
        keypadFace = Color(0xFFE2E8F0)
    ),
    NOKIA_1100(
        title = "1100 Amber",
        lcdBackground = Color(0xFFE6A33E),
        pixelColor = Color(0xFF3B1E03),
        gridLineColor = Color(0x183B1E03),
        phoneChassis = Color(0xFF334155),
        keypadFace = Color(0xFFCBD5E1)
    ),
    POCKET_BW(
        title = "Pocket Silver",
        lcdBackground = Color(0xFFCAD0C8),
        pixelColor = Color(0xFF1E231E),
        gridLineColor = Color(0x181E231E),
        phoneChassis = Color(0xFF1E293B),
        keypadFace = Color(0xFFF1F5F9)
    ),
    MATRIX_NEON(
        title = "Cyber Matrix",
        lcdBackground = Color(0xFF0A100A),
        pixelColor = Color(0xFF00FF66),
        gridLineColor = Color(0x2200FF66),
        phoneChassis = Color(0xFF111827),
        keypadFace = Color(0xFF1E293B)
    )
}

data class GameStats(
    val currentScore: Int = 0,
    val highScore: Int = 0,
    val currentLength: Int = 5,
    val maxLength: Int = 5,
    val applesEaten: Int = 0,
    val bugsEaten: Int = 0,
    val wallsCrossed: Int = 0,
    val selfPhases: Int = 0,
    val totalSeconds: Long = 0L,
    val gamesPlayed: Int = 0,
    val totalApplesAllTime: Int = 0
)
