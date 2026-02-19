package com.baijum.singercompanion.domain

enum class DifficultyLevel(val label: String, val centsThreshold: Int, val holdDurationMs: Long, val basePoints: Int) {
    EASY("Easy", 50, 500L, 10),
    MEDIUM("Medium", 25, 1000L, 25),
    HARD("Hard", 15, 1500L, 50),
    EXPERT("Expert", 10, 2000L, 100),
}

data class IntonationTarget(
    val pitchClass: Int,
    val octave: Int,
    val noteName: String,
    val frequencyHz: Double,
)

object IntonationScoring {
    fun calculatePoints(centsOffset: Float, difficulty: DifficultyLevel, holdMs: Long): Int {
        if (kotlin.math.abs(centsOffset) > difficulty.centsThreshold) return 0
        val accuracyFactor = 1f - (kotlin.math.abs(centsOffset) / difficulty.centsThreshold)
        val holdMultiplier = (holdMs.toFloat() / difficulty.holdDurationMs).coerceIn(1f, 1.5f)
        return (difficulty.basePoints * accuracyFactor * holdMultiplier).toInt()
    }
}
