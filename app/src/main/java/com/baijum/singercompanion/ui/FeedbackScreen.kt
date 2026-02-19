package com.baijum.singercompanion.ui

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.baijum.singercompanion.R
import com.baijum.singercompanion.domain.ScoringTier
import com.baijum.singercompanion.domain.SessionMetrics
import com.baijum.singercompanion.viewmodel.FeedbackViewModel

@Composable
fun FeedbackScreen(
    viewModel: FeedbackViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (state.isCollecting) {
            CollectingContent(
                frameCount = state.pitchFrameCount,
                onStop = { viewModel.stopCollecting() },
            )
        } else if (state.sessionMetrics != null) {
            SessionResultContent(
                metrics = state.sessionMetrics!!,
                onClear = { viewModel.clear() },
            )
        } else {
            EmptyContent()
        }
    }
}

@Composable
private fun EmptyContent() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = Icons.Filled.Info,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.feedback_empty_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.feedback_empty_message),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun CollectingContent(
    frameCount: Int,
    onStop: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        val desc = stringResource(R.string.feedback_collecting_desc, frameCount)
        Text(
            text = stringResource(R.string.feedback_collecting),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.semantics {
                liveRegion = LiveRegionMode.Polite
                contentDescription = desc
            },
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.feedback_frames_collected, frameCount),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onStop,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error,
            ),
        ) {
            Icon(Icons.Filled.MicOff, contentDescription = stringResource(R.string.cd_stop_listening))
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.feedback_stop_session))
        }
    }
}

@Composable
private fun SessionResultContent(
    metrics: SessionMetrics,
    onClear: () -> Unit,
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        ScoringTierBadge(tier = metrics.scoringTier)

        Spacer(modifier = Modifier.height(20.dp))

        AccuracyCard(metrics = metrics)

        Spacer(modifier = Modifier.height(12.dp))

        StabilityCard(stabilityScore = metrics.stabilityScore)

        Spacer(modifier = Modifier.height(12.dp))

        VocalRangeCard(
            lowestNote = metrics.lowestNote,
            highestNote = metrics.highestNote,
            rangeSemitones = metrics.rangeSemitones,
        )

        Spacer(modifier = Modifier.height(12.dp))

        DurationCard(
            durationSeconds = metrics.durationSeconds,
            voicedFrames = metrics.totalVoicedFrames,
            totalFrames = metrics.totalFrames,
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(onClick = onClear) {
            Text(stringResource(R.string.feedback_clear))
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun ScoringTierBadge(tier: ScoringTier) {
    val tierColor by animateColorAsState(
        targetValue = when (tier) {
            ScoringTier.EXCELLENT -> Color(0xFF2E7D32)
            ScoringTier.GOOD -> Color(0xFF558B2F)
            ScoringTier.FAIR -> Color(0xFFF57F17)
            ScoringTier.NEEDS_WORK -> Color(0xFFD84315)
        },
        label = "tierColor",
    )

    val tierDesc = stringResource(R.string.feedback_tier_desc, tier.label)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = tierColor),
        modifier = Modifier.clearAndSetSemantics {
            contentDescription = tierDesc
        },
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 32.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = Color.White,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = tier.label,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
            )
        }
    }
}

@Composable
private fun AccuracyCard(metrics: SessionMetrics) {
    val desc = stringResource(
        R.string.feedback_accuracy_desc,
        "%.1f".format(metrics.accuracyPercent),
        "%.1f".format(metrics.avgCentsOffset),
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clearAndSetSemantics { contentDescription = desc },
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.feedback_accuracy_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "%.1f%%".format(metrics.accuracyPercent),
                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    LinearProgressIndicator(
                        progress = { (metrics.accuracyPercent / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(
                            R.string.feedback_avg_cents,
                            "%.1f".format(metrics.avgCentsOffset),
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun StabilityCard(stabilityScore: Float) {
    val percent = stabilityScore * 100f
    val desc = stringResource(R.string.feedback_stability_desc, "%.0f".format(percent))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clearAndSetSemantics { contentDescription = desc },
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.feedback_stability_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "%.0f%%".format(percent),
                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.secondary,
                )
                Spacer(modifier = Modifier.width(16.dp))
                LinearProgressIndicator(
                    progress = { stabilityScore.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun VocalRangeCard(
    lowestNote: String?,
    highestNote: String?,
    rangeSemitones: Int,
) {
    val rangeText = if (lowestNote != null && highestNote != null) {
        "$lowestNote – $highestNote ($rangeSemitones semitones)"
    } else {
        stringResource(R.string.feedback_no_range)
    }
    val desc = stringResource(R.string.feedback_range_desc, rangeText)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clearAndSetSemantics { contentDescription = desc },
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.feedback_range_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = rangeText,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.tertiary,
            )
        }
    }
}

@Composable
private fun DurationCard(
    durationSeconds: Int,
    voicedFrames: Int,
    totalFrames: Int,
) {
    val minutes = durationSeconds / 60
    val seconds = durationSeconds % 60
    val timeText = if (minutes > 0) "${minutes}m ${seconds}s" else "${seconds}s"
    val desc = stringResource(R.string.feedback_duration_desc, timeText, voicedFrames)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clearAndSetSemantics { contentDescription = desc },
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.feedback_duration_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = timeText,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.feedback_voiced_frames, voicedFrames),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
