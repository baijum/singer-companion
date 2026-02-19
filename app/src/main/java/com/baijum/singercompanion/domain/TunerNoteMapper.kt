package com.baijum.singercompanion.domain

import kotlin.math.log2
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Information about the musical note nearest to a detected frequency.
 *
 * @property noteName      Display name of the note (e.g. "A", "C#", "Bb").
 * @property octave        Octave number (e.g. 4 for A4 = 440 Hz).
 * @property pitchClass    Pitch class 0–11 (C = 0, C# = 1, … B = 11).
 * @property centsDeviation Deviation from the exact note in cents (−50 .. +50).
 *   Negative means flat, positive means sharp.
 * @property frequencyHz   The original detected frequency.
 */
data class NoteInfo(
    val noteName: String,
    val octave: Int,
    val pitchClass: Int,
    val centsDeviation: Double,
    val frequencyHz: Double,
)

/**
 * Maps detected frequencies to musical notes.
 *
 * Uses the equal-temperament formula to convert a frequency to a MIDI note
 * number, then derives pitch class, octave, note name, and cents deviation.
 */
object TunerNoteMapper {

    /** Default concert pitch A4 = 440 Hz. */
    const val DEFAULT_A4_HZ = 440.0

    /**
     * Converts a detected frequency to the nearest musical note.
     *
     * Uses standard note names (C, C#, D, Eb, E, F, F#, G, Ab, A, Bb, B).
     *
     * @param hz Frequency in Hertz (must be > 0).
     * @param a4Reference Reference frequency for A4 (default 440.0 Hz).
     * @return A [NoteInfo] describing the nearest note, or `null` if [hz] ≤ 0.
     */
    fun mapFrequency(hz: Double, a4Reference: Double = DEFAULT_A4_HZ): NoteInfo? {
        if (hz <= 0.0) return null

        // MIDI note number (fractional) relative to A4 = 69.
        val midiExact = 69.0 + 12.0 * log2(hz / a4Reference)
        val midiRounded = midiExact.roundToInt()

        // Cents deviation from the nearest semitone.
        val cents = (midiExact - midiRounded) * 100.0

        // Pitch class and octave from the rounded MIDI note.
        val pitchClass = ((midiRounded % 12) + 12) % 12  // ensure positive
        val octave = (midiRounded / 12) - 1

        val noteName = com.baijum.singercompanion.data.Notes.pitchClassToName(pitchClass)

        return NoteInfo(
            noteName = noteName,
            octave = octave,
            pitchClass = pitchClass,
            centsDeviation = cents,
            frequencyHz = hz,
        )
    }

    /**
     * Computes the target frequency for a string, optionally using a custom
     * A4 reference instead of the standard 440 Hz.
     */
    private fun targetFrequency(
        pitchClass: Int,
        octave: Int,
        a4Reference: Double,
    ): Double {
        val midiNote = (octave + 1) * 12 + pitchClass
        return a4Reference * 2.0.pow((midiNote - 69).toDouble() / 12.0)
    }
}
