package com.baijum.singercompanion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.baijum.singercompanion.audio.AudioPlaybackEngine
import com.baijum.singercompanion.domain.ToneGenerator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class DroneTimbre { SINE, PIANO, TANPURA }

data class DroneUiState(
    val isPlaying: Boolean = false,
    val selectedPitchClass: Int = 0,
    val selectedOctave: Int = 3,
    val selectedTimbre: DroneTimbre = DroneTimbre.SINE,
    val volume: Float = 0.7f,
) {
    val noteName: String get() = NOTE_NAMES[selectedPitchClass]

    companion object {
        val NOTE_NAMES = listOf("C", "C♯", "D", "D♯", "E", "F", "F♯", "G", "G♯", "A", "A♯", "B")
    }
}

class DroneViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(DroneUiState())
    val uiState: StateFlow<DroneUiState> = _uiState.asStateFlow()

    fun start() {
        if (_uiState.value.isPlaying) return
        _uiState.update { it.copy(isPlaying = true) }
        AudioPlaybackEngine.volume = _uiState.value.volume
        AudioPlaybackEngine.startLoop(viewModelScope) { generateBuffer() }
    }

    fun stop() {
        AudioPlaybackEngine.stop()
        _uiState.update { it.copy(isPlaying = false) }
    }

    fun updateNote(pitchClass: Int) {
        _uiState.update { it.copy(selectedPitchClass = pitchClass.coerceIn(0, 11)) }
        restartIfPlaying()
    }

    fun updateOctave(octave: Int) {
        _uiState.update { it.copy(selectedOctave = octave.coerceIn(2, 5)) }
        restartIfPlaying()
    }

    fun updateTimbre(timbre: DroneTimbre) {
        _uiState.update { it.copy(selectedTimbre = timbre) }
        restartIfPlaying()
    }

    fun updateVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        _uiState.update { it.copy(volume = clamped) }
        AudioPlaybackEngine.volume = clamped
    }

    override fun onCleared() {
        super.onCleared()
        AudioPlaybackEngine.stop()
    }

    private fun restartIfPlaying() {
        if (!_uiState.value.isPlaying) return
        AudioPlaybackEngine.stop()
        AudioPlaybackEngine.volume = _uiState.value.volume
        AudioPlaybackEngine.startLoop(viewModelScope) { generateBuffer() }
    }

    private fun generateBuffer(): FloatArray {
        val state = _uiState.value
        val freq = ToneGenerator.noteFrequency(state.selectedPitchClass, state.selectedOctave)
        val samples = AudioPlaybackEngine.SAMPLE_RATE

        return when (state.selectedTimbre) {
            DroneTimbre.SINE -> ToneGenerator.generateSine(
                frequencyHz = freq,
                sampleRate = AudioPlaybackEngine.SAMPLE_RATE,
                durationSamples = samples,
            )
            DroneTimbre.PIANO -> ToneGenerator.generateAdditive(
                fundamentalHz = freq,
                harmonicAmplitudes = PIANO_HARMONICS,
                sampleRate = AudioPlaybackEngine.SAMPLE_RATE,
                durationSamples = samples,
            )
            DroneTimbre.TANPURA -> ToneGenerator.generateTanpuraDrone(
                tonicHz = freq,
                sampleRate = AudioPlaybackEngine.SAMPLE_RATE,
                durationSamples = samples,
            )
        }
    }

    companion object {
        private val PIANO_HARMONICS = floatArrayOf(1.0f, 0.5f, 0.3f, 0.15f, 0.08f, 0.04f)
    }
}
