package com.baijum.singercompanion.domain

import kotlin.math.abs
import kotlin.math.log2
import kotlin.math.roundToInt
import kotlin.math.sqrt

data class SessionMetrics(
    val durationSeconds: Int,
    val accuracyPercent: Float,
    val avgCentsOffset: Float,
    val stabilityScore: Float,
    val lowestNote: String?,
    val highestNote: String?,
    val rangeSemitones: Int,
    val scoringTier: ScoringTier,
    val totalVoicedFrames: Int,
    val totalFrames: Int,
)

enum class ScoringTier(val label: String) {
    EXCELLENT("Spot on"),
    GOOD("In tune"),
    FAIR("Close"),
    NEEDS_WORK("Keep practicing"),
}

data class PitchFrame(
    val timestampMs: Long,
    val frequencyHz: Double,
    val midiNote: Float,
    val centsDeviation: Double,
)

object SessionMetricsCalculator {

    private const val IN_TUNE_THRESHOLD_CENTS = 20.0

    fun calculate(
        pitchFrames: List<PitchFrame>,
        durationMs: Long,
    ): SessionMetrics {
        val durationSeconds = (durationMs / 1000).toInt().coerceAtLeast(1)
        val totalFrames = pitchFrames.size

        if (pitchFrames.isEmpty()) {
            return SessionMetrics(
                durationSeconds = durationSeconds,
                accuracyPercent = 0f,
                avgCentsOffset = 0f,
                stabilityScore = 0f,
                lowestNote = null,
                highestNote = null,
                rangeSemitones = 0,
                scoringTier = ScoringTier.NEEDS_WORK,
                totalVoicedFrames = 0,
                totalFrames = 0,
            )
        }

        val inTuneCount = pitchFrames.count { abs(it.centsDeviation) <= IN_TUNE_THRESHOLD_CENTS }
        val accuracyPercent = (inTuneCount.toFloat() / totalFrames) * 100f

        val absCentsSum = pitchFrames.sumOf { abs(it.centsDeviation) }
        val avgCentsOffset = (absCentsSum / totalFrames).toFloat()

        val meanCents = pitchFrames.sumOf { it.centsDeviation } / totalFrames
        val variance = pitchFrames.sumOf { (it.centsDeviation - meanCents).let { d -> d * d } } / totalFrames
        val stdDev = sqrt(variance).toFloat()
        val stabilityScore = (1f - (stdDev / 50f).coerceAtMost(1f)).coerceAtLeast(0f)

        val minMidi = pitchFrames.minOf { it.midiNote.roundToInt() }
        val maxMidi = pitchFrames.maxOf { it.midiNote.roundToInt() }
        val rangeSemitones = maxMidi - minMidi

        val lowestNote = midiToNoteName(minMidi)
        val highestNote = midiToNoteName(maxMidi)

        val tier = scoringTier(avgCentsOffset)

        return SessionMetrics(
            durationSeconds = durationSeconds,
            accuracyPercent = accuracyPercent,
            avgCentsOffset = avgCentsOffset,
            stabilityScore = stabilityScore,
            lowestNote = lowestNote,
            highestNote = highestNote,
            rangeSemitones = rangeSemitones,
            scoringTier = tier,
            totalVoicedFrames = totalFrames,
            totalFrames = totalFrames,
        )
    }

    fun scoringTier(avgCents: Float): ScoringTier = when {
        avgCents < 15f -> ScoringTier.EXCELLENT
        avgCents < 25f -> ScoringTier.GOOD
        avgCents < 40f -> ScoringTier.FAIR
        else -> ScoringTier.NEEDS_WORK
    }

    private fun midiToNoteName(midi: Int): String {
        val noteNames = listOf("C", "C#", "D", "Eb", "E", "F", "F#", "G", "Ab", "A", "Bb", "B")
        val pitchClass = ((midi % 12) + 12) % 12
        val octave = (midi / 12) - 1
        return "${noteNames[pitchClass]}$octave"
    }
}
