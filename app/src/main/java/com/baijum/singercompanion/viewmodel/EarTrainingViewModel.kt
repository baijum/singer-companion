package com.baijum.singercompanion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.baijum.singercompanion.audio.AudioPlaybackEngine
import com.baijum.singercompanion.domain.EarTrainingMode
import com.baijum.singercompanion.domain.Envelope
import com.baijum.singercompanion.domain.Interval
import com.baijum.singercompanion.domain.IntervalGenerator
import com.baijum.singercompanion.domain.IntervalQuestion
import com.baijum.singercompanion.domain.ToneGenerator
import kotlin.math.abs
import kotlin.math.log2
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EarTrainingUiState(
    val mode: EarTrainingMode = EarTrainingMode.IDENTIFY,
    val currentQuestion: IntervalQuestion? = null,
    val isPlaying: Boolean = false,
    val userAnswer: Interval? = null,
    val isCorrect: Boolean? = null,
    val score: Int = 0,
    val questionsAnswered: Int = 0,
    val level: Int = 1,
    val availableIntervals: List<Interval> = IntervalGenerator.intervalsForLevel(1),
)

class EarTrainingViewModel : ViewModel() {

    companion object {
        private const val TOLERANCE_CENTS = 50.0
        private const val NOTE_DURATION_MS = 800L
        private const val GAP_DURATION_MS = 400L
    }

    private val _uiState = MutableStateFlow(EarTrainingUiState())
    val uiState: StateFlow<EarTrainingUiState> = _uiState.asStateFlow()

    init {
        nextQuestion()
    }

    fun setMode(mode: EarTrainingMode) {
        _uiState.update {
            it.copy(
                mode = mode,
                userAnswer = null,
                isCorrect = null,
            )
        }
        nextQuestion()
    }

    fun setLevel(level: Int) {
        val clamped = level.coerceIn(1, 4)
        val intervals = IntervalGenerator.intervalsForLevel(clamped)
        _uiState.update {
            it.copy(
                level = clamped,
                availableIntervals = intervals,
                score = 0,
                questionsAnswered = 0,
                userAnswer = null,
                isCorrect = null,
            )
        }
        nextQuestion()
    }

    fun playInterval() {
        val question = _uiState.value.currentQuestion ?: return
        if (_uiState.value.isPlaying) return

        _uiState.update { it.copy(isPlaying = true) }

        viewModelScope.launch {
            val sampleRate = AudioPlaybackEngine.SAMPLE_RATE
            val noteSamples = (sampleRate * NOTE_DURATION_MS / 1000).toInt()
            val envelope = Envelope(
                attackSamples = sampleRate / 50,
                releaseSamples = sampleRate / 20,
            )

            val rootTone = ToneGenerator.applyEnvelope(
                ToneGenerator.generateSine(question.rootFrequencyHz, sampleRate, noteSamples),
                envelope,
            )
            AudioPlaybackEngine.stop()
            AudioPlaybackEngine.startOneShot(viewModelScope, rootTone)
            delay(NOTE_DURATION_MS + GAP_DURATION_MS)

            val targetTone = ToneGenerator.applyEnvelope(
                ToneGenerator.generateSine(question.targetFrequencyHz, sampleRate, noteSamples),
                envelope,
            )
            AudioPlaybackEngine.stop()
            AudioPlaybackEngine.startOneShot(viewModelScope, targetTone)
            delay(NOTE_DURATION_MS + 100)

            _uiState.update { it.copy(isPlaying = false) }
        }
    }

    fun submitAnswer(interval: Interval) {
        val question = _uiState.value.currentQuestion ?: return
        if (_uiState.value.isCorrect != null) return

        val correct = interval == question.interval
        _uiState.update {
            it.copy(
                userAnswer = interval,
                isCorrect = correct,
                score = if (correct) it.score + 1 else it.score,
                questionsAnswered = it.questionsAnswered + 1,
            )
        }
    }

    fun evaluateSung(frequencyHz: Double) {
        val question = _uiState.value.currentQuestion ?: return
        if (_uiState.value.isCorrect != null) return

        val centsOff = 1200.0 * log2(frequencyHz / question.targetFrequencyHz)
        val correct = abs(centsOff) <= TOLERANCE_CENTS

        _uiState.update {
            it.copy(
                isCorrect = correct,
                questionsAnswered = it.questionsAnswered + 1,
                score = if (correct) it.score + 1 else it.score,
            )
        }
    }

    fun nextQuestion() {
        val state = _uiState.value
        val question = IntervalGenerator.generate(
            availableIntervals = state.availableIntervals.ifEmpty { Interval.entries },
        )
        _uiState.update {
            it.copy(
                currentQuestion = question,
                userAnswer = null,
                isCorrect = null,
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        AudioPlaybackEngine.stop()
    }
}
