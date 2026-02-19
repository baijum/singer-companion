package com.baijum.singercompanion.ui

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.baijum.singercompanion.R
import com.baijum.singercompanion.domain.Raga
import com.baijum.singercompanion.domain.RagaDatabase
import com.baijum.singercompanion.domain.StyleMode
import com.baijum.singercompanion.domain.StyleModeConfig
import com.baijum.singercompanion.viewmodel.StyleModesViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StyleModesScreen(viewModel: StyleModesViewModel, modifier: Modifier = Modifier) {
    val selectedMode by viewModel.selectedMode.collectAsState()
    val notation = StyleModeConfig.notationSystem(selectedMode)
    val vibrato = StyleModeConfig.vibratoThresholds(selectedMode)
    val tolerance = StyleModeConfig.pitchToleranceCents(selectedMode)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.style_modes_select),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() },
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                StyleMode.entries.forEach { mode ->
                    StyleModeCard(
                        mode = mode,
                        selected = mode == selectedMode,
                        onClick = { viewModel.selectMode(mode) },
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(8.dp))
            Column(modifier = Modifier.semantics { liveRegion = androidx.compose.ui.semantics.LiveRegionMode.Polite }) {
                InfoRow(
                    label = stringResource(R.string.style_modes_notation),
                    value = notation.label,
                )
                InfoRow(
                    label = stringResource(R.string.style_modes_pitch_tolerance),
                    value = stringResource(R.string.style_modes_cents_value, tolerance),
                )
                InfoRow(
                    label = stringResource(R.string.style_modes_vibrato_range),
                    value = stringResource(R.string.style_modes_hz_range, vibrato.first, vibrato.second),
                )
            }
        }

        if (selectedMode == StyleMode.INDIAN_CLASSICAL) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.style_modes_raga_list),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.semantics { heading() },
                )
            }
            items(RagaDatabase.ALL, key = { it.name }) { raga ->
                RagaRow(raga)
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun StyleModeCard(mode: StyleMode, selected: Boolean, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        colors = if (selected) {
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
            )
        } else {
            CardDefaults.cardColors()
        },
        border = if (selected) {
            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        } else {
            null
        },
    ) {
        Text(
            text = mode.label,
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

@Composable
private fun RagaRow(raga: Raga) {
    val arohanaStr = raga.arohana.joinToString(" ") { pitchClassToSargam(it) }
    val avarohanaStr = raga.avarohana.joinToString(" ") { pitchClassToSargam(it) }

    Card(
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = raga.name,
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                text = stringResource(R.string.style_modes_thaat, raga.thaat),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "↑ $arohanaStr",
                style = MaterialTheme.typography.bodySmall,
            )
            Text(
                text = "↓ $avarohanaStr",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

private fun pitchClassToSargam(pc: Int): String =
    StyleModeConfig.SARGAM_BY_PITCH_CLASS[pc] ?: pc.toString()
