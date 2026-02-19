package com.baijum.singercompanion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.baijum.singercompanion.audio.AudioCaptureEngine
import com.baijum.singercompanion.domain.DifficultyLevel
import com.baijum.singercompanion.domain.IntonationScoring
import com.baijum.singercompanion.domain.IntonationTarget
import com.baijum.singercompanion.domain.PitchDetector
import com.baijum.singercompanion.domain.ToneGenerator
import com.baijum.singercompanion.domain.TunerNoteMapper
import kotlin.math.log2
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class IntonationUiState(
    val targetNote: IntonationTarget? = null,
    val difficulty: DifficultyLevel = DifficultyLevel.EASY,
    val score: Int = 0,
    val streak: Int = 0,
    val bestStreak: Int = 0,
    val isActive: Boolean = false,
    val currentCentsOffset: Float? = null,
    val isHolding: Boolean = false,
    val targetsCompleted: Int = 0,
    val detectedNoteName: String? = null,
)

class IntonationViewModel : ViewModel() {

    companion object {
        private const val SMOOTHING_WINDOW = 5
        private const val MIN_PITCH_CLASS = 0
        private const val MAX_PITCH_CLASS = 11
        private const val MIN_OCTAVE = 3
        private const val MAX_OCTAVE = 4
    }

    private val _uiState = MutableStateFlow(IntonationUiState())
    val uiState: StateFlow<IntonationUiState> = _uiState.asStateFlow()

    private val recentFrequencies = ArrayDeque<Double>(SMOOTHING_WINDOW)
    private var previousFrequency: Double? = null
    private var holdStartMs: Long? = null

    fun setDifficulty(level: DifficultyLevel) {
        _uiState.update { it.copy(difficulty = level) }
    }

    fun start() {
        if (_uiState.value.isActive) return

        recentFrequencies.clear()
        previousFrequency = null
        holdStartMs = null

        _uiState.update {
            it.copy(
                isActive = true,
                score = 0,
                streak = 0,
                bestStreak = 0,
                targetsCompleted = 0,
                currentCentsOffset = null,
                isHolding = false,
                detectedNoteName = null,
                targetNote = generateTarget(),
            )
        }

        AudioCaptureEngine.start(viewModelScope) { buffer ->
            processBuffer(buffer)
        }
    }

    fun stop() {
        AudioCaptureEngine.stop()
        holdStartMs = null
        _uiState.update {
            it.copy(
                isActive = false,
                currentCentsOffset = null,
                isHolding = false,
                detectedNoteName = null,
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        AudioCaptureEngine.stop()
    }

    private fun generateTarget(): IntonationTarget {
        val pitchClass = (MIN_PITCH_CLASS..MAX_PITCH_CLASS).random()
        val octave = (MIN_OCTAVE..MAX_OCTAVE).random()
        val frequencyHz = ToneGenerator.noteFrequency(pitchClass, octave)
        val noteInfo = TunerNoteMapper.mapFrequency(frequencyHz)
        val noteName = noteInfo?.let { "${it.noteName}${it.octave}" } ?: "?"
        return IntonationTarget(
            pitchClass = pitchClass,
            octave = octave,
            noteName = noteName,
            frequencyHz = frequencyHz,
        )
    }

    private fun processBuffer(samples: FloatArray) {
        if (!_uiState.value.isActive) return

        val n = samples.size
        if (n == 0 || n and (n - 1) != 0) return

        val rms = PitchDetector.rms(samples)
        if (rms < 0.005f) {
            previousFrequency = null
            recentFrequencies.clear()
            holdStartMs = null
            _uiState.update {
                it.copy(
                    currentCentsOffset = null,
                    isHolding = false,
                    detectedNoteName = null,
                )
            }
            return
        }

        val result = PitchDetector.detect(
            samples,
            AudioCaptureEngine.SAMPLE_RATE,
            previousFrequency = previousFrequency,
        ) ?: return

        previousFrequency = result.frequencyHz

        recentFrequencies.addLast(result.frequencyHz)
        if (recentFrequencies.size > SMOOTHING_WINDOW) {
            recentFrequencies.removeFirst()
        }
        val smoothedHz = medianFrequency()

        evaluateFrame(smoothedHz)
    }

    private fun evaluateFrame(frequencyHz: Double) {
        val state = _uiState.value
        val target = state.targetNote ?: return
        if (target.frequencyHz <= 0.0) return

        val centsOffset = (1200.0 * log2(frequencyHz / target.frequencyHz)).toFloat()
        val noteInfo = TunerNoteMapper.mapFrequency(frequencyHz)
        val detectedName = noteInfo?.let { "${it.noteName}${it.octave}" }

        val withinThreshold = kotlin.math.abs(centsOffset) <= state.difficulty.centsThreshold
        val now = System.currentTimeMillis()

        if (withinThreshold) {
            if (holdStartMs == null) {
                holdStartMs = now
            }
            val holdMs = now - (holdStartMs ?: now)

            if (holdMs >= state.difficulty.holdDurationMs) {
                val points = IntonationScoring.calculatePoints(
                    centsOffset, state.difficulty, holdMs,
                )
                val newStreak = state.streak + 1
                val newBest = maxOf(state.bestStreak, newStreak)
                holdStartMs = null

                _uiState.update {
                    it.copy(
                        score = it.score + points,
                        streak = newStreak,
                        bestStreak = newBest,
                        targetsCompleted = it.targetsCompleted + 1,
                        currentCentsOffset = centsOffset,
                        isHolding = false,
                        detectedNoteName = detectedName,
                        targetNote = generateTarget(),
                    )
                }
                return
            }

            _uiState.update {
                it.copy(
                    currentCentsOffset = centsOffset,
                    isHolding = true,
                    detectedNoteName = detectedName,
                )
            }
        } else {
            if (holdStartMs != null) {
                holdStartMs = null
                _uiState.update {
                    it.copy(streak = 0)
                }
            }
            _uiState.update {
                it.copy(
                    currentCentsOffset = centsOffset,
                    isHolding = false,
                    detectedNoteName = detectedName,
                )
            }
        }
    }

    private fun medianFrequency(): Double {
        val sorted = recentFrequencies.sorted()
        val mid = sorted.size / 2
        return if (sorted.size % 2 == 0 && sorted.size >= 2) {
            (sorted[mid - 1] + sorted[mid]) / 2.0
        } else {
            sorted[mid]
        }
    }
}
