package com.baijum.singercompanion.domain

data class ChordProgression(
    val name: String,
    val degrees: List<ProgressionChord>,
)

data class ProgressionChord(
    val degree: Int,
    val quality: ChordQuality,
)

enum class ChordQuality(val label: String, val intervals: List<Int>) {
    MAJOR("", listOf(0, 4, 7)),
    MINOR("m", listOf(0, 3, 7)),
    DOMINANT_7("7", listOf(0, 4, 7, 10)),
    MAJOR_7("maj7", listOf(0, 4, 7, 11)),
    MINOR_7("m7", listOf(0, 3, 7, 10)),
}

object ChordProgressions {
    val BASIC_MAJOR = ChordProgression(
        "Basic Major (I-IV-V-I)", listOf(
            ProgressionChord(1, ChordQuality.MAJOR),
            ProgressionChord(4, ChordQuality.MAJOR),
            ProgressionChord(5, ChordQuality.MAJOR),
            ProgressionChord(1, ChordQuality.MAJOR),
        )
    )
    val JAZZ_II_V_I = ChordProgression(
        "Jazz ii-V-I", listOf(
            ProgressionChord(2, ChordQuality.MINOR_7),
            ProgressionChord(5, ChordQuality.DOMINANT_7),
            ProgressionChord(1, ChordQuality.MAJOR_7),
        )
    )
    val POP_FOUR_CHORD = ChordProgression(
        "Pop (I-V-vi-IV)", listOf(
            ProgressionChord(1, ChordQuality.MAJOR),
            ProgressionChord(5, ChordQuality.MAJOR),
            ProgressionChord(6, ChordQuality.MINOR),
            ProgressionChord(4, ChordQuality.MAJOR),
        )
    )
    val BLUES_12_BAR = ChordProgression(
        "12-Bar Blues", listOf(
            ProgressionChord(1, ChordQuality.DOMINANT_7),
            ProgressionChord(1, ChordQuality.DOMINANT_7),
            ProgressionChord(1, ChordQuality.DOMINANT_7),
            ProgressionChord(1, ChordQuality.DOMINANT_7),
            ProgressionChord(4, ChordQuality.DOMINANT_7),
            ProgressionChord(4, ChordQuality.DOMINANT_7),
            ProgressionChord(1, ChordQuality.DOMINANT_7),
            ProgressionChord(1, ChordQuality.DOMINANT_7),
            ProgressionChord(5, ChordQuality.DOMINANT_7),
            ProgressionChord(4, ChordQuality.DOMINANT_7),
            ProgressionChord(1, ChordQuality.DOMINANT_7),
            ProgressionChord(5, ChordQuality.DOMINANT_7),
        )
    )
    val MINOR_BALLAD = ChordProgression(
        "Minor Ballad (i-VI-III-VII)", listOf(
            ProgressionChord(1, ChordQuality.MINOR),
            ProgressionChord(6, ChordQuality.MAJOR),
            ProgressionChord(3, ChordQuality.MAJOR),
            ProgressionChord(7, ChordQuality.MAJOR),
        )
    )

    val ALL = listOf(BASIC_MAJOR, JAZZ_II_V_I, POP_FOUR_CHORD, BLUES_12_BAR, MINOR_BALLAD)
}
