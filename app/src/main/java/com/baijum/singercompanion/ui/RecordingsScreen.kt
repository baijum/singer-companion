package com.baijum.singercompanion.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.baijum.singercompanion.viewmodel.RecordingViewModel

@Composable
fun RecordingsScreen(viewModel: RecordingViewModel) {
    val state by viewModel.uiState.collectAsState()

    DisposableEffect(Unit) {
        onDispose {
            viewModel.stopPlayback()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Record",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .align(Alignment.Start)
                .semantics { heading() },
        )
        Spacer(modifier = Modifier.height(12.dp))

        if (state.isRecording) {
            val minutes = state.currentRecordingDuration / 60
            val seconds = state.currentRecordingDuration % 60
            val timeStr = "%d:%02d".format(minutes, seconds)

            Text(
                text = timeStr,
                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.semantics {
                    liveRegion = LiveRegionMode.Polite
                    contentDescription = "Recording duration: $minutes minutes $seconds seconds"
                },
            )
            Spacer(modifier = Modifier.height(12.dp))

            FloatingActionButton(
                onClick = { viewModel.stopRecording() },
                containerColor = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(72.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Stop,
                    contentDescription = "Stop recording",
                    modifier = Modifier.size(36.dp),
                )
            }
        } else {
            FloatingActionButton(
                onClick = { viewModel.startRecording() },
                containerColor = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(72.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.FiberManualRecord,
                    contentDescription = "Start recording",
                    modifier = Modifier.size(36.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Recordings",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .align(Alignment.Start)
                .semantics { heading() },
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (state.recordings.isEmpty()) {
            Spacer(modifier = Modifier.height(32.dp))
            Text(
                text = "No recordings yet",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.semantics {
                    contentDescription = "No recordings yet. Use the record button above to create your first recording."
                },
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(state.recordings, key = { it.id }) { recording ->
                    val isSelected = state.selectedRecording?.id == recording.id
                    val isPlayingThis = isSelected && state.isPlaying
                    val minutes = recording.durationSeconds / 60
                    val seconds = recording.durationSeconds % 60
                    val durationStr = "%d:%02d".format(minutes, seconds)

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = if (isSelected) {
                            CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                            )
                        } else {
                            CardDefaults.cardColors()
                        },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = recording.label,
                                    style = MaterialTheme.typography.bodyLarge,
                                )
                                Text(
                                    text = durationStr,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            IconButton(
                                onClick = {
                                    if (isPlayingThis) {
                                        viewModel.stopPlayback()
                                    } else {
                                        viewModel.playRecording(recording)
                                    }
                                },
                            ) {
                                Icon(
                                    imageVector = if (isPlayingThis) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                    contentDescription = if (isPlayingThis) {
                                        "Stop playing ${recording.label}"
                                    } else {
                                        "Play ${recording.label}"
                                    },
                                )
                            }

                            IconButton(
                                onClick = { viewModel.deleteRecording(recording.id) },
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Delete,
                                    contentDescription = "Delete ${recording.label}",
                                    tint = MaterialTheme.colorScheme.error,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
