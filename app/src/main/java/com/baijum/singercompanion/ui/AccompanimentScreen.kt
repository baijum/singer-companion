package com.baijum.singercompanion.ui

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.baijum.singercompanion.domain.ChordProgressions
import com.baijum.singercompanion.viewmodel.AccompanimentUiState
import com.baijum.singercompanion.viewmodel.AccompanimentViewModel

private val NOTE_NAMES = AccompanimentUiState.NOTE_NAMES

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AccompanimentScreen(viewModel: AccompanimentViewModel) {
    val state by viewModel.uiState.collectAsState()
    var progressionExpanded by remember { mutableStateOf(false) }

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
        // Progression selector
        Text(
            text = "Progression",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .align(Alignment.Start)
                .semantics { heading() },
        )
        Spacer(modifier = Modifier.height(4.dp))
        ExposedDropdownMenuBox(
            expanded = progressionExpanded,
            onExpandedChange = { progressionExpanded = it },
        ) {
            OutlinedTextField(
                value = state.selectedProgression.name,
                onValueChange = {},
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = progressionExpanded) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable),
            )
            ExposedDropdownMenu(
                expanded = progressionExpanded,
                onDismissRequest = { progressionExpanded = false },
            ) {
                ChordProgressions.ALL.forEach { progression ->
                    DropdownMenuItem(
                        text = { Text(progression.name) },
                        onClick = {
                            viewModel.setProgression(progression)
                            progressionExpanded = false
                        },
                        contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Key selector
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
                        contentDescription = "Key $name"
                    },
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // BPM slider
        Text(
            text = "BPM: ${state.bpm}",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .align(Alignment.Start)
                .semantics { heading() },
        )
        Spacer(modifier = Modifier.height(4.dp))
        Slider(
            value = state.bpm.toFloat(),
            onValueChange = { viewModel.setBpm(it.toInt()) },
            valueRange = 40f..200f,
            steps = 0,
            modifier = Modifier
                .fillMaxWidth()
                .semantics {
                    contentDescription = "Tempo: ${state.bpm} beats per minute"
                },
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Current chord display
        Text(
            text = if (state.currentChordName.isNotEmpty()) state.currentChordName else "—",
            style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .padding(vertical = 8.dp)
                .semantics {
                    liveRegion = LiveRegionMode.Polite
                    contentDescription = if (state.currentChordName.isNotEmpty()) {
                        "Current chord: ${state.currentChordName}"
                    } else {
                        "No chord playing"
                    }
                },
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Progression visualization
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            state.selectedProgression.degrees.forEachIndexed { index, chord ->
                val rootSemitones = intArrayOf(0, 2, 4, 5, 7, 9, 11)[(chord.degree - 1).coerceIn(0, 6)]
                val rootPitchClass = (state.selectedKey + rootSemitones) % 12
                val chipLabel = com.baijum.singercompanion.data.Notes.NOTE_NAMES_SHARP[rootPitchClass] + chord.quality.label
                val isCurrent = state.isPlaying && index == state.currentChordIndex

                FilterChip(
                    selected = isCurrent,
                    onClick = {},
                    label = { Text(chipLabel) },
                    modifier = Modifier.semantics {
                        contentDescription = "Chord $chipLabel" + if (isCurrent) ", current" else ""
                    },
                )
            }
        }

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
                contentDescription = if (state.isPlaying) "Stop accompaniment" else "Play accompaniment",
                modifier = Modifier.size(36.dp),
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (state.isPlaying) {
                "Playing in ${state.keyName}"
            } else {
                "Stopped"
            },
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.semantics {
                liveRegion = LiveRegionMode.Polite
                contentDescription = if (state.isPlaying) {
                    "Playing accompaniment in key of ${state.keyName}"
                } else {
                    "Accompaniment stopped"
                }
            },
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}
