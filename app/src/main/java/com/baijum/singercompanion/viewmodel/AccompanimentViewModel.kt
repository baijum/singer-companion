package com.baijum.singercompanion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.baijum.singercompanion.audio.AudioPlaybackEngine
import com.baijum.singercompanion.data.Notes
import com.baijum.singercompanion.domain.ChordProgression
import com.baijum.singercompanion.domain.ChordProgressions
import com.baijum.singercompanion.domain.ChordSynthesizer
import com.baijum.singercompanion.domain.Envelope
import com.baijum.singercompanion.domain.MetronomeEngine
import com.baijum.singercompanion.domain.ToneGenerator
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AccompanimentUiState(
    val selectedProgression: ChordProgression = ChordProgressions.BASIC_MAJOR,
    val selectedKey: Int = 0,
    val bpm: Int = 100,
    val isPlaying: Boolean = false,
    val currentChordIndex: Int = 0,
    val currentChordName: String = "",
) {
    val keyName: String get() = NOTE_NAMES[selectedKey]

    companion object {
        val NOTE_NAMES = listOf("C", "C♯", "D", "D♯", "E", "F", "F♯", "G", "G♯", "A", "A♯", "B")
    }
}

class AccompanimentViewModel : ViewModel() {

    companion object {
        private const val DEFAULT_OCTAVE = 3
        private val MAJOR_SCALE_SEMITONES = intArrayOf(0, 2, 4, 5, 7, 9, 11)
    }

    private val _uiState = MutableStateFlow(AccompanimentUiState())
    val uiState: StateFlow<AccompanimentUiState> = _uiState.asStateFlow()

    private val metronome = MetronomeEngine()
    private var playbackJob: Job? = null

    fun setProgression(progression: ChordProgression) {
        if (_uiState.value.isPlaying) stop()
        _uiState.update { it.copy(selectedProgression = progression, currentChordIndex = 0, currentChordName = "") }
    }

    fun setKey(pitchClass: Int) {
        if (_uiState.value.isPlaying) stop()
        _uiState.update { it.copy(selectedKey = pitchClass.coerceIn(0, 11)) }
    }

    fun setBpm(bpm: Int) {
        val clamped = bpm.coerceIn(40, 200)
        metronome.bpm = clamped
        _uiState.update { it.copy(bpm = clamped) }
    }

    fun start() {
        if (_uiState.value.isPlaying) return
        _uiState.update { it.copy(isPlaying = true, currentChordIndex = 0) }

        metronome.bpm = _uiState.value.bpm
        metronome.beatsPerBar = 1

        playbackJob = viewModelScope.launch {
            metronome.beats().collect { _ ->
                val state = _uiState.value
                if (!state.isPlaying) return@collect

                val progression = state.selectedProgression
                val chordIndex = state.currentChordIndex
                val chord = progression.degrees[chordIndex]

                val rootSemitones = MAJOR_SCALE_SEMITONES[(chord.degree - 1).coerceIn(0, 6)]
                val rootPitchClass = (state.selectedKey + rootSemitones) % 12
                val chordName = Notes.NOTE_NAMES_SHARP[rootPitchClass] + chord.quality.label

                _uiState.update { it.copy(currentChordName = chordName, currentChordIndex = chordIndex) }

                playChord(rootPitchClass, chord.quality.intervals)

                val nextIndex = (chordIndex + 1) % progression.degrees.size
                _uiState.update { it.copy(currentChordIndex = nextIndex) }
            }
        }
    }

    fun stop() {
        playbackJob?.cancel()
        playbackJob = null
        AudioPlaybackEngine.stop()
        _uiState.update {
            it.copy(isPlaying = false, currentChordIndex = 0, currentChordName = "")
        }
    }

    override fun onCleared() {
        super.onCleared()
        stop()
    }

    private fun playChord(rootPitchClass: Int, intervals: List<Int>) {
        AudioPlaybackEngine.stop()
        val sampleRate = AudioPlaybackEngine.SAMPLE_RATE
        val beatDurationMs = 60_000L / _uiState.value.bpm
        val durationSamples = (sampleRate * beatDurationMs / 1000).toInt()

        val frequencies = ChordSynthesizer.chordFrequencies(
            rootPitchClass = rootPitchClass,
            rootOctave = DEFAULT_OCTAVE,
            intervals = intervals,
        )
        val raw = ChordSynthesizer.synthesizeChord(
            frequencies = frequencies,
            sampleRate = sampleRate,
            durationSamples = durationSamples,
            amplitude = 0.5f,
        )
        val envelope = Envelope(
            attackSamples = sampleRate / 100,
            releaseSamples = sampleRate / 10,
        )
        val shaped = ToneGenerator.applyEnvelope(raw, envelope)
        AudioPlaybackEngine.startOneShot(viewModelScope, shaped)
    }
}
