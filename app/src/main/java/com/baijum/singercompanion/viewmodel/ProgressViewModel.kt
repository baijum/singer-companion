package com.baijum.singercompanion.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.baijum.singercompanion.data.AppDatabase
import com.baijum.singercompanion.data.SessionRecord
import com.baijum.singercompanion.domain.Milestone
import com.baijum.singercompanion.domain.MilestoneChecker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone

enum class TimeFilter(val label: String) {
    WEEK("This Week"), MONTH("This Month"), ALL("All Time")
}

data class ProgressUiState(
    val sessions: List<SessionRecord> = emptyList(),
    val accuracyTrend: List<Float> = emptyList(),
    val rangeHistory: List<Pair<String, String>> = emptyList(),
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val earnedMilestones: Set<String> = emptySet(),
    val newMilestones: List<Milestone> = emptyList(),
    val timeFilter: TimeFilter = TimeFilter.ALL,
)

class ProgressViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getInstance(application).sessionDao()
    private val prefs = application.getSharedPreferences("progress_prefs", Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(ProgressUiState())
    val uiState: StateFlow<ProgressUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun setTimeFilter(filter: TimeFilter) {
        _uiState.update { it.copy(timeFilter = filter) }
        loadData()
    }

    fun dismissNewMilestones() {
        val current = _uiState.value
        val updated = current.earnedMilestones + current.newMilestones.map { it.id }
        prefs.edit().putStringSet("earned_milestones", updated).apply()
        _uiState.update { it.copy(newMilestones = emptyList(), earnedMilestones = updated) }
    }

    private fun loadData() {
        viewModelScope.launch {
            val allSessions = dao.getAll()
            val filter = _uiState.value.timeFilter
            val sinceMs = filterCutoffMs(filter)
            val filtered = if (sinceMs > 0) {
                allSessions.filter { it.timestampMs >= sinceMs }
            } else {
                allSessions
            }

            val chronological = filtered.sortedBy { it.timestampMs }
            val accuracyTrend = chronological.map { it.accuracyPercent }
            val rangeHistory = chronological.map { it.lowestNote to it.highestNote }

            val currentStreak = calculateCurrentStreak(allSessions)
            val longestStreak = calculateLongestStreak(allSessions)

            val previouslyEarned = prefs.getStringSet("earned_milestones", emptySet()) ?: emptySet()
            val newMilestones = MilestoneChecker.checkNewMilestones(allSessions, previouslyEarned)
            val allEarned = previouslyEarned + newMilestones.map { it.id }

            _uiState.update {
                it.copy(
                    sessions = filtered,
                    accuracyTrend = accuracyTrend,
                    rangeHistory = rangeHistory,
                    currentStreak = currentStreak,
                    longestStreak = longestStreak,
                    earnedMilestones = allEarned,
                    newMilestones = newMilestones,
                )
            }
        }
    }

    private fun filterCutoffMs(filter: TimeFilter): Long {
        if (filter == TimeFilter.ALL) return 0L
        val cal = Calendar.getInstance(TimeZone.getDefault())
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        when (filter) {
            TimeFilter.WEEK -> cal.add(Calendar.DAY_OF_YEAR, -7)
            TimeFilter.MONTH -> cal.add(Calendar.MONTH, -1)
            else -> {}
        }
        return cal.timeInMillis
    }

    private fun calculateCurrentStreak(sessions: List<SessionRecord>): Int {
        if (sessions.isEmpty()) return 0
        val calendar = Calendar.getInstance(TimeZone.getDefault())
        val uniqueDays = sessions.map { session ->
            calendar.timeInMillis = session.timestampMs
            val year = calendar.get(Calendar.YEAR)
            val day = calendar.get(Calendar.DAY_OF_YEAR)
            year * 400 + day
        }.toSortedSet().toList().sortedDescending()

        calendar.timeInMillis = System.currentTimeMillis()
        val todayKey = calendar.get(Calendar.YEAR) * 400 + calendar.get(Calendar.DAY_OF_YEAR)
        val yesterdayKey = todayKey - 1

        if (uniqueDays.first() != todayKey && uniqueDays.first() != yesterdayKey) return 0

        var streak = 1
        for (i in 1 until uniqueDays.size) {
            if (uniqueDays[i - 1] - uniqueDays[i] == 1) {
                streak++
            } else {
                break
            }
        }
        return streak
    }

    private fun calculateLongestStreak(sessions: List<SessionRecord>): Int {
        if (sessions.isEmpty()) return 0
        val calendar = Calendar.getInstance(TimeZone.getDefault())
        val uniqueDays = sessions.map { session ->
            calendar.timeInMillis = session.timestampMs
            val year = calendar.get(Calendar.YEAR)
            val day = calendar.get(Calendar.DAY_OF_YEAR)
            year * 400 + day
        }.toSortedSet().toList()

        if (uniqueDays.size == 1) return 1

        var longest = 1
        var current = 1
        for (i in 1 until uniqueDays.size) {
            if (uniqueDays[i] - uniqueDays[i - 1] == 1) {
                current++
                if (current > longest) longest = current
            } else {
                current = 1
            }
        }
        return longest
    }
}
