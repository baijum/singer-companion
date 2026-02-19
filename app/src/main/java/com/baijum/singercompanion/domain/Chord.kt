package com.baijum.singercompanion.domain

import com.baijum.singercompanion.data.ChordFormula

/**
 * An alternative chord interpretation of the same set of pitch classes.
 *
 * For example, the pitch classes {A, C, E, G} can be interpreted as Am7 (root A,
 * formula m7) or C6 (root C, formula 6). When one interpretation is chosen as the
 * primary [ChordResult], the others appear as [AlternateChord] entries.
 *
 * @property name The full display name (e.g., "Am7", "C6").
 * @property rootPitchClass The pitch class of the alternate root (0–11).
 * @property formula The [ChordFormula] for this interpretation.
 */
data class AlternateChord(
    val name: String,
    val rootPitchClass: Int,
    val formula: ChordFormula,
)

/**
 * Represents a successfully detected chord.
 *
 * @property name The full display name of the chord (e.g., "Am", "G7", "Cmaj7").
 *   Composed of the root note name plus the chord formula symbol.
 * @property quality A human-readable description of the chord quality
 *   (e.g., "Minor", "Dominant 7th", "Major").
 * @property root The root [Note] of the chord — the note that gives the chord its letter name.
 * @property notes All unique [Note]s that make up the chord.
 * @property matchedFormula The [ChordFormula] that was matched during detection,
 *   providing access to interval data for display purposes. Null when the chord
 *   was not detected via formula matching.
 * @property alternates Other valid chord interpretations of the same pitch classes.
 *   For example, if the primary result is C6, alternates may include Am7.
 */
data class ChordResult(
    val name: String,
    val quality: String,
    val root: Note,
    val notes: List<Note>,
    val matchedFormula: ChordFormula? = null,
    val alternates: List<AlternateChord> = emptyList(),
)
