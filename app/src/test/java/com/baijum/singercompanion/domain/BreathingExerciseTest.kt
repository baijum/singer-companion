package com.baijum.singercompanion.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BreathingExerciseTest {

    @Test
    fun boxBreathing_correctDuration() {
        val box = BreathingPresets.BOX_BREATHING
        assertEquals(16, box.cycleDurationSeconds)
    }

    @Test
    fun boxBreathing_has4Phases() {
        val box = BreathingPresets.BOX_BREATHING
        assertEquals(4, box.phases.size)
    }

    @Test
    fun basicRelaxation_noHoldOut() {
        val basic = BreathingPresets.BASIC_RELAXATION
        val phases = basic.phases
        assertTrue(phases.none { it.first == BreathingPhase.HOLD_OUT })
    }

    @Test
    fun diaphragmatic_noHolds() {
        val diaphragmatic = BreathingPresets.DIAPHRAGMATIC
        val phases = diaphragmatic.phases
        assertTrue(phases.none { it.first == BreathingPhase.HOLD_IN })
        assertTrue(phases.none { it.first == BreathingPhase.HOLD_OUT })
        assertEquals(2, phases.size)
    }

    @Test
    fun allPresets_havePositiveCycles() {
        for (preset in BreathingPresets.ALL) {
            assertTrue("${preset.name} should have positive cycles", preset.cycles > 0)
        }
    }

    @Test
    fun allPresets_havePositiveDuration() {
        for (preset in BreathingPresets.ALL) {
            assertTrue("${preset.name} should have positive duration", preset.cycleDurationSeconds > 0)
        }
    }

    @Test
    fun allPresets_haveInhaleAndExhale() {
        for (preset in BreathingPresets.ALL) {
            assertTrue("${preset.name} should have inhale", preset.inhaleSeconds > 0)
            assertTrue("${preset.name} should have exhale", preset.exhaleSeconds > 0)
        }
    }

    @Test
    fun presetsCount() {
        assertEquals(7, BreathingPresets.ALL.size)
    }

    @Test
    fun relaxation478_correctTimings() {
        val exercise = BreathingPresets.RELAXATION_478
        assertEquals(4, exercise.inhaleSeconds)
        assertEquals(7, exercise.holdInSeconds)
        assertEquals(8, exercise.exhaleSeconds)
        assertEquals(0, exercise.holdOutSeconds)
    }
}
