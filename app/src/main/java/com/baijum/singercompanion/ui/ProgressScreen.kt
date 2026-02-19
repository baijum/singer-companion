package com.baijum.singercompanion.ui

import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.baijum.singercompanion.domain.MilestoneChecker
import com.baijum.singercompanion.viewmodel.ProgressViewModel
import com.baijum.singercompanion.viewmodel.TimeFilter

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProgressScreen(viewModel: ProgressViewModel) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        // Time filter chips
        Text(
            text = "Time Period",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TimeFilter.entries.forEach { filter ->
                FilterChip(
                    selected = state.timeFilter == filter,
                    onClick = { viewModel.setTimeFilter(filter) },
                    label = { Text(filter.label) },
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Session count summary
        val sessionCount = state.sessions.size
        val totalMinutes = state.sessions.sumOf { it.durationSeconds } / 60
        Text(
            text = "$sessionCount sessions · $totalMinutes min total",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.semantics {
                contentDescription = "$sessionCount sessions, $totalMinutes minutes total practice"
                liveRegion = LiveRegionMode.Polite
            },
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Accuracy trend chart
        if (state.accuracyTrend.isNotEmpty()) {
            Text(
                text = "Accuracy Trend",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() },
            )
            Spacer(modifier = Modifier.height(4.dp))

            val accuracySummary = buildString {
                append("Accuracy trend: ")
                val trend = state.accuracyTrend
                append("${trend.size} sessions, ")
                append("latest ${String.format("%.0f", trend.last())}%, ")
                append("average ${String.format("%.0f", trend.average())}%")
            }
            val lineColor = MaterialTheme.colorScheme.primary
            val gridColor = MaterialTheme.colorScheme.outlineVariant

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clearAndSetSemantics {
                        contentDescription = accuracySummary
                    },
            ) {
                val data = state.accuracyTrend
                if (data.size < 2) return@Canvas

                val w = size.width
                val h = size.height
                val padding = 4.dp.toPx()

                // Grid lines at 25%, 50%, 75%, 100%
                for (pct in listOf(25f, 50f, 75f, 100f)) {
                    val y = h - (pct / 100f) * (h - padding * 2) - padding
                    drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
                }

                val stepX = (w - padding * 2) / (data.size - 1).coerceAtLeast(1)
                val path = Path()
                data.forEachIndexed { i, value ->
                    val x = padding + i * stepX
                    val y = h - (value / 100f).coerceIn(0f, 1f) * (h - padding * 2) - padding
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(path, lineColor, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))

                // Dots
                data.forEachIndexed { i, value ->
                    val x = padding + i * stepX
                    val y = h - (value / 100f).coerceIn(0f, 1f) * (h - padding * 2) - padding
                    drawCircle(lineColor, radius = 4.dp.toPx(), center = Offset(x, y))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Range evolution
        if (state.rangeHistory.isNotEmpty()) {
            Text(
                text = "Range Evolution",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() },
            )
            Spacer(modifier = Modifier.height(4.dp))

            val rangeSummary = buildString {
                append("Range evolution: ")
                val first = state.rangeHistory.first()
                val last = state.rangeHistory.last()
                append("first session ${first.first} to ${first.second}, ")
                append("latest session ${last.first} to ${last.second}")
            }
            val bandColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f)
            val borderColor = MaterialTheme.colorScheme.tertiary

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clearAndSetSemantics {
                        contentDescription = rangeSummary
                    },
            ) {
                val sessions = state.sessions.sortedBy { it.timestampMs }
                if (sessions.size < 2) return@Canvas

                val w = size.width
                val h = size.height
                val padding = 4.dp.toPx()

                val allSemitones = sessions.flatMap {
                    listOf(noteToSemitone(it.lowestNote), noteToSemitone(it.highestNote))
                }
                val minSt = (allSemitones.minOrNull() ?: 0) - 1
                val maxSt = (allSemitones.maxOrNull() ?: 1) + 1
                val range = (maxSt - minSt).coerceAtLeast(1)

                val stepX = (w - padding * 2) / (sessions.size - 1).coerceAtLeast(1)

                fun yForSemitone(st: Int): Float =
                    h - ((st - minSt).toFloat() / range) * (h - padding * 2) - padding

                // Band fill
                val bandPath = Path()
                sessions.forEachIndexed { i, s ->
                    val x = padding + i * stepX
                    val yHigh = yForSemitone(noteToSemitone(s.highestNote))
                    if (i == 0) bandPath.moveTo(x, yHigh) else bandPath.lineTo(x, yHigh)
                }
                sessions.reversed().forEachIndexed { i, s ->
                    val x = padding + (sessions.size - 1 - i) * stepX
                    val yLow = yForSemitone(noteToSemitone(s.lowestNote))
                    bandPath.lineTo(x, yLow)
                }
                bandPath.close()
                drawPath(bandPath, bandColor)

                // Top and bottom lines
                val topPath = Path()
                val bottomPath = Path()
                sessions.forEachIndexed { i, s ->
                    val x = padding + i * stepX
                    val yHigh = yForSemitone(noteToSemitone(s.highestNote))
                    val yLow = yForSemitone(noteToSemitone(s.lowestNote))
                    if (i == 0) {
                        topPath.moveTo(x, yHigh)
                        bottomPath.moveTo(x, yLow)
                    } else {
                        topPath.lineTo(x, yHigh)
                        bottomPath.lineTo(x, yLow)
                    }
                }
                drawPath(topPath, borderColor, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
                drawPath(bottomPath, borderColor, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Streak card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
            ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                StreakColumn(
                    label = "Current Streak",
                    value = "${state.currentStreak} day${if (state.currentStreak != 1) "s" else ""}",
                )
                StreakColumn(
                    label = "Longest Streak",
                    value = "${state.longestStreak} day${if (state.longestStreak != 1) "s" else ""}",
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Milestones
        Text(
            text = "Milestones",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(modifier = Modifier.height(8.dp))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MilestoneChecker.ALL_MILESTONES.forEach { milestone ->
                val earned = milestone.id in state.earnedMilestones
                MilestoneBadge(
                    title = milestone.title,
                    description = milestone.description,
                    earned = earned,
                )
            }
        }

        if (state.sessions.isEmpty()) {
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "No sessions recorded yet. Start a practice session to see your progress!",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics {
                        liveRegion = LiveRegionMode.Polite
                    },
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun StreakColumn(label: String, value: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.semantics(mergeDescendants = true) {
            contentDescription = "$label: $value"
        },
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
        )
    }
}

@Composable
private fun MilestoneBadge(title: String, description: String, earned: Boolean) {
    Card(
        modifier = Modifier
            .size(width = 100.dp, height = 90.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = if (earned) {
                    "$title earned: $description"
                } else {
                    "$title not earned: $description"
                }
            },
        colors = CardDefaults.cardColors(
            containerColor = if (earned) {
                MaterialTheme.colorScheme.tertiaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            },
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = if (earned) "\u2605" else "\u2606",
                style = MaterialTheme.typography.headlineSmall,
                color = if (earned) {
                    MaterialTheme.colorScheme.onTertiaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                },
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center,
                maxLines = 2,
                color = if (earned) {
                    MaterialTheme.colorScheme.onTertiaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                },
            )
        }
    }
}

private fun noteToSemitone(note: String): Int {
    val noteNames = mapOf(
        "C" to 0, "D" to 2, "E" to 4, "F" to 5, "G" to 7, "A" to 9, "B" to 11,
    )
    if (note.isBlank()) return 0
    var idx = 0
    val letter = note[idx].uppercase()
    idx++
    var modifier = 0
    while (idx < note.length && (note[idx] == '#' || note[idx] == 'b' || note[idx] == '♯' || note[idx] == '♭')) {
        if (note[idx] == '#' || note[idx] == '♯') modifier++
        if (note[idx] == 'b' || note[idx] == '♭') modifier--
        idx++
    }
    val octaveStr = note.substring(idx)
    val octave = octaveStr.toIntOrNull() ?: 4
    val base = noteNames[letter] ?: 0
    return (octave + 1) * 12 + base + modifier
}
