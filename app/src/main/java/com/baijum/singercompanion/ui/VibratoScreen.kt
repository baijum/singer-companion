package com.baijum.singercompanion.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.baijum.singercompanion.R
import com.baijum.singercompanion.domain.VibratoMetrics
import com.baijum.singercompanion.viewmodel.VibratoViewModel

@Composable
fun VibratoScreen(
    viewModel: VibratoViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        WaveformCanvas(
            waveformData = state.waveformData,
            isListening = state.isListening,
        )

        Spacer(modifier = Modifier.height(16.dp))

        MetricsSection(metrics = state.metrics)

        Spacer(modifier = Modifier.height(16.dp))

        ListenButton(
            isListening = state.isListening,
            onStart = { viewModel.startListening() },
            onStop = { viewModel.stopListening() },
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.vibrato_reference_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun WaveformCanvas(
    waveformData: FloatArray,
    isListening: Boolean,
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val zeroLineColor = MaterialTheme.colorScheme.outline

    val accessibilityDesc = if (isListening && waveformData.isNotEmpty()) {
        stringResource(R.string.vibrato_waveform_active)
    } else {
        stringResource(R.string.vibrato_waveform_idle)
    }

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clearAndSetSemantics {
                contentDescription = accessibilityDesc
            },
    ) {
        val w = size.width
        val h = size.height
        val centerY = h / 2f
        val centsRange = 100f

        // Grid lines at ±50 and ±100 cents
        for (cents in listOf(-100f, -50f, 0f, 50f, 100f)) {
            val y = centerY - (cents / centsRange) * centerY
            val color = if (cents == 0f) zeroLineColor else gridColor
            drawLine(
                color = color,
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = if (cents == 0f) 2f else 1f,
            )
        }

        if (waveformData.size < 2) return@Canvas

        val path = Path()
        val stepX = w / (waveformData.size - 1).toFloat()

        for (i in waveformData.indices) {
            val x = i * stepX
            val y = (centerY - (waveformData[i] / centsRange) * centerY).coerceIn(0f, h)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }

        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = 3f),
        )
    }
}

@Composable
private fun MetricsSection(metrics: VibratoMetrics?) {
    val statusText: String
    val statusColor: Color

    when {
        metrics == null -> {
            statusText = stringResource(R.string.vibrato_status_waiting)
            statusColor = MaterialTheme.colorScheme.onSurfaceVariant
        }
        metrics.isVibratoDetected && metrics.consistency > 0.7f -> {
            statusText = stringResource(R.string.vibrato_status_detected)
            statusColor = Color(0xFF2E7D32)
        }
        metrics.isVibratoDetected -> {
            statusText = stringResource(R.string.vibrato_status_unstable)
            statusColor = Color(0xFFF57F17)
        }
        else -> {
            statusText = stringResource(R.string.vibrato_status_none)
            statusColor = MaterialTheme.colorScheme.onSurfaceVariant
        }
    }

    val statusDesc = stringResource(R.string.vibrato_status_desc, statusText)

    Text(
        text = statusText,
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
        color = statusColor,
        modifier = Modifier.semantics {
            liveRegion = LiveRegionMode.Polite
            contentDescription = statusDesc
        },
    )

    Spacer(modifier = Modifier.height(12.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        RateCard(
            rateHz = metrics?.rateHz ?: 0f,
            modifier = Modifier.weight(1f),
        )
        ExtentCard(
            extentCents = metrics?.extentCents ?: 0f,
            modifier = Modifier.weight(1f),
        )
    }

    Spacer(modifier = Modifier.height(8.dp))

    ConsistencyCard(consistency = metrics?.consistency ?: 0f)
}

@Composable
private fun RateCard(rateHz: Float, modifier: Modifier = Modifier) {
    val rateText = if (rateHz > 0f) "%.1f Hz".format(rateHz) else "—"
    val desc = stringResource(R.string.vibrato_rate_desc, rateText)

    Card(
        modifier = modifier.clearAndSetSemantics { contentDescription = desc },
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = stringResource(R.string.vibrato_rate_title),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = rateText,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(R.string.vibrato_rate_ideal),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ExtentCard(extentCents: Float, modifier: Modifier = Modifier) {
    val extentText = if (extentCents > 0f) "%.0f cents".format(extentCents) else "—"
    val desc = stringResource(R.string.vibrato_extent_desc, extentText)

    Card(
        modifier = modifier.clearAndSetSemantics { contentDescription = desc },
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = stringResource(R.string.vibrato_extent_title),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = extentText,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.secondary,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(R.string.vibrato_extent_typical),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ConsistencyCard(consistency: Float) {
    val percent = (consistency * 100f)
    val percentText = "%.0f%%".format(percent)
    val desc = stringResource(R.string.vibrato_consistency_desc, percentText)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clearAndSetSemantics { contentDescription = desc },
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.vibrato_consistency_title),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = percentText,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                }
                LinearProgressIndicator(
                    progress = { consistency.coerceIn(0f, 1f) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun ListenButton(
    isListening: Boolean,
    onStart: () -> Unit,
    onStop: () -> Unit,
) {
    if (isListening) {
        Button(
            onClick = onStop,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error,
            ),
        ) {
            Icon(
                Icons.Filled.MicOff,
                contentDescription = stringResource(R.string.cd_stop_listening),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.action_stop))
        }
    } else {
        Button(onClick = onStart) {
            Icon(
                Icons.Filled.Mic,
                contentDescription = stringResource(R.string.cd_start_listening),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.vibrato_start))
        }
    }
}
