package com.baijum.singercompanion.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MetronomeEngineTest {

    @Test
    fun intervalMs_120bpm_returns500() {
        val engine = MetronomeEngine(bpm = 120)
        assertEquals(500L, engine.intervalMs)
    }

    @Test
    fun intervalMs_60bpm_returns1000() {
        val engine = MetronomeEngine(bpm = 60)
        assertEquals(1000L, engine.intervalMs)
    }

    @Test
    fun tap_singleTap_returnsNull() {
        val engine = MetronomeEngine()
        assertNull(engine.tap(1000L))
    }

    @Test
    fun tap_twoTapsAt500msInterval_returns120bpm() {
        val engine = MetronomeEngine()
        engine.tap(1000L)
        val bpm = engine.tap(1500L)
        assertEquals(120, bpm)
    }

    @Test
    fun tap_threeTapsAt1sInterval_returns60bpm() {
        val engine = MetronomeEngine()
        engine.tap(0L)
        engine.tap(1000L)
        val bpm = engine.tap(2000L)
        assertEquals(60, bpm)
    }

    @Test
    fun tap_clampedToRange() {
        val engine = MetronomeEngine()
        engine.tap(0L)
        val bpm = engine.tap(10L)
        assertTrue(bpm!! <= 240)
    }

    @Test
    fun resetTaps_clearsHistory() {
        val engine = MetronomeEngine()
        engine.tap(0L)
        engine.tap(500L)
        engine.resetTaps()
        assertNull(engine.tap(1000L))
    }
}
