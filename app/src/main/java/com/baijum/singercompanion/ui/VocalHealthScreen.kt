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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
import com.baijum.singercompanion.domain.VocalLoadZone
import com.baijum.singercompanion.viewmodel.VocalHealthViewModel

private val SafeColor = Color(0xFF43A047)
private val ModerateColor = Color(0xFFFFA000)
private val HeavyColor = Color(0xFFE65100)
private val OverloadColor = Color(0xFFD32F2F)

@Composable
fun VocalHealthScreen(viewModel: VocalHealthViewModel) {
    val state by viewModel.uiState.collectAsState()

    val zoneColor = when (state.vocalLoadZone) {
        VocalLoadZone.SAFE -> SafeColor
        VocalLoadZone.MODERATE -> ModerateColor
        VocalLoadZone.HEAVY -> HeavyColor
        VocalLoadZone.OVERLOAD -> OverloadColor
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        // Vocal Load Meter
        Text(
            text = "Vocal Load",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(modifier = Modifier.height(8.dp))

        LinearProgressIndicator(
            progress = { state.loadProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp)
                .clearAndSetSemantics {
                    contentDescription = "Vocal load ${state.vocalLoadZone.label}, " +
                        "${state.todayMinutes} minutes today, " +
                        "${(state.loadProgress * 100).toInt()} percent of daily limit"
                    liveRegion = LiveRegionMode.Polite
                },
            color = zoneColor,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = state.vocalLoadZone.label,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = zoneColor,
            )
            Text(
                text = "${state.todayMinutes} min today",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = zoneAdvice(state.vocalLoadZone),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Quick-add practice buttons
        Text(
            text = "Log Practice Time",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(5, 15, 30).forEach { minutes ->
                Button(onClick = { viewModel.addPracticeTime(minutes) }) {
                    Text("+${minutes}m")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Hydration reminder
        if (state.showHydrationReminder) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                ),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Stay Hydrated!",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        Text(
                            text = "Drink some water to keep your voice healthy.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                    TextButton(onClick = { viewModel.dismissReminder() }) {
                        Text("OK")
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Weekly chart
        Text(
            text = "This Week",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(modifier = Modifier.height(4.dp))

        val weeklySummary = buildString {
            append("Weekly practice: ")
            state.weeklyData.forEach { (day, mins) ->
                append("$day $mins minutes, ")
            }
        }
        val barColor = MaterialTheme.colorScheme.primary

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clearAndSetSemantics {
                    contentDescription = weeklySummary
                },
        ) {
            val data = state.weeklyData
            if (data.isEmpty()) return@Canvas

            val w = size.width
            val h = size.height
            val bottomPadding = 24.dp.toPx()
            val chartHeight = h - bottomPadding
            val maxMinutes = data.maxOf { it.second }.coerceAtLeast(30).toFloat()
            val barWidth = (w / data.size) * 0.6f
            val gap = (w / data.size) * 0.4f

            data.forEachIndexed { i, (_, minutes) ->
                val barHeight = (minutes / maxMinutes) * chartHeight
                val x = i * (barWidth + gap) + gap / 2
                val y = chartHeight - barHeight

                drawRect(
                    color = barColor,
                    topLeft = Offset(x, y),
                    size = Size(barWidth, barHeight),
                )
            }
        }

        // Day labels
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            state.weeklyData.forEach { (day, _) ->
                Text(
                    text = day,
                    style = MaterialTheme.typography.labelSmall,
                    textAlign = TextAlign.Center,
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Vocal health tips
        Text(
            text = "Vocal Health Tips",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(modifier = Modifier.height(8.dp))

        val tips = listOf(
            "Warm up gently before intense singing.",
            "Stay hydrated -- drink water throughout the day.",
            "Avoid whispering; it can strain your vocal cords.",
            "Rest your voice after extended practice sessions.",
            "Use humming as a gentle cool-down exercise.",
            "Avoid singing through pain or hoarseness.",
            "Limit caffeine and alcohol, which can dehydrate your vocal cords.",
        )
        tips.forEach { tip ->
            Text(
                text = "\u2022 $tip",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(vertical = 2.dp),
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

private fun zoneAdvice(zone: VocalLoadZone): String = when (zone) {
    VocalLoadZone.SAFE -> "Your voice is fresh. Good time for challenging exercises."
    VocalLoadZone.MODERATE -> "Moderate use today. Consider lighter exercises."
    VocalLoadZone.HEAVY -> "Heavy use today. Focus on gentle warm-downs."
    VocalLoadZone.OVERLOAD -> "Voice overload! Rest your voice and hydrate."
}
