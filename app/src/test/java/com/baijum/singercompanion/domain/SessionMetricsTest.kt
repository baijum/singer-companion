package com.baijum.singercompanion.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SessionMetricsTest {

    @Test
    fun calculate_emptyFrames_returnsZeroes() {
        val metrics = SessionMetricsCalculator.calculate(emptyList(), 5000L)
        assertEquals(0f, metrics.accuracyPercent, 0.01f)
        assertEquals(0f, metrics.stabilityScore, 0.01f)
        assertEquals(0, metrics.rangeSemitones)
        assertNull(metrics.lowestNote)
        assertEquals(ScoringTier.NEEDS_WORK, metrics.scoringTier)
    }

    @Test
    fun calculate_perfectPitch_excellentScore() {
        val frames = (1..100).map {
            PitchFrame(
                timestampMs = it * 23L,
                frequencyHz = 440.0,
                midiNote = 69f,
                centsDeviation = 0.0,
            )
        }
        val metrics = SessionMetricsCalculator.calculate(frames, 2300L)
        assertEquals(100f, metrics.accuracyPercent, 0.01f)
        assertEquals(ScoringTier.EXCELLENT, metrics.scoringTier)
        assertEquals(1f, metrics.stabilityScore, 0.01f)
        assertEquals(0, metrics.rangeSemitones)
    }

    @Test
    fun calculate_slightlyOff_goodScore() {
        val frames = (1..100).map {
            PitchFrame(
                timestampMs = it * 23L,
                frequencyHz = 442.0,
                midiNote = 69.08f,
                centsDeviation = 18.0,
            )
        }
        val metrics = SessionMetricsCalculator.calculate(frames, 2300L)
        assertEquals(100f, metrics.accuracyPercent, 0.01f)
        assertEquals(ScoringTier.GOOD, metrics.scoringTier)
    }

    @Test
    fun calculate_veryOff_needsWork() {
        val frames = (1..100).map {
            PitchFrame(
                timestampMs = it * 23L,
                frequencyHz = 460.0,
                midiNote = 70f,
                centsDeviation = 45.0,
            )
        }
        val metrics = SessionMetricsCalculator.calculate(frames, 2300L)
        assertEquals(0f, metrics.accuracyPercent, 0.01f)
        assertEquals(ScoringTier.NEEDS_WORK, metrics.scoringTier)
    }

    @Test
    fun calculate_rangeDetection() {
        val frames = listOf(
            PitchFrame(0L, 261.63, 60f, 0.0),
            PitchFrame(23L, 440.0, 69f, 0.0),
            PitchFrame(46L, 523.25, 72f, 0.0),
        )
        val metrics = SessionMetricsCalculator.calculate(frames, 100L)
        assertEquals(12, metrics.rangeSemitones)
        assertEquals("C4", metrics.lowestNote)
        assertEquals("C5", metrics.highestNote)
    }

    @Test
    fun scoringTier_thresholds() {
        assertEquals(ScoringTier.EXCELLENT, SessionMetricsCalculator.scoringTier(10f))
        assertEquals(ScoringTier.GOOD, SessionMetricsCalculator.scoringTier(20f))
        assertEquals(ScoringTier.FAIR, SessionMetricsCalculator.scoringTier(30f))
        assertEquals(ScoringTier.NEEDS_WORK, SessionMetricsCalculator.scoringTier(50f))
    }
}
