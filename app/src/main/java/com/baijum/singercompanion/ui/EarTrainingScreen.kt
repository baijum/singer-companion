package com.baijum.singercompanion.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.baijum.singercompanion.domain.EarTrainingMode
import com.baijum.singercompanion.viewmodel.EarTrainingViewModel

private val MODE_OPTIONS = EarTrainingMode.entries
private val LEVEL_RANGE = 1..4

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EarTrainingScreen(viewModel: EarTrainingViewModel) {
    val state by viewModel.uiState.collectAsState()

    DisposableEffect(Unit) {
        onDispose { }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Score: ${state.score} / ${state.questionsAnswered}",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .padding(vertical = 8.dp)
                .semantics {
                    liveRegion = LiveRegionMode.Polite
                    contentDescription =
                        "${state.score} correct out of ${state.questionsAnswered} questions"
                },
        )

        Text(
            text = "Mode",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .align(Alignment.Start)
                .semantics { heading() },
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MODE_OPTIONS.forEach { mode ->
                val label = when (mode) {
                    EarTrainingMode.IDENTIFY -> "Identify"
                    EarTrainingMode.SING_INTERVAL -> "Sing"
                    EarTrainingMode.CALL_RESPONSE -> "Call & Response"
                }
                FilterChip(
                    selected = state.mode == mode,
                    onClick = { viewModel.setMode(mode) },
                    label = { Text(label) },
                    modifier = Modifier.semantics {
                        contentDescription = "Mode: $label"
                    },
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Level",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .align(Alignment.Start)
                .semantics { heading() },
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            for (level in LEVEL_RANGE) {
                FilterChip(
                    selected = state.level == level,
                    onClick = { viewModel.setLevel(level) },
                    label = { Text(level.toString()) },
                    modifier = Modifier.semantics {
                        contentDescription = "Level $level"
                    },
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        val question = state.currentQuestion
        if (question != null) {
            when (state.mode) {
                EarTrainingMode.IDENTIFY -> IdentifySection(
                    state = state,
                    onPlay = { viewModel.playInterval() },
                    onAnswer = { viewModel.submitAnswer(it) },
                    onNext = { viewModel.nextQuestion() },
                )
                EarTrainingMode.SING_INTERVAL -> SingIntervalSection(
                    state = state,
                    onPlay = { viewModel.playInterval() },
                    onNext = { viewModel.nextQuestion() },
                )
                EarTrainingMode.CALL_RESPONSE -> CallResponseSection(
                    state = state,
                    onPlay = { viewModel.playInterval() },
                    onNext = { viewModel.nextQuestion() },
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IdentifySection(
    state: com.baijum.singercompanion.viewmodel.EarTrainingUiState,
    onPlay: () -> Unit,
    onAnswer: (com.baijum.singercompanion.domain.Interval) -> Unit,
    onNext: () -> Unit,
) {
    Button(
        onClick = onPlay,
        enabled = !state.isPlaying,
        modifier = Modifier.semantics {
            contentDescription = "Play interval"
        },
    ) {
        Icon(
            imageVector = Icons.Filled.PlayArrow,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(if (state.isPlaying) "Playing…" else "Play Interval")
    }

    Spacer(modifier = Modifier.height(16.dp))

    Text(
        text = "Which interval?",
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.semantics { heading() },
    )
    Spacer(modifier = Modifier.height(8.dp))

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        state.availableIntervals.forEach { interval ->
            val isSelected = state.userAnswer == interval
            val buttonColor = when {
                state.isCorrect == null -> MaterialTheme.colorScheme.surface
                isSelected && state.isCorrect == true -> MaterialTheme.colorScheme.primaryContainer
                isSelected && state.isCorrect == false -> MaterialTheme.colorScheme.errorContainer
                interval == state.currentQuestion?.interval && state.isCorrect == false ->
                    MaterialTheme.colorScheme.primaryContainer
                else -> MaterialTheme.colorScheme.surface
            }
            ElevatedButton(
                onClick = { onAnswer(interval) },
                enabled = state.isCorrect == null,
                modifier = Modifier.semantics {
                    contentDescription = "Interval: ${interval.label}"
                },
            ) {
                Text(interval.label)
            }
        }
    }

    FeedbackAndNext(state, onNext)
}

@Composable
private fun SingIntervalSection(
    state: com.baijum.singercompanion.viewmodel.EarTrainingUiState,
    onPlay: () -> Unit,
    onNext: () -> Unit,
) {
    val question = state.currentQuestion
    if (question != null) {
        Text(
            text = "Sing a ${question.interval.label} above the reference note",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .padding(vertical = 8.dp)
                .semantics {
                    liveRegion = LiveRegionMode.Polite
                    contentDescription =
                        "Sing a ${question.interval.label} above the reference note"
                },
        )
    }

    Button(
        onClick = onPlay,
        enabled = !state.isPlaying,
        modifier = Modifier.semantics {
            contentDescription = "Play reference note"
        },
    ) {
        Icon(
            imageVector = Icons.Filled.PlayArrow,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(if (state.isPlaying) "Playing…" else "Play Reference")
    }

    FeedbackAndNext(state, onNext)
}

@Composable
private fun CallResponseSection(
    state: com.baijum.singercompanion.viewmodel.EarTrainingUiState,
    onPlay: () -> Unit,
    onNext: () -> Unit,
) {
    Text(
        text = "Listen to the interval, then sing it back",
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier
            .padding(vertical = 8.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
    )

    Button(
        onClick = onPlay,
        enabled = !state.isPlaying,
        modifier = Modifier.semantics {
            contentDescription = "Play interval to echo"
        },
    ) {
        Icon(
            imageVector = Icons.Filled.PlayArrow,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(if (state.isPlaying) "Playing…" else "Play Interval")
    }

    FeedbackAndNext(state, onNext)
}

@Composable
private fun FeedbackAndNext(
    state: com.baijum.singercompanion.viewmodel.EarTrainingUiState,
    onNext: () -> Unit,
) {
    Spacer(modifier = Modifier.height(16.dp))

    state.isCorrect?.let { correct ->
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.semantics {
                liveRegion = LiveRegionMode.Assertive
                contentDescription = if (correct) "Correct answer" else
                    "Incorrect. The answer was ${state.currentQuestion?.interval?.label}"
            },
        ) {
            Icon(
                imageVector = if (correct) Icons.Filled.Check else Icons.Filled.Close,
                contentDescription = null,
                tint = if (correct) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.error,
                modifier = Modifier.size(28.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (correct) "Correct!" else "Incorrect — ${state.currentQuestion?.interval?.label}",
                style = MaterialTheme.typography.titleMedium,
                color = if (correct) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.error,
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        FilledTonalButton(
            onClick = onNext,
            modifier = Modifier.semantics {
                contentDescription = "Next question"
            },
        ) {
            Icon(
                imageVector = Icons.Filled.SkipNext,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Next")
        }
    }
}
