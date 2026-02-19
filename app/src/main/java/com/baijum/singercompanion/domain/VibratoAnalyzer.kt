package com.baijum.singercompanion.domain

import kotlin.math.sqrt

data class VibratoMetrics(
    val rateHz: Float,
    val extentCents: Float,
    val consistency: Float,
    val isVibratoDetected: Boolean,
)

object VibratoAnalyzer {
    private const val MIN_VIBRATO_RATE_HZ = 3.5f
    private const val MAX_VIBRATO_RATE_HZ = 9.0f
    private const val MIN_EXTENT_CENTS = 15f
    private const val CONSISTENCY_THRESHOLD = 0.4f

    /**
     * Analyze a window of cents-offset values sampled at the given rate.
     * Uses autocorrelation to find the dominant oscillation period in the
     * vibrato frequency range (3.5–9 Hz).
     */
    fun analyze(
        centsOffsets: FloatArray,
        sampleRateHz: Float,
    ): VibratoMetrics {
        if (centsOffsets.size < 20) return noVibrato()

        val mean = centsOffsets.average().toFloat()
        val centered = FloatArray(centsOffsets.size) { centsOffsets[it] - mean }

        val minLag = (sampleRateHz / MAX_VIBRATO_RATE_HZ).toInt().coerceAtLeast(1)
        val maxLag = (sampleRateHz / MIN_VIBRATO_RATE_HZ).toInt().coerceAtMost(centered.size / 2)

        if (minLag >= maxLag) return noVibrato()

        var bestLag = minLag
        var bestCorr = Float.MIN_VALUE
        val zeroLagCorr = autocorrelation(centered, 0)

        for (lag in minLag..maxLag) {
            val corr = autocorrelation(centered, lag)
            if (corr > bestCorr) {
                bestCorr = corr
                bestLag = lag
            }
        }

        val normalizedCorr = if (zeroLagCorr > 0) bestCorr / zeroLagCorr else 0f
        val rateHz = sampleRateHz / bestLag

        var sumSq = 0f
        for (v in centered) sumSq += v * v
        val extent = 2f * sqrt(sumSq / centered.size)

        val isVibrato = normalizedCorr > CONSISTENCY_THRESHOLD && extent > MIN_EXTENT_CENTS

        return VibratoMetrics(
            rateHz = if (isVibrato) rateHz else 0f,
            extentCents = if (isVibrato) extent else 0f,
            consistency = normalizedCorr.coerceIn(0f, 1f),
            isVibratoDetected = isVibrato,
        )
    }

    private fun autocorrelation(signal: FloatArray, lag: Int): Float {
        var sum = 0f
        for (i in 0 until signal.size - lag) {
            sum += signal[i] * signal[i + lag]
        }
        return sum / (signal.size - lag)
    }

    private fun noVibrato() = VibratoMetrics(0f, 0f, 0f, false)
}
