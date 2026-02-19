package com.baijum.singercompanion.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WarmUpPatternTest {

    @Test
    fun allPatterns_has7() {
        assertEquals(7, WarmUpPatterns.ALL.size)
    }

    @Test
    fun allPatterns_haveNonEmptyDegrees() {
        for (pattern in WarmUpPatterns.ALL) {
            assertTrue("${pattern.name} should have degrees", pattern.degrees.isNotEmpty())
        }
    }

    @Test
    fun allPatterns_degreesInRange() {
        for (pattern in WarmUpPatterns.ALL) {
            for (degree in pattern.degrees) {
                assertTrue("${pattern.name}: degree $degree should be >= 1", degree >= 1)
                assertTrue("${pattern.name}: degree $degree should be <= 15", degree <= 15)
            }
        }
    }

    @Test
    fun fiveNoteScale_startsAndEndsOnOne() {
        val pattern = WarmUpPatterns.FIVE_NOTE_SCALE
        assertEquals(1, pattern.degrees.first())
        assertEquals(1, pattern.degrees.last())
    }

    @Test
    fun octaveArpeggio_reachesOctave() {
        val pattern = WarmUpPatterns.OCTAVE_ARPEGGIO
        assertTrue(pattern.degrees.contains(8))
    }

    @Test
    fun allPatterns_haveDescriptions() {
        for (pattern in WarmUpPatterns.ALL) {
            assertTrue("${pattern.name} should have description", pattern.description.isNotEmpty())
        }
    }
}
