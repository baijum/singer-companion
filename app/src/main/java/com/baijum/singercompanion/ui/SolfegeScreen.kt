package com.baijum.singercompanion.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.baijum.singercompanion.R
import com.baijum.singercompanion.domain.ScaleType
import com.baijum.singercompanion.domain.SolfegeSystem
import com.baijum.singercompanion.viewmodel.SolfegeViewModel
import kotlin.math.abs

private val KEY_NAMES = listOf("C", "C#", "D", "Eb", "E", "F", "F#", "G", "Ab", "A", "Bb", "B")

@Composable
fun SolfegeScreen(
    viewModel: SolfegeViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsState()

    DisposableEffect(Unit) {
        onDispose { viewModel.stopListening() }
    }

    RequireMicPermission {
        SolfegeContent(
            state = state,
            onKeySelected = viewModel::setKey,
            onScaleSelected = viewModel::setScale,
            onSystemSelected = viewModel::setSolfegeSystem,
            onDegreeSelected = viewModel::setDegreeIndex,
            onAdvanceDegree = viewModel::advanceDegree,
            onPreviousDegree = viewModel::previousDegree,
            onStartListening = viewModel::startListening,
            onStopListening = viewModel::stopListening,
            modifier = modifier,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun SolfegeContent(
    state: com.baijum.singercompanion.viewmodel.SolfegeUiState,
    onKeySelected: (Int) -> Unit,
    onScaleSelected: (ScaleType) -> Unit,
    onSystemSelected: (SolfegeSystem) -> Unit,
    onDegreeSelected: (Int) -> Unit,
    onAdvanceDegree: () -> Unit,
    onPreviousDegree: () -> Unit,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // --- Key selector ---
        Text(
            text = stringResource(R.string.solfege_select_key),
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp),
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            KEY_NAMES.forEachIndexed { index, name ->
                val isSelected = state.selectedKey == index
                val chipDesc = stringResource(R.string.solfege_key_chip_desc, name)
                FilterChip(
                    selected = isSelected,
                    onClick = { onKeySelected(index) },
                    label = { Text(name) },
                    modifier = Modifier.semantics { contentDescription = chipDesc },
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // --- Scale type dropdown ---
        var scaleExpanded by remember { mutableStateOf(false) }
        ExposedDropdownMenuBox(
            expanded = scaleExpanded,
            onExpandedChange = { scaleExpanded = it },
        ) {
            OutlinedTextField(
                value = state.selectedScale.label,
                onValueChange = {},
                readOnly = true,
                label = { Text(stringResource(R.string.solfege_scale_type)) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = scaleExpanded) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
            )
            ExposedDropdownMenu(
                expanded = scaleExpanded,
                onDismissRequest = { scaleExpanded = false },
            ) {
                ScaleType.entries.forEach { scale ->
                    DropdownMenuItem(
                        text = { Text(scale.label) },
                        onClick = {
                            onScaleSelected(scale)
                            scaleExpanded = false
                        },
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // --- Fixed Do / Movable Do toggle ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FilterChip(
                selected = state.solfegeSystem == SolfegeSystem.FIXED_DO,
                onClick = { onSystemSelected(SolfegeSystem.FIXED_DO) },
                label = { Text(stringResource(R.string.solfege_fixed_do)) },
            )
            Spacer(modifier = Modifier.width(8.dp))
            FilterChip(
                selected = state.solfegeSystem == SolfegeSystem.MOVABLE_DO,
                onClick = { onSystemSelected(SolfegeSystem.MOVABLE_DO) },
                label = { Text(stringResource(R.string.solfege_movable_do)) },
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- Current target prominently displayed ---
        val targetDesc = stringResource(
            R.string.solfege_target_desc,
            state.targetSolfegeName,
            state.targetNoteName,
        )
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clearAndSetSemantics {
                    contentDescription = targetDesc
                    liveRegion = LiveRegionMode.Assertive
                },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.solfege_sing_this),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = state.targetSolfegeName,
                    style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = state.targetNoteName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                if (state.lastCentsDeviation != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    CentsDeviationIndicator(centsDeviation = state.lastCentsDeviation)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // --- Previous / Next degree buttons ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onPreviousDegree) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.solfege_previous_degree),
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = stringResource(
                    R.string.solfege_degree_position,
                    state.currentDegreeIndex + 1,
                    state.selectedScale.intervals.size,
                ),
                style = MaterialTheme.typography.bodyLarge,
            )
            Spacer(modifier = Modifier.width(16.dp))
            IconButton(onClick = onAdvanceDegree) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = stringResource(R.string.solfege_next_degree),
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // --- Start/Stop listening button ---
        if (state.isListening) {
            Button(
                onClick = onStopListening,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                ),
            ) {
                Icon(Icons.Filled.MicOff, contentDescription = stringResource(R.string.cd_stop_listening))
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.action_stop))
            }
        } else {
            Button(onClick = onStartListening) {
                Icon(Icons.Filled.Mic, contentDescription = stringResource(R.string.cd_start_listening))
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.solfege_start_listening))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- Scale ladder ---
        Text(
            text = stringResource(R.string.solfege_scale_ladder),
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
        )

        val solfegeNames = state.scaleDegreeSolfegeNames

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            solfegeNames.reversed().forEachIndexed { reversedIndex, solfegeName ->
                val degreeIndex = solfegeNames.lastIndex - reversedIndex
                val isActive = degreeIndex == state.currentDegreeIndex
                val accuracy = state.degreeAccuracy[degreeIndex]
                val itemDesc = stringResource(
                    R.string.solfege_ladder_item_desc,
                    solfegeName,
                    degreeIndex + 1,
                    if (accuracy != null) "%.0f".format(accuracy * 100) else "—",
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (isActive) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surface,
                        )
                        .border(
                            width = if (isActive) 2.dp else 0.dp,
                            color = if (isActive) MaterialTheme.colorScheme.primary
                            else Color.Transparent,
                            shape = RoundedCornerShape(8.dp),
                        )
                        .clickable { onDegreeSelected(degreeIndex) }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .semantics { contentDescription = itemDesc },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(
                                color = if (isActive) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant,
                                shape = CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "${degreeIndex + 1}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isActive) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = solfegeName,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                        ),
                        modifier = Modifier.weight(1f),
                    )
                    if (accuracy != null) {
                        Text(
                            text = "%.0f%%".format(accuracy * 100),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- Per-degree accuracy summary ---
        if (state.degreeAccuracy.isNotEmpty()) {
            Text(
                text = stringResource(R.string.solfege_accuracy_summary),
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
            )

            val summaryDesc = state.degreeAccuracy.entries.joinToString(", ") { (deg, acc) ->
                "${solfegeNames.getOrElse(deg) { "?" }}: ${"%.0f".format(acc * 100)}%"
            }
            val summaryAccessibility = stringResource(
                R.string.solfege_accuracy_summary_desc,
                summaryDesc,
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clearAndSetSemantics {
                        contentDescription = summaryAccessibility
                    },
            ) {
                state.degreeAccuracy.toSortedMap().forEach { (degreeIndex, accuracy) ->
                    val name = solfegeNames.getOrElse(degreeIndex) { "?" }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = name,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.width(48.dp),
                        )
                        LinearProgressIndicator(
                            progress = { accuracy.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .weight(1f)
                                .height(8.dp),
                        )
                        Text(
                            text = "%.0f%%".format(accuracy * 100),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.width(48.dp),
                            textAlign = TextAlign.End,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun CentsDeviationIndicator(centsDeviation: Double) {
    val absCents = abs(centsDeviation)
    val color = when {
        absCents < 10 -> Color(0xFF2E7D32)
        absCents < 20 -> Color(0xFF558B2F)
        absCents < 35 -> Color(0xFFF57F17)
        else -> Color(0xFFD84315)
    }
    val direction = when {
        centsDeviation > 5 -> stringResource(R.string.solfege_sharp)
        centsDeviation < -5 -> stringResource(R.string.solfege_flat)
        else -> stringResource(R.string.solfege_in_tune)
    }
    val desc = stringResource(R.string.solfege_cents_desc, "%.1f".format(absCents), direction)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.semantics {
            liveRegion = LiveRegionMode.Polite
            contentDescription = desc
        },
    ) {
        Text(
            text = "%+.1f".format(centsDeviation),
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = color,
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = stringResource(R.string.solfege_cents_label),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = direction,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = color,
        )
    }
}
