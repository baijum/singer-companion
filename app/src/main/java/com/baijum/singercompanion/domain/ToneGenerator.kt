package com.baijum.singercompanion.domain

import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin

object ToneGenerator {

    private const val TWO_PI = 2.0 * PI

    fun noteFrequency(pitchClass: Int, octave: Int, a4Reference: Double = 440.0): Double {
        val midiNote = (octave + 1) * 12 + pitchClass
        return a4Reference * 2.0.pow((midiNote - 69).toDouble() / 12.0)
    }

    fun generateSine(
        frequencyHz: Double,
        sampleRate: Int,
        durationSamples: Int,
        amplitude: Float = 0.8f,
        startPhase: Double = 0.0,
    ): FloatArray {
        val buffer = FloatArray(durationSamples)
        val phaseIncrement = TWO_PI * frequencyHz / sampleRate
        var phase = startPhase
        for (i in 0 until durationSamples) {
            buffer[i] = (amplitude * sin(phase)).toFloat()
            phase += phaseIncrement
            if (phase > TWO_PI) phase -= TWO_PI
        }
        return buffer
    }

    fun generateAdditive(
        fundamentalHz: Double,
        harmonicAmplitudes: FloatArray,
        sampleRate: Int,
        durationSamples: Int,
        baseAmplitude: Float = 0.6f,
    ): FloatArray {
        val buffer = FloatArray(durationSamples)
        for ((index, amp) in harmonicAmplitudes.withIndex()) {
            if (amp <= 0f) continue
            val freq = fundamentalHz * (index + 1)
            val phaseInc = TWO_PI * freq / sampleRate
            var phase = 0.0
            for (i in 0 until durationSamples) {
                buffer[i] += (baseAmplitude * amp * sin(phase)).toFloat()
                phase += phaseInc
                if (phase > TWO_PI) phase -= TWO_PI
            }
        }
        return buffer
    }

    fun generateTanpuraDrone(
        tonicHz: Double,
        sampleRate: Int,
        durationSamples: Int,
        amplitude: Float = 0.5f,
    ): FloatArray {
        val buffer = FloatArray(durationSamples)
        val fifthHz = tonicHz * 3.0 / 2.0
        val octaveHz = tonicHz * 2.0

        val strings = listOf(
            fifthHz to 0.7f,
            octaveHz to 0.85f,
            octaveHz to 0.85f,
            tonicHz to 1.0f,
        )

        for ((freq, relAmp) in strings) {
            val harmonics = floatArrayOf(relAmp, relAmp * 0.5f, relAmp * 0.25f, relAmp * 0.12f)
            val stringBuf = generateAdditive(freq, harmonics, sampleRate, durationSamples, amplitude * 0.25f)
            for (i in buffer.indices) {
                buffer[i] += stringBuf[i]
            }
        }
        return buffer
    }

    fun applyEnvelope(buffer: FloatArray, envelope: Envelope): FloatArray {
        val result = buffer.copyOf()
        val totalSamples = result.size
        val attackSamples = envelope.attackSamples.coerceAtMost(totalSamples)
        val releaseSamples = envelope.releaseSamples.coerceAtMost(totalSamples - attackSamples)

        for (i in 0 until attackSamples) {
            result[i] *= i.toFloat() / attackSamples
        }
        val releaseStart = totalSamples - releaseSamples
        for (i in releaseStart until totalSamples) {
            result[i] *= (totalSamples - i).toFloat() / releaseSamples
        }
        return result
    }

    fun applyFade(buffer: FloatArray, fadeSamples: Int): FloatArray {
        val result = buffer.copyOf()
        val fade = fadeSamples.coerceAtMost(result.size / 2)
        for (i in 0 until fade) {
            val gain = i.toFloat() / fade
            result[i] *= gain
            result[result.size - 1 - i] *= gain
        }
        return result
    }
}

data class Envelope(
    val attackSamples: Int,
    val releaseSamples: Int,
)
