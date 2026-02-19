package com.baijum.singercompanion.domain

import kotlin.math.pow

object ChordSynthesizer {

    fun chordFrequencies(
        rootPitchClass: Int,
        rootOctave: Int,
        intervals: List<Int>,
        a4Reference: Double = 440.0,
    ): List<Double> {
        return intervals.map { semitones ->
            val midiNote = (rootOctave + 1) * 12 + rootPitchClass + semitones
            a4Reference * 2.0.pow((midiNote - 69).toDouble() / 12.0)
        }
    }

    fun synthesizeChord(
        frequencies: List<Double>,
        sampleRate: Int,
        durationSamples: Int,
        amplitude: Float = 0.5f,
    ): FloatArray {
        val buffer = FloatArray(durationSamples)
        val perNoteAmp = amplitude / frequencies.size
        for (freq in frequencies) {
            val harmonicAmps = floatArrayOf(1.0f, 0.4f, 0.15f, 0.06f)
            val toneBuf = ToneGenerator.generateAdditive(
                freq, harmonicAmps, sampleRate, durationSamples, perNoteAmp,
            )
            for (i in buffer.indices) {
                buffer[i] += toneBuf[i]
            }
        }
        return buffer
    }

    val MAJOR_TRIAD = listOf(0, 4, 7)
    val MINOR_TRIAD = listOf(0, 3, 7)
    val DOMINANT_7 = listOf(0, 4, 7, 10)
    val MAJOR_7 = listOf(0, 4, 7, 11)
    val MINOR_7 = listOf(0, 3, 7, 10)
    val DIMINISHED = listOf(0, 3, 6)
    val AUGMENTED = listOf(0, 4, 8)

    fun intervalsForRomanNumeral(numeral: String): List<Int> = when (numeral.lowercase().trimEnd('7')) {
        "i", "ii", "iii", "iv", "v", "vi", "vii" -> {
            val isMajor = numeral.first().isUpperCase()
            val has7 = numeral.endsWith("7")
            when {
                isMajor && has7 -> DOMINANT_7
                isMajor -> MAJOR_TRIAD
                !isMajor && has7 -> MINOR_7
                else -> MINOR_TRIAD
            }
        }
        else -> MAJOR_TRIAD
    }

    private val SCALE_DEGREE_SEMITONES = intArrayOf(0, 2, 4, 5, 7, 9, 11)

    fun rootSemitonesForDegree(degree: Int): Int {
        val idx = (degree - 1).coerceIn(0, 6)
        return SCALE_DEGREE_SEMITONES[idx]
    }
}
