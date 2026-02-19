package com.baijum.singercompanion.domain

import com.baijum.singercompanion.data.SessionRecord
import java.util.Calendar
import java.util.TimeZone

data class Milestone(val id: String, val title: String, val description: String)

object MilestoneChecker {

    val ALL_MILESTONES = listOf(
        Milestone("first_session", "First Session", "Complete your first practice session"),
        Milestone("streak_3", "3-Day Streak", "Practice 3 days in a row"),
        Milestone("streak_7", "7-Day Streak", "Practice 7 days in a row"),
        Milestone("streak_30", "30-Day Streak", "Practice 30 days in a row"),
        Milestone("pitch_perfect", "Pitch Perfect", "Achieve 95%+ accuracy in a session"),
        Milestone("steady_voice", "Steady Voice", "Achieve 0.9+ stability score"),
        Milestone("range_expand", "Range Expansion", "Expand range by 3+ semitones vs first session"),
        Milestone("octave_club", "Octave Club", "Sing a range of 2+ octaves in a session"),
        Milestone("practice_hour", "Practice Hour", "Accumulate 60 min total practice"),
        Milestone("practice_marathon", "Practice Marathon", "Accumulate 10 hours total practice"),
    )

    fun checkNewMilestones(
        sessions: List<SessionRecord>,
        previouslyEarned: Set<String>,
    ): List<Milestone> {
        if (sessions.isEmpty()) return emptyList()

        val earned = mutableListOf<Milestone>()
        val longestStreak = longestConsecutiveDayStreak(sessions)
        val totalSeconds = sessions.sumOf { it.durationSeconds.toLong() }
        val firstRange = sessions.minByOrNull { it.timestampMs }?.rangeSemitones ?: 0
        val maxRange = sessions.maxOf { it.rangeSemitones }

        for (milestone in ALL_MILESTONES) {
            if (milestone.id in previouslyEarned) continue
            val qualifies = when (milestone.id) {
                "first_session" -> true
                "streak_3" -> longestStreak >= 3
                "streak_7" -> longestStreak >= 7
                "streak_30" -> longestStreak >= 30
                "pitch_perfect" -> sessions.any { it.accuracyPercent >= 95f }
                "steady_voice" -> sessions.any { it.stabilityScore >= 0.9f }
                "range_expand" -> (maxRange - firstRange) >= 3
                "octave_club" -> sessions.any { it.rangeSemitones >= 24 }
                "practice_hour" -> totalSeconds >= 3600L
                "practice_marathon" -> totalSeconds >= 36000L
                else -> false
            }
            if (qualifies) earned.add(milestone)
        }
        return earned
    }

    private fun longestConsecutiveDayStreak(sessions: List<SessionRecord>): Int {
        if (sessions.isEmpty()) return 0

        val calendar = Calendar.getInstance(TimeZone.getDefault())
        val uniqueDays = sessions.map { session ->
            calendar.timeInMillis = session.timestampMs
            val year = calendar.get(Calendar.YEAR)
            val day = calendar.get(Calendar.DAY_OF_YEAR)
            year * 400 + day
        }.toSortedSet()

        if (uniqueDays.size == 1) return 1

        var longest = 1
        var current = 1
        val sorted = uniqueDays.toList()
        for (i in 1 until sorted.size) {
            if (sorted[i] - sorted[i - 1] == 1) {
                current++
                if (current > longest) longest = current
            } else {
                current = 1
            }
        }
        return longest
    }
}
