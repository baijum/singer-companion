package com.baijum.singercompanion.domain

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class ToneGeneratorTest {

    @Test
    fun noteFrequency_a4_returns440() {
        val freq = ToneGenerator.noteFrequency(pitchClass = 9, octave = 4)
        assertEquals(440.0, freq, 0.01)
    }

    @Test
    fun noteFrequency_c4_returns261() {
        val freq = ToneGenerator.noteFrequency(pitchClass = 0, octave = 4)
        assertEquals(261.63, freq, 0.1)
    }

    @Test
    fun noteFrequency_customA4Reference() {
        val freq = ToneGenerator.noteFrequency(pitchClass = 9, octave = 4, a4Reference = 432.0)
        assertEquals(432.0, freq, 0.01)
    }

    @Test
    fun noteFrequency_octaveRelationship() {
        val c3 = ToneGenerator.noteFrequency(0, 3)
        val c4 = ToneGenerator.noteFrequency(0, 4)
        assertEquals(c3 * 2.0, c4, 0.01)
    }

    @Test
    fun generateSine_correctLength() {
        val buffer = ToneGenerator.generateSine(440.0, 44100, 4096)
        assertEquals(4096, buffer.size)
    }

    @Test
    fun generateSine_withinAmplitudeRange() {
        val buffer = ToneGenerator.generateSine(440.0, 44100, 44100, amplitude = 0.8f)
        assertTrue(buffer.all { abs(it) <= 0.81f })
    }

    @Test
    fun generateSine_notSilent() {
        val buffer = ToneGenerator.generateSine(440.0, 44100, 4096)
        assertTrue(buffer.any { abs(it) > 0.1f })
    }

    @Test
    fun generateAdditive_correctLength() {
        val harmonics = floatArrayOf(1.0f, 0.5f, 0.25f)
        val buffer = ToneGenerator.generateAdditive(440.0, harmonics, 44100, 4096)
        assertEquals(4096, buffer.size)
    }

    @Test
    fun generateAdditive_notSilent() {
        val harmonics = floatArrayOf(1.0f, 0.5f)
        val buffer = ToneGenerator.generateAdditive(440.0, harmonics, 44100, 4096)
        assertTrue(buffer.any { abs(it) > 0.01f })
    }

    @Test
    fun generateTanpuraDrone_correctLength() {
        val buffer = ToneGenerator.generateTanpuraDrone(261.63, 44100, 44100)
        assertEquals(44100, buffer.size)
    }

    @Test
    fun generateTanpuraDrone_notSilent() {
        val buffer = ToneGenerator.generateTanpuraDrone(261.63, 44100, 4096)
        assertTrue(buffer.any { abs(it) > 0.01f })
    }

    @Test
    fun applyFade_startsAndEndsSilent() {
        val buffer = FloatArray(1000) { 1.0f }
        val faded = ToneGenerator.applyFade(buffer, 100)
        assertEquals(0f, faded[0], 0.001f)
        assertEquals(0f, faded[999], 0.001f)
        assertEquals(1.0f, faded[500], 0.001f)
    }

    @Test
    fun applyEnvelope_startsAtZero() {
        val buffer = FloatArray(1000) { 1.0f }
        val result = ToneGenerator.applyEnvelope(buffer, Envelope(100, 100))
        assertEquals(0f, result[0], 0.001f)
        assertTrue(result[50] < 1.0f)
        assertEquals(1.0f, result[500], 0.001f)
    }
}
