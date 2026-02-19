package com.baijum.singercompanion.domain

/**
 * Represents a musical note identified by its pitch class.
 *
 * A pitch class is an integer from 0 to 11 that groups together all pitches
 * of the same name regardless of octave (e.g., C2, C3, and C4 all share
 * pitch class 0).
 *
 * @property pitchClass An integer from 0 to 11 (C = 0, C# = 1, ... B = 11).
 * @property name The human-readable name of the note (e.g., "C", "F#").
 */
data class Note(
    val pitchClass: Int,
    val name: String,
)
