package com.baijum.singercompanion.domain

enum class ScaleType(val label: String, val intervals: List<Int>) {
    MAJOR("Major", listOf(0, 2, 4, 5, 7, 9, 11)),
    NATURAL_MINOR("Natural Minor", listOf(0, 2, 3, 5, 7, 8, 10)),
    HARMONIC_MINOR("Harmonic Minor", listOf(0, 2, 3, 5, 7, 8, 11)),
    MELODIC_MINOR("Melodic Minor", listOf(0, 2, 3, 5, 7, 9, 11)),
    DORIAN("Dorian", listOf(0, 2, 3, 5, 7, 9, 10)),
    MIXOLYDIAN("Mixolydian", listOf(0, 2, 4, 5, 7, 9, 10)),
    PENTATONIC_MAJOR("Major Pentatonic", listOf(0, 2, 4, 7, 9)),
    PENTATONIC_MINOR("Minor Pentatonic", listOf(0, 3, 5, 7, 10)),
}

enum class SolfegeSystem { FIXED_DO, MOVABLE_DO }

object SolfegeNames {
    val DIATONIC = listOf("Do", "Re", "Mi", "Fa", "Sol", "La", "Ti")

    val CHROMATIC_SHARP = listOf(
        "Do", "Di", "Re", "Ri", "Mi", "Fa",
        "Fi", "Sol", "Si", "La", "Li", "Ti",
    )
    val CHROMATIC_FLAT = listOf(
        "Do", "Ra", "Re", "Me", "Mi", "Fa",
        "Se", "Sol", "Le", "La", "Te", "Ti",
    )

    fun nameForDegree(degreeIndex: Int): String = DIATONIC.getOrElse(degreeIndex) { "?" }
}
