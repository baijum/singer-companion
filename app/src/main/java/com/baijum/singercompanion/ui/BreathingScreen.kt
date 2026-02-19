package com.baijum.singercompanion.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.baijum.singercompanion.domain.BreathingPhase
import com.baijum.singercompanion.domain.BreathingPresets
import com.baijum.singercompanion.viewmodel.BreathingViewModel

private val InhaleColor = Color(0xFF00897B)
private val HoldColor = Color(0xFFFFA000)
private val ExhaleColor = Color(0xFF43A047)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BreathingScreen(viewModel: BreathingViewModel) {
    val state by viewModel.uiState.collectAsState()

    val targetScale = when {
        !state.isRunning -> 0.4f
        else -> when (state.currentPhase) {
            BreathingPhase.INHALE -> 0.4f + 0.6f * state.progress
            BreathingPhase.HOLD_IN -> 1.0f
            BreathingPhase.EXHALE -> 1.0f - 0.6f * state.progress
            BreathingPhase.HOLD_OUT -> 0.4f
        }
    }

    val animatedScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = tween(durationMillis = 300),
        label = "breathScale",
    )

    val phaseColor = when (state.currentPhase) {
        BreathingPhase.INHALE -> InhaleColor
        BreathingPhase.HOLD_IN, BreathingPhase.HOLD_OUT -> HoldColor
        BreathingPhase.EXHALE -> ExhaleColor
    }

    val animatedColor by animateColorAsState(
        targetValue = if (state.isRunning) phaseColor else MaterialTheme.colorScheme.surfaceVariant,
        animationSpec = tween(durationMillis = 500),
        label = "phaseColor",
    )

    val phaseLabel = when (state.currentPhase) {
        BreathingPhase.INHALE -> "Inhale"
        BreathingPhase.HOLD_IN -> "Hold"
        BreathingPhase.EXHALE -> "Exhale"
        BreathingPhase.HOLD_OUT -> "Hold"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Exercise selector
        Text(
            text = "Exercise",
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
            BreathingPresets.ALL.forEach { exercise ->
                FilterChip(
                    selected = state.currentExercise.name == exercise.name,
                    onClick = {
                        if (!state.isRunning) viewModel.start(exercise)
                    },
                    label = { Text(exercise.name) },
                    enabled = !state.isRunning,
                    modifier = Modifier.semantics {
                        contentDescription = "${exercise.name}: " +
                            "${exercise.inhaleSeconds} second inhale, " +
                            "${exercise.holdInSeconds} second hold, " +
                            "${exercise.exhaleSeconds} second exhale, " +
                            "${exercise.cycles} cycles"
                    },
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Breathing circle
        Box(
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .aspectRatio(1f),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .clearAndSetSemantics {
                        liveRegion = LiveRegionMode.Assertive
                        contentDescription = if (state.isRunning) {
                            "$phaseLabel, ${state.secondsRemaining} seconds remaining, " +
                                "cycle ${state.currentCycle} of ${state.currentExercise.cycles}"
                        } else {
                            "Breathing circle. Select an exercise and press Start."
                        }
                    },
            ) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val maxRadius = size.minDimension / 2f
                val radius = maxRadius * animatedScale
                drawCircle(
                    color = animatedColor,
                    radius = radius,
                    center = center,
                )
            }

            // Phase label inside the circle
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (state.isRunning) {
                    Text(
                        text = phaseLabel,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                        ),
                        color = Color.White,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = state.secondsRemaining.toString(),
                        style = MaterialTheme.typography.displaySmall,
                        color = Color.White.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Cycle counter
        if (state.isRunning) {
            Text(
                text = "Cycle ${state.currentCycle} of ${state.currentExercise.cycles}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.semantics {
                    liveRegion = LiveRegionMode.Polite
                },
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Exercise info
        if (!state.isRunning) {
            val ex = state.currentExercise
            Text(
                text = ex.name,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.semantics { heading() },
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = buildString {
                    append("${ex.inhaleSeconds}s inhale")
                    if (ex.holdInSeconds > 0) append(" · ${ex.holdInSeconds}s hold")
                    append(" · ${ex.exhaleSeconds}s exhale")
                    if (ex.holdOutSeconds > 0) append(" · ${ex.holdOutSeconds}s hold")
                    append(" · ${ex.cycles} cycles")
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Start/Stop button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
        ) {
            if (state.isRunning) {
                Button(
                    onClick = { viewModel.stop() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                    ),
                ) {
                    Icon(
                        Icons.Filled.Stop,
                        contentDescription = "Stop breathing exercise",
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Stop")
                }
            } else {
                Button(
                    onClick = { viewModel.start(state.currentExercise) },
                ) {
                    Icon(
                        Icons.Filled.PlayArrow,
                        contentDescription = "Start breathing exercise",
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Start")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
