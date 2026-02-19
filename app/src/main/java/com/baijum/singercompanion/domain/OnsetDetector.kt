package com.baijum.singercompanion.domain

import kotlin.math.abs

data class DetectedNote(
    val pitchClass: Int,
    val octave: Int,
    val frequencyHz: Double,
    val onsetMs: Long,
    val offsetMs: Long,
    val avgCentsDeviation: Double,
)

object OnsetDetector {
    const val MIN_NOTE_DURATION_MS = 100L
    private const val PITCH_JUMP_THRESHOLD_SEMITONES = 1.0
    private const val RMS_JUMP_RATIO = 2.0
    private const val MIN_RMS_FOR_ENERGY_ONSET = 0.001f

    fun isOnset(
        currentRms: Float,
        previousRms: Float,
        currentMidiNote: Double,
        previousMidiNote: Double,
    ): Boolean {
        val energyJump = previousRms >= MIN_RMS_FOR_ENERGY_ONSET &&
            currentRms > previousRms * RMS_JUMP_RATIO
        val pitchJump = previousMidiNote >= 0 &&
            abs(currentMidiNote - previousMidiNote) > PITCH_JUMP_THRESHOLD_SEMITONES
        return energyJump || pitchJump
    }
}

class NoteSegmenter {
    private var currentNoteStart: Long = 0L
    private var lastFrameTimestamp: Long = 0L
    private var currentPitchClass: Int = -1
    private var currentOctave: Int = -1
    private var frequencies = mutableListOf<Double>()
    private var centsDeviations = mutableListOf<Double>()
    private var previousMidiNote: Double = -1.0

    fun addFrame(
        timestampMs: Long,
        frequencyHz: Double,
        pitchClass: Int,
        octave: Int,
        centsDeviation: Double,
        rms: Float,
        previousRms: Float,
    ): DetectedNote? {
        val midiNote = if (frequencyHz > 0) 12.0 * (kotlin.math.log2(frequencyHz / 440.0) + 4.0) + 69.0 else -1.0
        val onset = OnsetDetector.isOnset(rms, previousRms, midiNote, previousMidiNote)
        previousMidiNote = midiNote

        if (currentPitchClass >= 0 && onset && frequencies.isNotEmpty()) {
            val duration = lastFrameTimestamp - currentNoteStart
            val result = if (duration >= OnsetDetector.MIN_NOTE_DURATION_MS) {
                DetectedNote(
                    pitchClass = currentPitchClass,
                    octave = currentOctave,
                    frequencyHz = frequencies.average(),
                    onsetMs = currentNoteStart,
                    offsetMs = lastFrameTimestamp,
                    avgCentsDeviation = centsDeviations.average(),
                )
            } else null
            startNewNote(timestampMs, frequencyHz, pitchClass, octave, centsDeviation)
            return result
        }

        if (currentPitchClass >= 0) {
            frequencies.add(frequencyHz)
            centsDeviations.add(centsDeviation)
        } else {
            startNewNote(timestampMs, frequencyHz, pitchClass, octave, centsDeviation)
        }
        lastFrameTimestamp = timestampMs
        return null
    }

    private fun startNewNote(
        timestampMs: Long,
        frequencyHz: Double,
        pitchClass: Int,
        octave: Int,
        centsDeviation: Double,
    ) {
        currentNoteStart = timestampMs
        lastFrameTimestamp = timestampMs
        currentPitchClass = pitchClass
        currentOctave = octave
        frequencies.clear()
        centsDeviations.clear()
        if (pitchClass >= 0) {
            frequencies.add(frequencyHz)
            centsDeviations.add(centsDeviation)
        }
    }

    fun flush(timestampMs: Long): DetectedNote? {
        if (currentPitchClass < 0 || frequencies.isEmpty()) return null
        val duration = timestampMs - currentNoteStart
        return if (duration >= OnsetDetector.MIN_NOTE_DURATION_MS) {
            DetectedNote(
                pitchClass = currentPitchClass,
                octave = currentOctave,
                frequencyHz = frequencies.average(),
                onsetMs = currentNoteStart,
                offsetMs = timestampMs,
                avgCentsDeviation = centsDeviations.average(),
            )
        } else null
    }

    fun reset() {
        currentNoteStart = 0L
        lastFrameTimestamp = 0L
        currentPitchClass = -1
        currentOctave = -1
        frequencies.clear()
        centsDeviations.clear()
        previousMidiNote = -1.0
    }
}
