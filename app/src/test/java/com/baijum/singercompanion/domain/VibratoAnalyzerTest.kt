package com.baijum.singercompanion.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.sin

class VibratoAnalyzerTest {

    @Test
    fun analyze_tooFewSamples_noVibrato() {
        val offsets = FloatArray(10) { 0f }
        val result = VibratoAnalyzer.analyze(offsets, 43f)
        assertFalse(result.isVibratoDetected)
    }

    @Test
    fun analyze_flatSignal_noVibrato() {
        val offsets = FloatArray(100) { 0f }
        val result = VibratoAnalyzer.analyze(offsets, 43f)
        assertFalse(result.isVibratoDetected)
    }

    @Test
    fun analyze_sinusoidalVibrato_detected() {
        val sampleRate = 43f
        val vibratoRateHz = 6.0
        val vibratoExtentCents = 40f
        val numSamples = 200

        val offsets = FloatArray(numSamples) { i ->
            (vibratoExtentCents * sin(2.0 * PI * vibratoRateHz * i / sampleRate)).toFloat()
        }

        val result = VibratoAnalyzer.analyze(offsets, sampleRate)
        assertTrue(result.isVibratoDetected)
        assertEquals(vibratoRateHz.toFloat(), result.rateHz, 1.5f)
        assertTrue(result.extentCents > 15f)
        assertTrue(result.consistency > 0.4f)
    }

    @Test
    fun analyze_randomNoise_noVibrato() {
        val random = java.util.Random(42)
        val offsets = FloatArray(100) { (random.nextGaussian() * 5).toFloat() }
        val result = VibratoAnalyzer.analyze(offsets, 43f)
        assertFalse(result.isVibratoDetected)
    }

    @Test
    fun analyze_tinyOscillation_belowExtentThreshold_noVibrato() {
        val sampleRate = 43f
        val vibratoRateHz = 6.0
        val tinyExtent = 3f
        val offsets = FloatArray(200) { i ->
            (tinyExtent * sin(2.0 * PI * vibratoRateHz * i / sampleRate)).toFloat()
        }
        val result = VibratoAnalyzer.analyze(offsets, sampleRate)
        assertFalse(result.isVibratoDetected)
    }
}
