package com.baijum.singercompanion.domain

enum class StyleMode(val label: String) {
    WESTERN_CLASSICAL("Classical"),
    MUSICAL_THEATRE("Musical Theatre"),
    POP("Pop"),
    INDIAN_CLASSICAL("Indian Classical"),
    JAZZ_SCAT("Jazz Scat"),
}

enum class NotationSystem(val label: String) {
    LETTER("C D E"),
    SOLFEGE("Do Re Mi"),
    SARGAM("Sa Re Ga"),
}

object StyleModeConfig {
    fun notationSystem(mode: StyleMode): NotationSystem = when (mode) {
        StyleMode.INDIAN_CLASSICAL -> NotationSystem.SARGAM
        StyleMode.WESTERN_CLASSICAL, StyleMode.MUSICAL_THEATRE -> NotationSystem.SOLFEGE
        else -> NotationSystem.LETTER
    }

    fun vibratoThresholds(mode: StyleMode): Pair<Float, Float> = when (mode) {
        StyleMode.WESTERN_CLASSICAL -> 5.0f to 7.0f
        StyleMode.POP -> 5.0f to 6.0f
        StyleMode.MUSICAL_THEATRE -> 5.0f to 6.5f
        StyleMode.JAZZ_SCAT -> 4.5f to 7.0f
        StyleMode.INDIAN_CLASSICAL -> 4.0f to 8.0f
    }

    fun pitchToleranceCents(mode: StyleMode): Int = when (mode) {
        StyleMode.WESTERN_CLASSICAL -> 20
        StyleMode.MUSICAL_THEATRE -> 20
        StyleMode.POP -> 15
        StyleMode.INDIAN_CLASSICAL -> 30
        StyleMode.JAZZ_SCAT -> 25
    }

    val SARGAM_NAMES = listOf("Sa", "Re", "Ga", "Ma", "Pa", "Dha", "Ni")
    val SARGAM_BY_PITCH_CLASS = mapOf(
        0 to "Sa", 2 to "Re", 4 to "Ga", 5 to "Ma",
        7 to "Pa", 9 to "Dha", 11 to "Ni",
    )
}
