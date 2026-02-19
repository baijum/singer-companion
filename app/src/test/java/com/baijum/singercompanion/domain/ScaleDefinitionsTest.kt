package com.baijum.singercompanion.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScaleDefinitionsTest {

    @Test
    fun majorScale_has7Intervals() {
        assertEquals(7, ScaleType.MAJOR.intervals.size)
    }

    @Test
    fun majorScale_startsAtZero() {
        assertEquals(0, ScaleType.MAJOR.intervals.first())
    }

    @Test
    fun majorScale_correctIntervals() {
        assertEquals(listOf(0, 2, 4, 5, 7, 9, 11), ScaleType.MAJOR.intervals)
    }

    @Test
    fun naturalMinor_correctIntervals() {
        assertEquals(listOf(0, 2, 3, 5, 7, 8, 10), ScaleType.NATURAL_MINOR.intervals)
    }

    @Test
    fun pentatonicMajor_has5Intervals() {
        assertEquals(5, ScaleType.PENTATONIC_MAJOR.intervals.size)
    }

    @Test
    fun allScales_startAtZero() {
        for (scale in ScaleType.entries) {
            assertEquals("${scale.label} should start at 0", 0, scale.intervals.first())
        }
    }

    @Test
    fun allScales_intervalsAscending() {
        for (scale in ScaleType.entries) {
            val intervals = scale.intervals
            for (i in 1 until intervals.size) {
                assertTrue(
                    "${scale.label}: interval $i should be > interval ${i - 1}",
                    intervals[i] > intervals[i - 1],
                )
            }
        }
    }

    @Test
    fun allScales_intervalsBelowOctave() {
        for (scale in ScaleType.entries) {
            assertTrue(
                "${scale.label}: max interval should be < 12",
                scale.intervals.last() < 12,
            )
        }
    }

    @Test
    fun solfegeNames_diatonic_has7() {
        assertEquals(7, SolfegeNames.DIATONIC.size)
    }

    @Test
    fun solfegeNames_chromatic_has12() {
        assertEquals(12, SolfegeNames.CHROMATIC_SHARP.size)
        assertEquals(12, SolfegeNames.CHROMATIC_FLAT.size)
    }

    @Test
    fun solfegeNames_nameForDegree_valid() {
        assertEquals("Do", SolfegeNames.nameForDegree(0))
        assertEquals("Ti", SolfegeNames.nameForDegree(6))
    }

    @Test
    fun solfegeNames_nameForDegree_outOfRange() {
        assertEquals("?", SolfegeNames.nameForDegree(99))
    }
}
