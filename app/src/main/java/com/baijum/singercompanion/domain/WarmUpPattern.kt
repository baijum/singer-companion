package com.baijum.singercompanion.domain

data class WarmUpPattern(
    val name: String,
    val degrees: List<Int>,
    val description: String,
)

object WarmUpPatterns {
    val FIVE_NOTE_SCALE = WarmUpPattern("Five-Note Scale", listOf(1, 2, 3, 4, 5, 4, 3, 2, 1), "Basic range and agility")
    val TRIAD_ARPEGGIO = WarmUpPattern("Triad Arpeggio", listOf(1, 3, 5, 3, 1), "Interval leaps and tuning")
    val OCTAVE_ARPEGGIO = WarmUpPattern("Octave Arpeggio", listOf(1, 3, 5, 8, 5, 3, 1), "Full octave stretch")
    val DESCENDING_FIVE = WarmUpPattern("Descending Five", listOf(5, 4, 3, 2, 1), "Top-down placement")
    val THIRDS = WarmUpPattern("Ascending Thirds", listOf(1, 3, 2, 4, 3, 5, 4, 6, 5, 7, 6, 8), "Agility")
    val SIMPLE_SCALE = WarmUpPattern("Full Scale", listOf(1, 2, 3, 4, 5, 6, 7, 8, 7, 6, 5, 4, 3, 2, 1), "Complete scale run")
    val CHROMATIC_CLIMB = WarmUpPattern("Chromatic Five", listOf(1, 2, 3, 4, 5), "Intonation precision")

    val ALL = listOf(FIVE_NOTE_SCALE, TRIAD_ARPEGGIO, OCTAVE_ARPEGGIO, DESCENDING_FIVE, THIRDS, SIMPLE_SCALE, CHROMATIC_CLIMB)
}
