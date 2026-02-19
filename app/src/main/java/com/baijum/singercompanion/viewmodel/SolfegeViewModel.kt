package com.baijum.singercompanion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.baijum.singercompanion.audio.AudioCaptureEngine
import com.baijum.singercompanion.domain.PitchDetector
import com.baijum.singercompanion.domain.ScaleType
import com.baijum.singercompanion.domain.SolfegeNames
import com.baijum.singercompanion.domain.SolfegeSystem
import com.baijum.singercompanion.domain.ToneGenerator
import com.baijum.singercompanion.domain.TunerNoteMapper
import kotlin.math.abs
import kotlin.math.log2
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SolfegeUiState(
    val selectedKey: Int = 0,
    val selectedScale: ScaleType = ScaleType.MAJOR,
    val solfegeSystem: SolfegeSystem = SolfegeSystem.MOVABLE_DO,
    val currentDegreeIndex: Int = 0,
    val isListening: Boolean = false,
    val degreeAccuracy: Map<Int, Float> = emptyMap(),
    val lastCentsDeviation: Double? = null,
    val detectedFrequencyHz: Double? = null,
    val detectedNoteName: String? = null,
    val targetFrequencyHz: Double = 0.0,
    val targetNoteName: String = "",
    val targetSolfegeName: String = "Do",
) {
    val scaleDegreeSolfegeNames: List<String>
        get() = selectedScale.intervals.mapIndexed { index, _ ->
            SolfegeNames.nameForDegree(index)
        }
}

class SolfegeViewModel : ViewModel() {

    companion object {
        private const val DEFAULT_OCTAVE = 4
        private const val IN_TUNE_THRESHOLD_CENTS = 20.0
        private const val SMOOTHING_WINDOW = 5
    }

    private val _uiState = MutableStateFlow(SolfegeUiState())
    val uiState: StateFlow<SolfegeUiState> = _uiState.asStateFlow()

    private val recentFrequencies = ArrayDeque<Double>(SMOOTHING_WINDOW)
    private var previousFrequency: Double? = null
    private val accuracyHistory = mutableMapOf<Int, MutableList<Boolean>>()

    init {
        updateTargetInfo()
    }

    fun setKey(pitchClass: Int) {
        _uiState.update { it.copy(selectedKey = pitchClass.coerceIn(0, 11)) }
        updateTargetInfo()
    }

    fun setScale(scale: ScaleType) {
        val newDegree = _uiState.value.currentDegreeIndex.coerceAtMost(scale.intervals.lastIndex)
        _uiState.update { it.copy(selectedScale = scale, currentDegreeIndex = newDegree) }
        updateTargetInfo()
    }

    fun setSolfegeSystem(system: SolfegeSystem) {
        _uiState.update { it.copy(solfegeSystem = system) }
        updateTargetInfo()
    }

    fun advanceDegree() {
        val state = _uiState.value
        val maxIndex = state.selectedScale.intervals.lastIndex
        val next = if (state.currentDegreeIndex >= maxIndex) 0 else state.currentDegreeIndex + 1
        _uiState.update { it.copy(currentDegreeIndex = next, lastCentsDeviation = null) }
        updateTargetInfo()
    }

    fun previousDegree() {
        val state = _uiState.value
        val maxIndex = state.selectedScale.intervals.lastIndex
        val prev = if (state.currentDegreeIndex <= 0) maxIndex else state.currentDegreeIndex - 1
        _uiState.update { it.copy(currentDegreeIndex = prev, lastCentsDeviation = null) }
        updateTargetInfo()
    }

    fun setDegreeIndex(index: Int) {
        val maxIndex = _uiState.value.selectedScale.intervals.lastIndex
        _uiState.update {
            it.copy(
                currentDegreeIndex = index.coerceIn(0, maxIndex),
                lastCentsDeviation = null,
            )
        }
        updateTargetInfo()
    }

    fun startListening() {
        if (_uiState.value.isListening) return

        recentFrequencies.clear()
        previousFrequency = null
        _uiState.update { it.copy(isListening = true, lastCentsDeviation = null) }

        AudioCaptureEngine.start(viewModelScope) { buffer ->
            processBuffer(buffer)
        }
    }

    fun stopListening() {
        AudioCaptureEngine.stop()
        _uiState.update {
            it.copy(
                isListening = false,
                lastCentsDeviation = null,
                detectedFrequencyHz = null,
                detectedNoteName = null,
            )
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

        val rms = PitchDetector.rms(samples)
        if (rms < 0.005f) {
            previousFrequency = null
            recentFrequencies.clear()
            _uiState.update {
                it.copy(
                    lastCentsDeviation = null,
                    detectedFrequencyHz = null,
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
        val targetHz = state.targetFrequencyHz
        if (targetHz <= 0.0) return

        val centsDeviation = 1200.0 * log2(frequencyHz / targetHz)

        val noteInfo = TunerNoteMapper.mapFrequency(frequencyHz)
        val noteName = noteInfo?.let { "${it.noteName}${it.octave}" }

        val degreeIndex = state.currentDegreeIndex
        val isInTune = abs(centsDeviation) <= IN_TUNE_THRESHOLD_CENTS
        val history = accuracyHistory.getOrPut(degreeIndex) { mutableListOf() }
        history.add(isInTune)
        if (history.size > 50) history.removeFirst()

        val updatedAccuracy = accuracyHistory.mapValues { (_, hits) ->
            if (hits.isEmpty()) 0f else hits.count { it }.toFloat() / hits.size
        }

        _uiState.update {
            it.copy(
                lastCentsDeviation = centsDeviation,
                detectedFrequencyHz = frequencyHz,
                detectedNoteName = noteName,
                degreeAccuracy = updatedAccuracy,
            )
        }
    }

    private fun updateTargetInfo() {
        val state = _uiState.value
        val intervals = state.selectedScale.intervals
        val degreeIndex = state.currentDegreeIndex.coerceAtMost(intervals.lastIndex)
        val semitone = intervals[degreeIndex]

        val targetPitchClass = (state.selectedKey + semitone) % 12
        val targetHz = ToneGenerator.noteFrequency(targetPitchClass, DEFAULT_OCTAVE)

        val noteInfo = TunerNoteMapper.mapFrequency(targetHz)
        val noteName = noteInfo?.let { "${it.noteName}${it.octave}" } ?: ""

        val solfegeName = when (state.solfegeSystem) {
            SolfegeSystem.MOVABLE_DO -> SolfegeNames.nameForDegree(degreeIndex)
            SolfegeSystem.FIXED_DO -> {
                SolfegeNames.CHROMATIC_SHARP.getOrElse(targetPitchClass) { "?" }
            }
        }

        _uiState.update {
            it.copy(
                targetFrequencyHz = targetHz,
                targetNoteName = noteName,
                targetSolfegeName = solfegeName,
            )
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
