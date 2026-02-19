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
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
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
import com.baijum.singercompanion.viewmodel.DroneTimbre
import com.baijum.singercompanion.viewmodel.DroneUiState
import com.baijum.singercompanion.viewmodel.DroneViewModel

private val NOTE_NAMES = DroneUiState.NOTE_NAMES
private val OCTAVE_RANGE = 2..5
private val TIMBRE_OPTIONS = DroneTimbre.entries

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DroneScreen(viewModel: DroneViewModel) {
    val state by viewModel.uiState.collectAsState()

    DisposableEffect(Unit) {
        onDispose { viewModel.stop() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Current note display
        Text(
            text = "${state.noteName}${state.selectedOctave}",
            style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .padding(vertical = 16.dp)
                .semantics {
                    liveRegion = LiveRegionMode.Polite
                    contentDescription = "Current drone note: ${state.noteName} octave ${state.selectedOctave}"
                },
        )

        // Note selector
        Text(
            text = "Note",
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
                    selected = state.selectedPitchClass == index,
                    onClick = { viewModel.updateNote(index) },
                    label = { Text(name) },
                    modifier = Modifier.semantics {
                        contentDescription = "Note $name"
                    },
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Octave selector
        Text(
            text = "Octave",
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
            for (octave in OCTAVE_RANGE) {
                FilterChip(
                    selected = state.selectedOctave == octave,
                    onClick = { viewModel.updateOctave(octave) },
                    label = { Text(octave.toString()) },
                    modifier = Modifier.semantics {
                        contentDescription = "Octave $octave"
                    },
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Timbre selector
        Text(
            text = "Timbre",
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
            TIMBRE_OPTIONS.forEach { timbre ->
                val label = when (timbre) {
                    DroneTimbre.SINE -> "Sine"
                    DroneTimbre.PIANO -> "Piano"
                    DroneTimbre.TANPURA -> "Tanpura"
                }
                FilterChip(
                    selected = state.selectedTimbre == timbre,
                    onClick = { viewModel.updateTimbre(timbre) },
                    label = { Text(label) },
                    modifier = Modifier.semantics {
                        contentDescription = "Timbre $label"
                    },
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Volume slider
        Text(
            text = "Volume",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .align(Alignment.Start)
                .semantics { heading() },
        )
        Spacer(modifier = Modifier.height(4.dp))
        Slider(
            value = state.volume,
            onValueChange = { viewModel.updateVolume(it) },
            valueRange = 0f..1f,
            modifier = Modifier
                .fillMaxWidth()
                .semantics {
                    contentDescription = "Volume: ${(state.volume * 100).toInt()} percent"
                },
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Play/Stop button
        FloatingActionButton(
            onClick = { if (state.isPlaying) viewModel.stop() else viewModel.start() },
            containerColor = if (state.isPlaying) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.primary
            },
            modifier = Modifier.size(72.dp),
        ) {
            Icon(
                imageVector = if (state.isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                contentDescription = if (state.isPlaying) "Stop drone" else "Play drone",
                modifier = Modifier.size(36.dp),
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (state.isPlaying) "Playing" else "Stopped",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}
