package com.baijum.singercompanion.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.baijum.singercompanion.R
import com.baijum.singercompanion.data.AppSettings
import com.baijum.singercompanion.data.DisplaySettings
import com.baijum.singercompanion.data.PitchMonitorSettings
import com.baijum.singercompanion.data.SingerSettings
import com.baijum.singercompanion.data.ThemeMode
import com.baijum.singercompanion.data.TunerSettings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    displaySettings: DisplaySettings,
    onDisplaySettingsChange: (DisplaySettings) -> Unit,
    tunerSettings: TunerSettings,
    onTunerSettingsChange: (TunerSettings) -> Unit,
    pitchMonitorSettings: PitchMonitorSettings,
    onPitchMonitorSettingsChange: (PitchMonitorSettings) -> Unit,
    singerSettings: SingerSettings,
    onSingerSettingsChange: (SingerSettings) -> Unit,
    latencyCompensationMs: Int = 0,
    onLatencyChange: (Int) -> Unit = {},
    onExportSessions: () -> Unit = {},
    versionName: String = "",
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier
                    .padding(bottom = 20.dp)
                    .semantics { heading() },
            )

            DisplaySection(
                settings = displaySettings,
                onSettingsChange = onDisplaySettingsChange,
            )

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider()
            SingerSection(
                settings = singerSettings,
                onSettingsChange = onSingerSettingsChange,
            )

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider()
            TunerSection(
                settings = tunerSettings,
                onSettingsChange = onTunerSettingsChange,
            )

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider()
            PitchMonitorSection(
                settings = pitchMonitorSettings,
                onSettingsChange = onPitchMonitorSettingsChange,
            )

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider()
            UtilitySection(
                latencyMs = latencyCompensationMs,
                onLatencyChange = onLatencyChange,
                onExportSessions = onExportSessions,
            )

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider()
            AboutSection(versionName = versionName)
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        modifier = Modifier
            .padding(top = 16.dp, bottom = 8.dp)
            .semantics { heading() },
    )
}

@Composable
private fun DisplaySection(
    settings: DisplaySettings,
    onSettingsChange: (DisplaySettings) -> Unit,
) {
    SectionHeader(stringResource(R.string.settings_display))
    Text(
        text = stringResource(R.string.settings_theme),
        style = MaterialTheme.typography.bodyMedium,
    )
    Spacer(modifier = Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ThemeMode.entries.forEach { mode ->
            FilterChip(
                selected = settings.themeMode == mode,
                onClick = { onSettingsChange(settings.copy(themeMode = mode)) },
                label = { Text(mode.label) },
            )
        }
    }
}

@Composable
private fun SingerSection(
    settings: SingerSettings,
    onSettingsChange: (SingerSettings) -> Unit,
) {
    SectionHeader(stringResource(R.string.settings_singer))
    SettingsSwitch(
        label = stringResource(R.string.settings_use_solfege),
        checked = settings.useSolfege,
        onCheckedChange = { onSettingsChange(settings.copy(useSolfege = it)) },
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
        text = stringResource(R.string.settings_use_solfege_desc),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun TunerSection(
    settings: TunerSettings,
    onSettingsChange: (TunerSettings) -> Unit,
) {
    SectionHeader(stringResource(R.string.settings_tuner))
    SettingsSlider(
        label = stringResource(R.string.settings_a4_reference),
        value = settings.a4Reference,
        valueRange = TunerSettings.MIN_A4_REFERENCE..TunerSettings.MAX_A4_REFERENCE,
        valueLabel = "${"%.1f".format(settings.a4Reference)} Hz",
        enabled = true,
        onValueChange = {
            onSettingsChange(settings.copy(a4Reference = (it * 10).toInt() / 10f))
        },
    )
}

@Composable
private fun PitchMonitorSection(
    settings: PitchMonitorSettings,
    onSettingsChange: (PitchMonitorSettings) -> Unit,
) {
    SectionHeader(stringResource(R.string.settings_pitch_monitor))
    SettingsSlider(
        label = stringResource(R.string.settings_noise_gate_sensitivity),
        value = settings.noiseGateSensitivity,
        valueRange = PitchMonitorSettings.MIN_SENSITIVITY..PitchMonitorSettings.MAX_SENSITIVITY,
        valueLabel = "${(settings.noiseGateSensitivity * 100).toInt()}%",
        enabled = true,
        onValueChange = {
            onSettingsChange(settings.copy(noiseGateSensitivity = (it * 100).toInt() / 100f))
        },
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
        text = stringResource(R.string.settings_noise_gate_desc),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun UtilitySection(
    latencyMs: Int,
    onLatencyChange: (Int) -> Unit,
    onExportSessions: () -> Unit,
) {
    SectionHeader(stringResource(R.string.settings_utility))
    SettingsSlider(
        label = stringResource(R.string.settings_latency_compensation),
        value = latencyMs.toFloat(),
        valueRange = AppSettings.MIN_LATENCY_MS.toFloat()..AppSettings.MAX_LATENCY_MS.toFloat(),
        valueLabel = stringResource(R.string.settings_latency_value, latencyMs),
        enabled = true,
        onValueChange = { onLatencyChange(it.toInt()) },
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
        text = stringResource(R.string.settings_latency_desc),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(modifier = Modifier.height(12.dp))
    Button(
        onClick = onExportSessions,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(text = stringResource(R.string.settings_export_sessions))
    }
}

@Composable
private fun AboutSection(versionName: String) {
    SectionHeader(stringResource(R.string.settings_about))
    if (versionName.isNotEmpty()) {
        Text(
            text = stringResource(R.string.settings_version, versionName),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SettingsSwitch(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, modifier = Modifier.weight(1f))
        Spacer(modifier = Modifier.width(16.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SettingsSlider(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    valueLabel: String,
    enabled: Boolean,
    onValueChange: (Float) -> Unit,
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = label)
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            enabled = enabled,
        )
    }
}
