package com.baijum.singercompanion.domain

import com.baijum.singercompanion.data.SessionRecord

object CsvExporter {
    fun exportSessions(sessions: List<SessionRecord>): String {
        val sb = StringBuilder()
        sb.appendLine("timestamp,duration_seconds,accuracy_percent,avg_cents_offset,stability_score,lowest_note,highest_note,range_semitones,exercise_type")
        for (s in sessions) {
            sb.appendLine(
                "${s.timestampMs},${s.durationSeconds},${s.accuracyPercent}," +
                    "${s.avgCentsOffset},${s.stabilityScore},${s.lowestNote}," +
                    "${s.highestNote},${s.rangeSemitones},${s.exerciseType ?: ""}"
            )
        }
        return sb.toString()
    }
}
