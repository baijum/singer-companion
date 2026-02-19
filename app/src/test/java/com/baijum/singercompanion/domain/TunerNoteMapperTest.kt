package com.baijum.singercompanion.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import kotlin.math.abs

class TunerNoteMapperTest {

    @Test
    fun mapFrequency_a4_exactlyInTune() {
        val info = TunerNoteMapper.mapFrequency(440.0)
        assertNotNull(info)
        assertEquals("A", info!!.noteName)
        assertEquals(4, info.octave)
        assertEquals(9, info.pitchClass)
        assertEquals(0.0, info.centsDeviation, 0.5)
    }

    @Test
    fun mapFrequency_c4() {
        val info = TunerNoteMapper.mapFrequency(261.63)
        assertNotNull(info)
        assertEquals("C", info!!.noteName)
        assertEquals(4, info.octave)
        assertEquals(0, info.pitchClass)
    }

    @Test
    fun mapFrequency_sharp_positiveCents() {
        val info = TunerNoteMapper.mapFrequency(445.0)
        assertNotNull(info)
        assertEquals("A", info!!.noteName)
        assert(info.centsDeviation > 0)
    }

    @Test
    fun mapFrequency_flat_negativeCents() {
        val info = TunerNoteMapper.mapFrequency(435.0)
        assertNotNull(info)
        assertEquals("A", info!!.noteName)
        assert(info.centsDeviation < 0)
    }

    @Test
    fun mapFrequency_customA4Reference() {
        val info = TunerNoteMapper.mapFrequency(432.0, a4Reference = 432.0)
        assertNotNull(info)
        assertEquals("A", info!!.noteName)
        assertEquals(0.0, info.centsDeviation, 0.5)
    }

    @Test
    fun mapFrequency_zeroHz_returnsNull() {
        assertNull(TunerNoteMapper.mapFrequency(0.0))
    }

    @Test
    fun mapFrequency_negativeHz_returnsNull() {
        assertNull(TunerNoteMapper.mapFrequency(-100.0))
    }

    @Test
    fun mapFrequency_centsWithinRange() {
        val info = TunerNoteMapper.mapFrequency(440.0)
        assertNotNull(info)
        assert(abs(info!!.centsDeviation) <= 50.0)
    }
}
