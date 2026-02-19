package com.baijum.singercompanion.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VocalLoadCalculatorTest {

    @Test
    fun zone_zeroPractice_safe() {
        assertEquals(VocalLoadZone.SAFE, VocalLoadCalculator.zone(0))
    }

    @Test
    fun zone_30minutes_safe() {
        assertEquals(VocalLoadZone.SAFE, VocalLoadCalculator.zone(30))
    }

    @Test
    fun zone_60minutes_moderate() {
        assertEquals(VocalLoadZone.MODERATE, VocalLoadCalculator.zone(60))
    }

    @Test
    fun zone_100minutes_heavy() {
        assertEquals(VocalLoadZone.HEAVY, VocalLoadCalculator.zone(100))
    }

    @Test
    fun zone_150minutes_overload() {
        assertEquals(VocalLoadZone.OVERLOAD, VocalLoadCalculator.zone(150))
    }

    @Test
    fun progress_atLimit_returns1() {
        assertEquals(1f, VocalLoadCalculator.progress(120), 0.01f)
    }

    @Test
    fun progress_atHalf_returnsHalf() {
        assertEquals(0.5f, VocalLoadCalculator.progress(60), 0.01f)
    }

    @Test
    fun progress_clampedAbove1() {
        assertEquals(1f, VocalLoadCalculator.progress(200), 0.01f)
    }

    @Test
    fun shouldRemindHydration_recentReminder_false() {
        val now = System.currentTimeMillis()
        assertFalse(VocalLoadCalculator.shouldRemindHydration(now - 60_000L, now))
    }

    @Test
    fun shouldRemindHydration_oldReminder_true() {
        val now = System.currentTimeMillis()
        assertTrue(VocalLoadCalculator.shouldRemindHydration(now - 25 * 60_000L, now))
    }
}
