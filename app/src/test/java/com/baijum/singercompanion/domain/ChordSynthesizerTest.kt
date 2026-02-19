package com.baijum.singercompanion.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class ChordSynthesizerTest {

    @Test
    fun chordFrequencies_cMajorTriad() {
        val freqs = ChordSynthesizer.chordFrequencies(0, 4, ChordSynthesizer.MAJOR_TRIAD)
        assertEquals(3, freqs.size)
        assertEquals(261.63, freqs[0], 0.5)
        assertEquals(329.63, freqs[1], 0.5)
        assertEquals(392.0, freqs[2], 0.5)
    }

    @Test
    fun chordFrequencies_aMinorTriad() {
        val freqs = ChordSynthesizer.chordFrequencies(9, 3, ChordSynthesizer.MINOR_TRIAD)
        assertEquals(3, freqs.size)
        assertEquals(220.0, freqs[0], 0.5)
    }

    @Test
    fun synthesizeChord_correctLength() {
        val freqs = listOf(261.63, 329.63, 392.0)
        val buffer = ChordSynthesizer.synthesizeChord(freqs, 44100, 44100)
        assertEquals(44100, buffer.size)
    }

    @Test
    fun synthesizeChord_notSilent() {
        val freqs = listOf(261.63, 329.63, 392.0)
        val buffer = ChordSynthesizer.synthesizeChord(freqs, 44100, 4096)
        assertTrue(buffer.any { abs(it) > 0.01f })
    }

    @Test
    fun rootSemitonesForDegree_correctMapping() {
        assertEquals(0, ChordSynthesizer.rootSemitonesForDegree(1))
        assertEquals(2, ChordSynthesizer.rootSemitonesForDegree(2))
        assertEquals(4, ChordSynthesizer.rootSemitonesForDegree(3))
        assertEquals(5, ChordSynthesizer.rootSemitonesForDegree(4))
        assertEquals(7, ChordSynthesizer.rootSemitonesForDegree(5))
        assertEquals(9, ChordSynthesizer.rootSemitonesForDegree(6))
        assertEquals(11, ChordSynthesizer.rootSemitonesForDegree(7))
    }
}
