package com.baijum.singercompanion.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class IntervalExerciseTest {

    @Test
    fun allIntervals_has13() {
        assertEquals(13, Interval.entries.size)
    }

    @Test
    fun unison_zeroSemitones() {
        assertEquals(0, Interval.UNISON.semitones)
    }

    @Test
    fun octave_12Semitones() {
        assertEquals(12, Interval.OCTAVE.semitones)
    }

    @Test
    fun perfectFifth_7Semitones() {
        assertEquals(7, Interval.PERFECT_FIFTH.semitones)
    }

    @Test
    fun intervals_semitonesUnique() {
        val semitones = Interval.entries.map { it.semitones }
        assertEquals(semitones.size, semitones.toSet().size)
    }

    @Test
    fun generate_returnsValidQuestion() {
        val question = IntervalGenerator.generate()
        assertNotNull(question)
        assertTrue(question.rootPitchClass in 0..11)
        assertTrue(question.rootFrequencyHz > 0)
        assertTrue(question.targetFrequencyHz > 0)
    }

    @Test
    fun intervalsForLevel_level1_hasEasyIntervals() {
        val intervals = IntervalGenerator.intervalsForLevel(1)
        assertTrue(intervals.isNotEmpty())
        assertTrue(intervals.all { it.difficulty <= 3 })
    }

    @Test
    fun intervalsForLevel_level4_hasAllIntervals() {
        val intervals = IntervalGenerator.intervalsForLevel(4)
        assertEquals(Interval.entries.size, intervals.size)
    }
}
