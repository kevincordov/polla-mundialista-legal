package com.example.ui

import androidx.compose.ui.graphics.Color

data class UserLevel(
    val levelNumber: Int,
    val name: String,
    val minPoints: Int,
    val maxPoints: Int,
    val icon: String,
    val colorHex: String
) {
    val progressLabel: String
        get() = if (maxPoints == Int.MAX_VALUE) "¡Nivel Máximo alcanzado!" else "Siguiente nivel a los $maxPoints pts"
    
    val color: Color
        get() = Color(android.graphics.Color.parseColor(colorHex))
}

object LevelSystem {
    private val levels = listOf(
        UserLevel(1, "Bronce 🥉", 0, 9, "🥉", "#A57C5A"),
        UserLevel(2, "Plata 🥈", 10, 24, "🥈", "#90A4AE"),
        UserLevel(3, "Oro 🥇", 25, 44, "🥇", "#FFB300"),
        UserLevel(4, "Platino 💠", 45, 69, "💠", "#00ACC1"),
        UserLevel(5, "Diamante 💎", 70, Int.MAX_VALUE, "💎", "#2979FF")
    )

    fun getLevelForPoints(points: Int): UserLevel {
        return levels.find { points in it.minPoints..it.maxPoints } ?: levels.last()
    }

    fun getProgressFraction(points: Int): Float {
        val lvl = getLevelForPoints(points)
        if (lvl.maxPoints == Int.MAX_VALUE) return 1.0f
        val range = lvl.maxPoints - lvl.minPoints
        if (range <= 0) return 1.0f
        val currentProgress = points - lvl.minPoints
        return (currentProgress.toFloat() / range.toFloat()).coerceIn(0.0f, 1.0f)
    }
}
