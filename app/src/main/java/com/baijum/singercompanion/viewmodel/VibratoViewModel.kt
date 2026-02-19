package com.baijum.singercompanion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.baijum.singercompanion.audio.AudioCaptureEngine
import com.baijum.singercompanion.domain.PitchDetector
import com.baijum.singercompanion.domain.TunerNoteMapper
import com.baijum.singercompanion.domain.VibratoAnalyzer
import com.baijum.singercompanion.domain.VibratoMetrics
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class VibratoUiState(
    val isListening: Boolean = false,
    val metrics: VibratoMetrics? = null,
    val waveformData: FloatArray = FloatArray(0),
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is VibratoUiState) return false
        return isListening == other.isListening &&
            metrics == other.metrics &&
            waveformData.contentEquals(other.waveformData)
    }

    override fun hashCode(): Int {
        var result = isListening.hashCode()
        result = 31 * result + (metrics?.hashCode() ?: 0)
        result = 31 * result + waveformData.contentHashCode()
        return result
    }
}

class VibratoViewModel : ViewModel() {

    companion object {
        /**
         * Pitch detection fires at ~43 Hz (44100 / 1024 hop).
         * 2-second window = ~86 frames.
         */
        private const val PITCH_UPDATE_RATE_HZ = 43f
        private const val WINDOW_FRAMES = 86
        private const val ANALYSIS_INTERVAL = 5
    }

    private val _uiState = MutableStateFlow(VibratoUiState())
    val uiState: StateFlow<VibratoUiState> = _uiState.asStateFlow()

    private val ringBuffer = FloatArray(WINDOW_FRAMES)
    private var ringWritePos = 0
    private var ringFilled = 0
    private var frameCounter = 0

    @Volatile
    private var previousFrequency: Double? = null

    fun startListening() {
        if (_uiState.value.isListening) return
        _uiState.update { it.copy(isListening = true, metrics = null, waveformData = FloatArray(0)) }

        ringBuffer.fill(0f)
        ringWritePos = 0
        ringFilled = 0
        frameCounter = 0
        previousFrequency = null

        AudioCaptureEngine.start(viewModelScope) { buffer ->
            processBuffer(buffer)
        }
    }

    fun stopListening() {
        AudioCaptureEngine.stop()
        _uiState.update {
            it.copy(isListening = false)
        }
    }

    override fun onCleared() {
        super.onCleared()
        AudioCaptureEngine.stop()
    }

    private fun processBuffer(samples: FloatArray) {
        if (!_uiState.value.isListening) return

        val n = samples.size
        if (n == 0 || n and (n - 1) != 0) return

        val pitchResult = PitchDetector.detect(
            samples,
            AudioCaptureEngine.SAMPLE_RATE,
            previousFrequency = previousFrequency,
        )

        val centsOffset: Float
        if (pitchResult != null) {
            previousFrequency = pitchResult.frequencyHz
            val noteInfo = TunerNoteMapper.mapFrequency(pitchResult.frequencyHz)
            centsOffset = noteInfo?.centsDeviation?.toFloat() ?: 0f
        } else {
            previousFrequency = null
            centsOffset = 0f
        }

        ringBuffer[ringWritePos] = centsOffset
        ringWritePos = (ringWritePos + 1) % WINDOW_FRAMES
        if (ringFilled < WINDOW_FRAMES) ringFilled++

        frameCounter++

        if (frameCounter % ANALYSIS_INTERVAL == 0 && ringFilled >= 20) {
            val window = FloatArray(ringFilled)
            for (i in 0 until ringFilled) {
                val idx = (ringWritePos - ringFilled + i + WINDOW_FRAMES) % WINDOW_FRAMES
                window[i] = ringBuffer[idx]
            }

            val metrics = VibratoAnalyzer.analyze(window, PITCH_UPDATE_RATE_HZ)

            _uiState.update {
                it.copy(
                    metrics = metrics,
                    waveformData = window.copyOf(),
                )
            }
        }
    }
}
