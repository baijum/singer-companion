package com.baijum.singercompanion.domain

enum class Interval(val label: String, val semitones: Int, val difficulty: Int) {
    UNISON("Unison", 0, 1),
    MINOR_SECOND("Minor 2nd", 1, 8),
    MAJOR_SECOND("Major 2nd", 2, 7),
    MINOR_THIRD("Minor 3rd", 3, 6),
    MAJOR_THIRD("Major 3rd", 4, 5),
    PERFECT_FOURTH("Perfect 4th", 5, 4),
    TRITONE("Tritone", 6, 9),
    PERFECT_FIFTH("Perfect 5th", 7, 3),
    MINOR_SIXTH("Minor 6th", 8, 10),
    MAJOR_SIXTH("Major 6th", 9, 10),
    MINOR_SEVENTH("Minor 7th", 10, 12),
    MAJOR_SEVENTH("Major 7th", 11, 12),
    OCTAVE("Octave", 12, 2),
}

enum class EarTrainingMode { IDENTIFY, SING_INTERVAL, CALL_RESPONSE }

data class IntervalQuestion(
    val interval: Interval,
    val rootPitchClass: Int,
    val rootOctave: Int,
    val rootFrequencyHz: Double,
    val targetFrequencyHz: Double,
)

object IntervalGenerator {
    fun generate(
        availableIntervals: List<Interval> = Interval.entries,
        rootPitchClass: Int? = null,
        rootOctave: Int = 3,
        a4Reference: Double = 440.0,
    ): IntervalQuestion {
        val interval = availableIntervals.random()
        val root = rootPitchClass ?: (0..11).random()
        val rootFreq = ToneGenerator.noteFrequency(root, rootOctave, a4Reference)
        val targetFreq = ToneGenerator.noteFrequency(
            (root + interval.semitones) % 12,
            rootOctave + (root + interval.semitones) / 12,
            a4Reference,
        )
        return IntervalQuestion(interval, root, rootOctave, rootFreq, targetFreq)
    }

    fun intervalsForLevel(level: Int): List<Interval> =
        Interval.entries.filter { it.difficulty <= level * 3 }
}
