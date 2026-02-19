package com.baijum.singercompanion.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.baijum.singercompanion.viewmodel.SightSingingUiState
import com.baijum.singercompanion.viewmodel.SightSingingViewModel

private val NOTE_NAMES = SightSingingUiState.NOTE_NAMES
private val LEVEL_RANGE = 1..3

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SightSingingScreen(viewModel: SightSingingViewModel) {
    val state by viewModel.uiState.collectAsState()

    DisposableEffect(Unit) {
        onDispose {
            viewModel.stopListening()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Key",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .align(Alignment.Start)
                .semantics { heading() },
        )
        Spacer(modifier = Modifier.height(4.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            NOTE_NAMES.forEachIndexed { index, name ->
                FilterChip(
                    selected = state.selectedKey == index,
                    onClick = { viewModel.setKey(index) },
                    label = { Text(name) },
                    modifier = Modifier.semantics {
                        contentDescription = "Key of $name"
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
                    selected = state.selectedLevel == level,
                    onClick = { viewModel.setLevel(level) },
                    label = { Text(level.toString()) },
                    modifier = Modifier.semantics {
                        contentDescription = "Level $level"
                    },
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Melody",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .align(Alignment.Start)
                .semantics { heading() },
        )
        Spacer(modifier = Modifier.height(4.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            state.availableMelodies.forEach { melody ->
                FilterChip(
                    selected = state.currentMelody == melody,
                    onClick = { viewModel.selectMelody(melody) },
                    label = { Text(melody.name) },
                    modifier = Modifier.semantics {
                        contentDescription = "Melody: ${melody.name}"
                    },
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        state.currentMelody?.let { melody ->
            MelodyLadder(
                melody = melody,
                currentNoteIndex = state.currentNoteIndex,
                noteResults = state.noteResults,
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(
                onClick = { viewModel.playMelody() },
                enabled = !state.isPlaying && !state.isListening,
                modifier = Modifier.semantics {
                    contentDescription = "Play melody"
                },
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (state.isPlaying) "Playing…" else "Play")
            }

            if (state.isListening) {
                Button(
                    onClick = { viewModel.stopListening() },
                    modifier = Modifier.semantics {
                        contentDescription = "Stop recording"
                    },
                ) {
                    Icon(
                        imageVector = Icons.Filled.Stop,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Stop")
                }
            } else {
                FilledTonalButton(
                    onClick = { viewModel.startListening() },
                    enabled = !state.isPlaying,
                    modifier = Modifier.semantics {
                        contentDescription = "Record and evaluate your singing"
                    },
                ) {
                    Icon(
                        imageVector = Icons.Filled.Mic,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Sing")
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (state.noteResults.isNotEmpty()) {
            NoteResultsRow(state.noteResults)
        }

        state.overallScore?.let { score ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Score: ${score.toInt()}%",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = when {
                    score >= 80f -> MaterialTheme.colorScheme.primary
                    score >= 50f -> MaterialTheme.colorScheme.tertiary
                    else -> MaterialTheme.colorScheme.error
                },
                modifier = Modifier.semantics {
                    liveRegion = LiveRegionMode.Assertive
                    contentDescription = "Overall score: ${score.toInt()} percent"
                },
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = { viewModel.nextMelody() },
                modifier = Modifier.semantics {
                    contentDescription = "Next melody"
                },
            ) {
                Icon(
                    imageVector = Icons.Filled.SkipNext,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Next Melody")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun MelodyLadder(
    melody: com.baijum.singercompanion.domain.MelodyExercise,
    currentNoteIndex: Int,
    noteResults: List<com.baijum.singercompanion.viewmodel.NoteResult>,
) {
    val primary = MaterialTheme.colorScheme.primary
    val outline = MaterialTheme.colorScheme.outline
    val tertiary = MaterialTheme.colorScheme.tertiary
    val error = MaterialTheme.colorScheme.error

    val accessibilityText = buildString {
        append("Melody: ${melody.name}. Notes: ")
        melody.notes.forEachIndexed { i, note ->
            append("degree ${note.scaleDegree}")
            if (i < melody.notes.lastIndex) append(", ")
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .clearAndSetSemantics { contentDescription = accessibilityText },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val noteCount = melody.notes.size
            if (noteCount == 0) return@Canvas

            val stepX = size.width / (noteCount + 1)
            val maxDegree = 8f
            val minDegree = 1f
            val rangeY = size.height - 24.dp.toPx()

            melody.notes.forEachIndexed { index, note ->
                val cx = stepX * (index + 1)
                val yFraction = (note.scaleDegree - minDegree) / (maxDegree - minDegree)
                val cy = size.height - 12.dp.toPx() - yFraction * rangeY

                val circleColor = when {
                    index == currentNoteIndex -> tertiary
                    noteResults.getOrNull(index)?.isCorrect == true -> primary
                    noteResults.getOrNull(index)?.isCorrect == false -> error
                    else -> outline
                }

                val radius = if (index == currentNoteIndex) 14.dp.toPx() else 10.dp.toPx()
                drawCircle(color = circleColor, radius = radius, center = Offset(cx, cy))

                if (index < noteCount - 1) {
                    val nextNote = melody.notes[index + 1]
                    val nextCx = stepX * (index + 2)
                    val nextYFraction = (nextNote.scaleDegree - minDegree) / (maxDegree - minDegree)
                    val nextCy = size.height - 12.dp.toPx() - nextYFraction * rangeY
                    drawLine(
                        color = outline.copy(alpha = 0.3f),
                        start = Offset(cx, cy),
                        end = Offset(nextCx, nextCy),
                        strokeWidth = 2.dp.toPx(),
                    )
                }
            }
        }
    }
}

@Composable
private fun NoteResultsRow(results: List<com.baijum.singercompanion.viewmodel.NoteResult>) {
    val accessibilityText = buildString {
        append("Results: ")
        results.forEachIndexed { i, result ->
            append("note ${i + 1} ${if (result.isCorrect) "correct" else "incorrect"}")
            if (i < results.lastIndex) append(", ")
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics {
                liveRegion = LiveRegionMode.Polite
                contentDescription = accessibilityText
            },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        results.forEach { result ->
            Icon(
                imageVector = if (result.isCorrect) Icons.Filled.Check else Icons.Filled.Close,
                contentDescription = null,
                tint = if (result.isCorrect) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.error,
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .size(24.dp),
            )
        }
    }
}
