package com.baijum.singercompanion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.baijum.singercompanion.audio.AudioCaptureEngine
import com.baijum.singercompanion.audio.AudioPlaybackEngine
import com.baijum.singercompanion.domain.Envelope
import com.baijum.singercompanion.domain.MelodyBank
import com.baijum.singercompanion.domain.MelodyExercise
import com.baijum.singercompanion.domain.PitchDetector
import com.baijum.singercompanion.domain.ScaleType
import com.baijum.singercompanion.domain.ToneGenerator
import kotlin.math.abs
import kotlin.math.log2
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NoteResult(
    val targetDegree: Int,
    val isCorrect: Boolean,
    val centsOffset: Double,
)

data class SightSingingUiState(
    val currentMelody: MelodyExercise? = null,
    val selectedKey: Int = 0,
    val selectedLevel: Int = 1,
    val currentNoteIndex: Int = -1,
    val isPlaying: Boolean = false,
    val isListening: Boolean = false,
    val noteResults: List<NoteResult> = emptyList(),
    val overallScore: Float? = null,
    val availableMelodies: List<MelodyExercise> = MelodyBank.forLevel(1),
) {
    val noteName: String get() = NOTE_NAMES[selectedKey]

    companion object {
        val NOTE_NAMES = listOf("C", "C♯", "D", "D♯", "E", "F", "F♯", "G", "G♯", "A", "A♯", "B")
    }
}

class SightSingingViewModel : ViewModel() {

    companion object {
        private const val DEFAULT_OCTAVE = 4
        private const val IN_TUNE_CENTS = 50.0
        private const val BPM = 80
        private const val SMOOTHING_WINDOW = 5
    }

    private val _uiState = MutableStateFlow(SightSingingUiState())
    val uiState: StateFlow<SightSingingUiState> = _uiState.asStateFlow()

    private var playbackJob: Job? = null
    private var listeningJob: Job? = null
    private val recentFrequencies = ArrayDeque<Double>(SMOOTHING_WINDOW)
    private var previousFrequency: Double? = null
    private val capturedNoteFrequencies = mutableMapOf<Int, MutableList<Double>>()

    init {
        selectMelody(MelodyBank.LEVEL_1.firstOrNull())
    }

    fun setKey(pitchClass: Int) {
        _uiState.update { it.copy(selectedKey = pitchClass.coerceIn(0, 11)) }
    }

    fun setLevel(level: Int) {
        val clamped = level.coerceIn(1, 3)
        val melodies = MelodyBank.forLevel(clamped)
        _uiState.update {
            it.copy(
                selectedLevel = clamped,
                availableMelodies = melodies,
                noteResults = emptyList(),
                overallScore = null,
            )
        }
        selectMelody(melodies.firstOrNull())
    }

    fun selectMelody(melody: MelodyExercise?) {
        _uiState.update {
            it.copy(
                currentMelody = melody,
                currentNoteIndex = -1,
                noteResults = emptyList(),
                overallScore = null,
            )
        }
    }

    fun nextMelody() {
        val state = _uiState.value
        val melodies = state.availableMelodies
        if (melodies.isEmpty()) return
        val currentIndex = melodies.indexOf(state.currentMelody)
        val next = melodies[(currentIndex + 1) % melodies.size]
        selectMelody(next)
    }

    fun playMelody() {
        val melody = _uiState.value.currentMelody ?: return
        if (_uiState.value.isPlaying) return

        _uiState.update { it.copy(isPlaying = true, currentNoteIndex = -1) }

        playbackJob = viewModelScope.launch {
            val sampleRate = AudioPlaybackEngine.SAMPLE_RATE
            val state = _uiState.value
            val majorIntervals = ScaleType.MAJOR.intervals

            melody.notes.forEachIndexed { index, note ->
                _uiState.update { it.copy(currentNoteIndex = index) }

                val degreeIndex = (note.scaleDegree - 1).coerceIn(0, majorIntervals.lastIndex)
                val semitone = majorIntervals[degreeIndex]
                val octaveOffset = if (note.scaleDegree > 7) 1 else 0
                val pitchClass = (state.selectedKey + semitone) % 12
                val freq = ToneGenerator.noteFrequency(pitchClass, DEFAULT_OCTAVE + octaveOffset)

                val beatDurationMs = (60_000L / BPM)
                val durationMs = (beatDurationMs * note.durationBeats).toLong()
                val durationSamples = (sampleRate * durationMs / 1000).toInt()
                val envelope = Envelope(
                    attackSamples = sampleRate / 50,
                    releaseSamples = sampleRate / 15,
                )

                val tone = ToneGenerator.applyEnvelope(
                    ToneGenerator.generateSine(freq, sampleRate, durationSamples),
                    envelope,
                )
                AudioPlaybackEngine.stop()
                AudioPlaybackEngine.startOneShot(viewModelScope, tone)
                delay(durationMs)
            }

            AudioPlaybackEngine.stop()
            _uiState.update { it.copy(isPlaying = false, currentNoteIndex = -1) }
        }
    }

    fun startListening() {
        val melody = _uiState.value.currentMelody ?: return
        if (_uiState.value.isListening) return

        recentFrequencies.clear()
        previousFrequency = null
        capturedNoteFrequencies.clear()

        _uiState.update {
            it.copy(
                isListening = true,
                currentNoteIndex = 0,
                noteResults = emptyList(),
                overallScore = null,
            )
        }

        AudioCaptureEngine.start(viewModelScope) { buffer ->
            processBuffer(buffer)
        }

        listeningJob = viewModelScope.launch {
            val beatDurationMs = 60_000L / BPM
            melody.notes.forEachIndexed { index, note ->
                _uiState.update { it.copy(currentNoteIndex = index) }
                val durationMs = (beatDurationMs * note.durationBeats).toLong()
                delay(durationMs)
            }
            stopListening()
        }
    }

    fun stopListening() {
        listeningJob?.cancel()
        listeningJob = null
        AudioCaptureEngine.stop()

        val melody = _uiState.value.currentMelody
        if (melody != null) {
            evaluatePerformance(melody)
        }
        _uiState.update { it.copy(isListening = false, currentNoteIndex = -1) }
    }

    override fun onCleared() {
        super.onCleared()
        playbackJob?.cancel()
        listeningJob?.cancel()
        AudioPlaybackEngine.stop()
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

        val noteIndex = _uiState.value.currentNoteIndex
        if (noteIndex >= 0) {
            val freqList = capturedNoteFrequencies.getOrPut(noteIndex) { mutableListOf() }
            freqList.add(medianFrequency())
        }
    }

    private fun evaluatePerformance(melody: MelodyExercise) {
        val state = _uiState.value
        val majorIntervals = ScaleType.MAJOR.intervals

        val results = melody.notes.mapIndexed { index, note ->
            val frequencies = capturedNoteFrequencies[index]
            if (frequencies.isNullOrEmpty()) {
                return@mapIndexed NoteResult(note.scaleDegree, false, 0.0)
            }

            val degreeIndex = (note.scaleDegree - 1).coerceIn(0, majorIntervals.lastIndex)
            val semitone = majorIntervals[degreeIndex]
            val octaveOffset = if (note.scaleDegree > 7) 1 else 0
            val pitchClass = (state.selectedKey + semitone) % 12
            val targetFreq = ToneGenerator.noteFrequency(pitchClass, DEFAULT_OCTAVE + octaveOffset)

            val avgFreq = frequencies.average()
            val centsOff = 1200.0 * log2(avgFreq / targetFreq)
            NoteResult(note.scaleDegree, abs(centsOff) <= IN_TUNE_CENTS, centsOff)
        }

        val score = if (results.isNotEmpty()) {
            results.count { it.isCorrect }.toFloat() / results.size * 100f
        } else null

        _uiState.update {
            it.copy(noteResults = results, overallScore = score)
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
