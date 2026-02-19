package com.baijum.singercompanion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.baijum.singercompanion.audio.AudioPlaybackEngine
import com.baijum.singercompanion.data.Notes
import com.baijum.singercompanion.domain.Envelope
import com.baijum.singercompanion.domain.MetronomeEngine
import com.baijum.singercompanion.domain.ToneGenerator
import com.baijum.singercompanion.domain.WarmUpPattern
import com.baijum.singercompanion.domain.WarmUpPatterns
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WarmUpUiState(
    val selectedPattern: WarmUpPattern = WarmUpPatterns.FIVE_NOTE_SCALE,
    val selectedKey: Int = 0,
    val bpm: Int = 100,
    val currentNoteIndex: Int = 0,
    val isPlaying: Boolean = false,
    val autoAdvance: Boolean = true,
    val currentNoteName: String = "",
    val currentFrequencyHz: Double = 0.0,
)

class WarmUpViewModel : ViewModel() {

    companion object {
        private const val DEFAULT_OCTAVE = 4
        private val MAJOR_SCALE_SEMITONES = intArrayOf(0, 2, 4, 5, 7, 9, 11, 12)
    }

    private val _uiState = MutableStateFlow(WarmUpUiState())
    val uiState: StateFlow<WarmUpUiState> = _uiState.asStateFlow()

    private val metronome = MetronomeEngine()
    private var playbackJob: Job? = null

    fun setPattern(pattern: WarmUpPattern) {
        if (_uiState.value.isPlaying) stop()
        _uiState.update { it.copy(selectedPattern = pattern, currentNoteIndex = 0) }
    }

    fun setKey(pitchClass: Int) {
        if (_uiState.value.isPlaying) stop()
        _uiState.update { it.copy(selectedKey = pitchClass.coerceIn(0, 11), currentNoteIndex = 0) }
    }

    fun setBpm(bpm: Int) {
        val clamped = bpm.coerceIn(60, 200)
        metronome.bpm = clamped
        _uiState.update { it.copy(bpm = clamped) }
    }

    fun setAutoAdvance(enabled: Boolean) {
        _uiState.update { it.copy(autoAdvance = enabled) }
    }

    fun start() {
        if (_uiState.value.isPlaying) return
        _uiState.update { it.copy(isPlaying = true, currentNoteIndex = 0) }
        metronome.bpm = _uiState.value.bpm
        metronome.beatsPerBar = 1

        playbackJob = viewModelScope.launch {
            metronome.beats().collect { _ ->
                val state = _uiState.value
                if (!state.isPlaying) return@collect

                val degree = state.selectedPattern.degrees[state.currentNoteIndex]
                val freq = degreeToFrequency(degree, state.selectedKey)
                val noteName = degreeToNoteName(degree, state.selectedKey)

                _uiState.update {
                    it.copy(currentNoteName = noteName, currentFrequencyHz = freq)
                }

                playReferenceTone(freq)

                val nextIndex = state.currentNoteIndex + 1
                if (nextIndex < state.selectedPattern.degrees.size) {
                    _uiState.update { it.copy(currentNoteIndex = nextIndex) }
                } else {
                    if (state.autoAdvance) {
                        val newKey = (state.selectedKey + 1) % 12
                        _uiState.update {
                            it.copy(selectedKey = newKey, currentNoteIndex = 0)
                        }
                    } else {
                        _uiState.update { it.copy(currentNoteIndex = 0) }
                    }
                }
            }
        }
    }

    fun stop() {
        playbackJob?.cancel()
        playbackJob = null
        AudioPlaybackEngine.stop()
        _uiState.update {
            it.copy(
                isPlaying = false,
                currentNoteIndex = 0,
                currentNoteName = "",
                currentFrequencyHz = 0.0,
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        stop()
    }

    private fun degreeToFrequency(degree: Int, keyPitchClass: Int): Double {
        val semitoneOffset = MAJOR_SCALE_SEMITONES[(degree - 1).coerceIn(0, 7)]
        val totalSemitones = keyPitchClass + semitoneOffset
        val octave = DEFAULT_OCTAVE + totalSemitones / 12
        val pitchClass = totalSemitones % 12
        return ToneGenerator.noteFrequency(pitchClass, octave)
    }

    private fun degreeToNoteName(degree: Int, keyPitchClass: Int): String {
        val semitoneOffset = MAJOR_SCALE_SEMITONES[(degree - 1).coerceIn(0, 7)]
        val pitchClass = (keyPitchClass + semitoneOffset) % 12
        return Notes.enharmonicForKey(pitchClass, keyPitchClass)
    }

    private fun playReferenceTone(frequencyHz: Double) {
        AudioPlaybackEngine.stop()
        val sampleRate = AudioPlaybackEngine.SAMPLE_RATE
        val beatDurationMs = 60_000L / _uiState.value.bpm
        val durationSamples = (sampleRate * beatDurationMs / 1000).toInt()
        val raw = ToneGenerator.generateSine(frequencyHz, sampleRate, durationSamples, amplitude = 0.6f)
        val envelope = Envelope(
            attackSamples = sampleRate / 100,
            releaseSamples = sampleRate / 20,
        )
        val shaped = ToneGenerator.applyEnvelope(raw, envelope)
        AudioPlaybackEngine.startOneShot(viewModelScope, shaped)
    }
}
