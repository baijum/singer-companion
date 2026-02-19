package com.baijum.singercompanion.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OnsetDetectorTest {

    @Test
    fun isOnset_energyJump_detected() {
        assertTrue(OnsetDetector.isOnset(
            currentRms = 0.1f,
            previousRms = 0.02f,
            currentMidiNote = 69.0,
            previousMidiNote = 69.0,
        ))
    }

    @Test
    fun isOnset_pitchJump_detected() {
        assertTrue(OnsetDetector.isOnset(
            currentRms = 0.05f,
            previousRms = 0.05f,
            currentMidiNote = 72.0,
            previousMidiNote = 69.0,
        ))
    }

    @Test
    fun isOnset_steadySignal_notDetected() {
        assertFalse(OnsetDetector.isOnset(
            currentRms = 0.05f,
            previousRms = 0.05f,
            currentMidiNote = 69.0,
            previousMidiNote = 69.0,
        ))
    }

    @Test
    fun isOnset_previousSilence_noEnergyOnset() {
        assertFalse(OnsetDetector.isOnset(
            currentRms = 0.1f,
            previousRms = 0.0001f,
            currentMidiNote = 69.0,
            previousMidiNote = -1.0,
        ))
    }
}

class NoteSegmenterTest {

    @Test
    fun segmenter_singleNote_flushReturnsNote() {
        val seg = NoteSegmenter()
        seg.addFrame(0L, 440.0, 9, 4, 0.0, 0.05f, 0.001f)
        seg.addFrame(50L, 440.0, 9, 4, 0.0, 0.05f, 0.05f)
        seg.addFrame(100L, 440.0, 9, 4, 0.0, 0.05f, 0.05f)
        seg.addFrame(150L, 440.0, 9, 4, 0.0, 0.05f, 0.05f)

        val note = seg.flush(200L)
        assertNotNull(note)
        assertEquals(9, note!!.pitchClass)
        assertEquals(4, note.octave)
        assertEquals(440.0, note.frequencyHz, 0.1)
        assertEquals(0L, note.onsetMs)
    }

    @Test
    fun segmenter_shortNote_flushReturnsNull() {
        val seg = NoteSegmenter()
        seg.addFrame(0L, 440.0, 9, 4, 0.0, 0.05f, 0.001f)
        val note = seg.flush(50L)
        assertNull(note)
    }

    @Test
    fun segmenter_reset_clearsState() {
        val seg = NoteSegmenter()
        seg.addFrame(0L, 440.0, 9, 4, 0.0, 0.05f, 0.001f)
        seg.reset()
        val note = seg.flush(200L)
        assertNull(note)
    }
}
