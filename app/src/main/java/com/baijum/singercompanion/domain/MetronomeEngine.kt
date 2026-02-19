package com.baijum.singercompanion.domain

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

data class BeatEvent(
    val beatNumber: Int,
    val barNumber: Int,
    val isDownbeat: Boolean,
    val timestampMs: Long,
)

class MetronomeEngine(
    var bpm: Int = 120,
    var beatsPerBar: Int = 4,
) {
    val intervalMs: Long get() = 60_000L / bpm

    private val tapTimestamps = mutableListOf<Long>()

    fun beats(countInBars: Int = 0): Flow<BeatEvent> = flow {
        val startTime = System.currentTimeMillis()
        var elapsedMs = 0L

        repeat(countInBars * beatsPerBar) { i ->
            val beatNumber = i % beatsPerBar
            val barNumber = i / beatsPerBar
            emit(
                BeatEvent(
                    beatNumber = beatNumber,
                    barNumber = barNumber,
                    isDownbeat = beatNumber == 0,
                    timestampMs = startTime + elapsedMs,
                ),
            )
            delay(intervalMs)
            elapsedMs += intervalMs
        }

        var beatNumber = 0
        var barNumber = countInBars
        while (true) {
            emit(
                BeatEvent(
                    beatNumber = beatNumber,
                    barNumber = barNumber,
                    isDownbeat = beatNumber == 0,
                    timestampMs = startTime + elapsedMs,
                ),
            )
            delay(intervalMs)
            elapsedMs += intervalMs
            beatNumber = (beatNumber + 1) % beatsPerBar
            if (beatNumber == 0) barNumber++
        }
    }

    fun tap(timestampMs: Long): Int? {
        tapTimestamps.add(timestampMs)
        if (tapTimestamps.size > 4) tapTimestamps.removeAt(0)
        if (tapTimestamps.size < 2) return null
        val intervals = tapTimestamps.zipWithNext { a, b -> b - a }
        val avgIntervalMs = intervals.average()
        if (avgIntervalMs <= 0) return null
        return (60_000.0 / avgIntervalMs).toInt().coerceIn(40, 240)
    }

    fun resetTaps() {
        tapTimestamps.clear()
    }
}
