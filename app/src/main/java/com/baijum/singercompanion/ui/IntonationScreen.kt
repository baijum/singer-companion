package com.baijum.singercompanion.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.baijum.singercompanion.R
import com.baijum.singercompanion.domain.DifficultyLevel
import com.baijum.singercompanion.viewmodel.IntonationUiState
import com.baijum.singercompanion.viewmodel.IntonationViewModel
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun IntonationScreen(
    viewModel: IntonationViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsState()

    DisposableEffect(Unit) {
        onDispose { viewModel.stop() }
    }

    RequireMicPermission {
        IntonationContent(
            state = state,
            onDifficultySelected = viewModel::setDifficulty,
            onStart = viewModel::start,
            onStop = viewModel::stop,
            modifier = modifier,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IntonationContent(
    state: IntonationUiState,
    onDifficultySelected: (DifficultyLevel) -> Unit,
    onStart: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Target note display
        val targetText = state.targetNote?.noteName ?: "—"
        val targetDesc = if (state.targetNote != null) {
            stringResource(R.string.intonation_target_desc, state.targetNote.noteName)
        } else {
            stringResource(R.string.intonation_no_target)
        }
        Text(
            text = targetText,
            style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .padding(vertical = 8.dp)
                .semantics {
                    liveRegion = LiveRegionMode.Assertive
                    contentDescription = targetDesc
                },
        )

        // Bullseye visualization
        BullseyeCanvas(
            centsOffset = state.currentCentsOffset,
            centsThreshold = state.difficulty.centsThreshold,
            isHolding = state.isHolding,
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .aspectRatio(1f),
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Score and streak
        val scoreDesc = stringResource(
            R.string.intonation_score_desc,
            state.score,
            state.streak,
            state.bestStreak,
        )
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clearAndSetSemantics {
                    contentDescription = scoreDesc
                    liveRegion = LiveRegionMode.Polite
                },
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                StatColumn(label = stringResource(R.string.intonation_score), value = "${state.score}")
                StatColumn(label = stringResource(R.string.intonation_streak), value = "${state.streak}")
                StatColumn(label = stringResource(R.string.intonation_best), value = "${state.bestStreak}")
                StatColumn(
                    label = stringResource(R.string.intonation_completed),
                    value = "${state.targetsCompleted}",
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Difficulty selector
        Text(
            text = stringResource(R.string.intonation_difficulty),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .align(Alignment.Start)
                .semantics { heading() },
        )
        Spacer(modifier = Modifier.height(4.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            DifficultyLevel.entries.forEach { level ->
                FilterChip(
                    selected = state.difficulty == level,
                    onClick = { onDifficultySelected(level) },
                    label = { Text(level.label) },
                    enabled = !state.isActive,
                    modifier = Modifier.semantics {
                        contentDescription = "${level.label} difficulty, ${level.centsThreshold} cents threshold"
                    },
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Start/Stop button
        if (state.isActive) {
            Button(
                onClick = onStop,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                ),
            ) {
                Icon(Icons.Filled.MicOff, contentDescription = stringResource(R.string.cd_stop_listening))
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.action_stop))
            }
        } else {
            Button(onClick = onStart) {
                Icon(Icons.Filled.Mic, contentDescription = stringResource(R.string.cd_start_listening))
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.intonation_start))
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun StatColumn(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun BullseyeCanvas(
    centsOffset: Float?,
    centsThreshold: Int,
    isHolding: Boolean,
    modifier: Modifier = Modifier,
) {
    val ringColors = listOf(
        MaterialTheme.colorScheme.error.copy(alpha = 0.3f),
        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f),
        MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f),
        MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
    )
    val holdColor = MaterialTheme.colorScheme.primary
    val missColor = MaterialTheme.colorScheme.error
    val indicatorColor = if (isHolding) holdColor else {
        if (centsOffset != null && abs(centsOffset) <= centsThreshold) holdColor else missColor
    }
    val outlineColor = MaterialTheme.colorScheme.outline

    val bullseyeDesc = when {
        centsOffset == null -> "Bullseye: waiting for pitch"
        abs(centsOffset) <= centsThreshold -> "Bullseye: on target, ${abs(centsOffset).toInt()} cents offset"
        else -> "Bullseye: off target, ${abs(centsOffset).toInt()} cents offset"
    }

    Canvas(
        modifier = modifier
            .clearAndSetSemantics {
                contentDescription = bullseyeDesc
            },
    ) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val maxRadius = size.minDimension / 2f * 0.9f
        val ringCount = ringColors.size

        for (i in ringCount - 1 downTo 0) {
            val fraction = (i + 1).toFloat() / ringCount
            val radius = maxRadius * fraction
            drawCircle(
                color = ringColors[i],
                radius = radius,
                center = center,
            )
            drawCircle(
                color = outlineColor.copy(alpha = 0.3f),
                radius = radius,
                center = center,
                style = Stroke(width = 1.5f),
            )
        }

        if (centsOffset != null) {
            drawIndicatorDot(
                center = center,
                maxRadius = maxRadius,
                centsOffset = centsOffset,
                centsThreshold = centsThreshold,
                color = indicatorColor,
            )
        }
    }
}

private fun DrawScope.drawIndicatorDot(
    center: Offset,
    maxRadius: Float,
    centsOffset: Float,
    centsThreshold: Int,
    color: Color,
) {
    val maxDisplayCents = centsThreshold * 2f
    val normalizedOffset = (centsOffset / maxDisplayCents).coerceIn(-1f, 1f)
    val distance = abs(normalizedOffset) * maxRadius

    val angle = if (centsOffset >= 0) -Math.PI / 2.0 else Math.PI / 2.0
    val dotX = center.x + (distance * cos(angle)).toFloat()
    val dotY = center.y + (distance * sin(angle)).toFloat()

    val dotRadius = size.minDimension / 24f
    drawCircle(
        color = color.copy(alpha = 0.3f),
        radius = dotRadius * 1.6f,
        center = Offset(dotX, dotY),
    )
    drawCircle(
        color = color,
        radius = dotRadius,
        center = Offset(dotX, dotY),
    )
}
