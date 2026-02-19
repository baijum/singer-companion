package com.baijum.singercompanion.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.baijum.singercompanion.data.Notes
import com.baijum.singercompanion.domain.WarmUpPatterns
import com.baijum.singercompanion.viewmodel.WarmUpViewModel
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WarmUpScreen(viewModel: WarmUpViewModel, modifier: Modifier = Modifier) {
    val state by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        PatternSelector(
            selectedPattern = state.selectedPattern,
            onPatternSelected = viewModel::setPattern,
        )

        Spacer(modifier = Modifier.height(16.dp))

        KeySelector(
            selectedKey = state.selectedKey,
            onKeySelected = viewModel::setKey,
        )

        Spacer(modifier = Modifier.height(16.dp))

        BpmControl(
            bpm = state.bpm,
            onBpmChange = viewModel::setBpm,
        )

        Spacer(modifier = Modifier.height(12.dp))

        AutoAdvanceToggle(
            enabled = state.autoAdvance,
            onToggle = viewModel::setAutoAdvance,
        )

        Spacer(modifier = Modifier.height(24.dp))

        NoteSequenceDisplay(
            degrees = state.selectedPattern.degrees,
            currentIndex = state.currentNoteIndex,
            isPlaying = state.isPlaying,
        )

        Spacer(modifier = Modifier.height(16.dp))

        CurrentNoteDisplay(
            noteName = state.currentNoteName,
            isPlaying = state.isPlaying,
        )

        Spacer(modifier = Modifier.height(24.dp))

        PlayStopButton(
            isPlaying = state.isPlaying,
            onPlay = viewModel::start,
            onStop = viewModel::stop,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PatternSelector(
    selectedPattern: com.baijum.singercompanion.domain.WarmUpPattern,
    onPatternSelected: (com.baijum.singercompanion.domain.WarmUpPattern) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
    ) {
        OutlinedTextField(
            value = selectedPattern.name,
            onValueChange = {},
            readOnly = true,
            label = { Text("Pattern") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            WarmUpPatterns.ALL.forEach { pattern ->
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(pattern.name, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                pattern.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    },
                    onClick = {
                        onPatternSelected(pattern)
                        expanded = false
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                )
            }
        }
    }
}

@Composable
private fun KeySelector(
    selectedKey: Int,
    onKeySelected: (Int) -> Unit,
) {
    Column {
        Text(
            text = "Key",
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(bottom = 8.dp),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            for (pc in 0 until 12) {
                val name = Notes.NOTE_NAMES_STANDARD[pc]
                FilterChip(
                    selected = pc == selectedKey,
                    onClick = { onKeySelected(pc) },
                    label = { Text(name) },
                    modifier = Modifier.semantics {
                        contentDescription = "Key $name${if (pc == selectedKey) ", selected" else ""}"
                    },
                )
            }
        }
    }
}

@Composable
private fun BpmControl(
    bpm: Int,
    onBpmChange: (Int) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Tempo", style = MaterialTheme.typography.labelLarge)
            Text(
                text = "$bpm BPM",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.semantics {
                    liveRegion = LiveRegionMode.Polite
                    contentDescription = "$bpm beats per minute"
                },
            )
        }
        Slider(
            value = bpm.toFloat(),
            onValueChange = { onBpmChange(it.roundToInt()) },
            valueRange = 60f..200f,
            steps = 0,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = "Tempo slider, $bpm beats per minute" },
        )
    }
}

@Composable
private fun AutoAdvanceToggle(
    enabled: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                contentDescription = "Auto advance key, ${if (enabled) "on" else "off"}"
            },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("Auto-advance key", style = MaterialTheme.typography.bodyLarge)
        Switch(
            checked = enabled,
            onCheckedChange = onToggle,
        )
    }
}

@Composable
private fun NoteSequenceDisplay(
    degrees: List<Int>,
    currentIndex: Int,
    isPlaying: Boolean,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "Sequence",
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(bottom = 8.dp),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            degrees.forEachIndexed { index, degree ->
                val isCurrent = isPlaying && index == currentIndex
                val bgColor = if (isCurrent) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                }
                val textColor = if (isCurrent) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(bgColor)
                        .semantics {
                            contentDescription = "Degree $degree${if (isCurrent) ", current" else ""}"
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = degree.toString(),
                        color = textColor,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                    )
                }
                if (index < degrees.lastIndex) {
                    Spacer(modifier = Modifier.width(4.dp))
                }
            }
        }
    }
}

@Composable
private fun CurrentNoteDisplay(
    noteName: String,
    isPlaying: Boolean,
) {
    val display = if (isPlaying && noteName.isNotEmpty()) noteName else "—"
    Text(
        text = display,
        style = MaterialTheme.typography.displayMedium,
        color = if (isPlaying && noteName.isNotEmpty()) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        textAlign = TextAlign.Center,
        modifier = Modifier
            .padding(vertical = 8.dp)
            .semantics {
                liveRegion = LiveRegionMode.Polite
                contentDescription = if (isPlaying && noteName.isNotEmpty()) {
                    "Current note: $noteName"
                } else {
                    "No note playing"
                }
            },
    )
}

@Composable
private fun PlayStopButton(
    isPlaying: Boolean,
    onPlay: () -> Unit,
    onStop: () -> Unit,
) {
    FilledIconButton(
        onClick = if (isPlaying) onStop else onPlay,
        modifier = Modifier
            .size(72.dp)
            .semantics {
                contentDescription = if (isPlaying) "Stop warm-up" else "Start warm-up"
            },
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = if (isPlaying) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.primary
            },
        ),
    ) {
        if (isPlaying) {
            Icon(
                imageVector = Icons.Filled.Stop,
                contentDescription = null,
                modifier = Modifier.size(36.dp),
            )
        } else {
            Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(36.dp),
            )
        }
    }
}
