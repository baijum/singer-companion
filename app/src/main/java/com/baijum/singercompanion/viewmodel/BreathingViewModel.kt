package com.baijum.singercompanion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.baijum.singercompanion.domain.BreathingExercise
import com.baijum.singercompanion.domain.BreathingPhase
import com.baijum.singercompanion.domain.BreathingPresets
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BreathingUiState(
    val currentExercise: BreathingExercise = BreathingPresets.BASIC_RELAXATION,
    val currentPhase: BreathingPhase = BreathingPhase.INHALE,
    val currentCycle: Int = 0,
    val secondsRemaining: Int = 0,
    val isRunning: Boolean = false,
    val progress: Float = 0f,
)

class BreathingViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(BreathingUiState())
    val uiState: StateFlow<BreathingUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    fun start(exercise: BreathingExercise) {
        stop()
        val phases = exercise.phases
        if (phases.isEmpty()) return

        _uiState.update {
            it.copy(
                currentExercise = exercise,
                currentPhase = phases.first().first,
                currentCycle = 1,
                secondsRemaining = phases.first().second,
                isRunning = true,
                progress = 0f,
            )
        }

        timerJob = viewModelScope.launch {
            for (cycle in 1..exercise.cycles) {
                for ((phase, duration) in phases) {
                    _uiState.update {
                        it.copy(
                            currentPhase = phase,
                            currentCycle = cycle,
                            secondsRemaining = duration,
                            progress = 0f,
                        )
                    }
                    for (elapsed in 0 until duration) {
                        delay(1000L)
                        val remaining = duration - elapsed - 1
                        _uiState.update {
                            it.copy(
                                secondsRemaining = remaining,
                                progress = (elapsed + 1).toFloat() / duration,
                            )
                        }
                    }
                }
            }
            _uiState.update { it.copy(isRunning = false, progress = 1f) }
        }
    }

    fun stop() {
        timerJob?.cancel()
        timerJob = null
        _uiState.update { it.copy(isRunning = false, progress = 0f) }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
