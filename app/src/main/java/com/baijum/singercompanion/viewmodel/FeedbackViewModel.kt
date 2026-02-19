package com.baijum.singercompanion.viewmodel

import androidx.lifecycle.ViewModel
import com.baijum.singercompanion.domain.PitchFrame
import com.baijum.singercompanion.domain.SessionMetrics
import com.baijum.singercompanion.domain.SessionMetricsCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class FeedbackUiState(
    val isCollecting: Boolean = false,
    val sessionMetrics: SessionMetrics? = null,
    val pitchFrameCount: Int = 0,
)

class FeedbackViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(FeedbackUiState())
    val uiState: StateFlow<FeedbackUiState> = _uiState.asStateFlow()

    private val collectedFrames = mutableListOf<PitchFrame>()

    @Volatile
    private var collectingStartMs = 0L

    fun startCollecting() {
        collectedFrames.clear()
        collectingStartMs = System.currentTimeMillis()
        _uiState.update {
            it.copy(
                isCollecting = true,
                sessionMetrics = null,
                pitchFrameCount = 0,
            )
        }
    }

    fun stopCollecting() {
        if (!_uiState.value.isCollecting) return

        val durationMs = System.currentTimeMillis() - collectingStartMs
        val frames = synchronized(collectedFrames) { collectedFrames.toList() }
        val metrics = SessionMetricsCalculator.calculate(frames, durationMs)

        _uiState.update {
            it.copy(
                isCollecting = false,
                sessionMetrics = metrics,
            )
        }
    }

    fun addFrame(frame: PitchFrame) {
        if (!_uiState.value.isCollecting) return

        synchronized(collectedFrames) {
            collectedFrames.add(frame)
        }
        _uiState.update { it.copy(pitchFrameCount = it.pitchFrameCount + 1) }
    }

    fun clear() {
        collectedFrames.clear()
        _uiState.update {
            FeedbackUiState()
        }
    }
}
