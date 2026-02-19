package com.baijum.singercompanion.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import com.baijum.singercompanion.domain.VocalLoadCalculator
import com.baijum.singercompanion.domain.VocalLoadZone
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

data class VocalHealthUiState(
    val todayMinutes: Int = 0,
    val vocalLoadZone: VocalLoadZone = VocalLoadZone.SAFE,
    val loadProgress: Float = 0f,
    val showHydrationReminder: Boolean = false,
    val weeklyData: List<Pair<String, Int>> = emptyList(),
)

class VocalHealthViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("vocal_health_prefs", Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(VocalHealthUiState())
    val uiState: StateFlow<VocalHealthUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun addPracticeTime(minutes: Int) {
        val key = todayKey()
        val current = prefs.getInt(key, 0)
        val updated = current + minutes
        prefs.edit().putInt(key, updated).apply()
        prefs.edit().putLong("last_hydration_reminder", System.currentTimeMillis()).apply()
        refresh()
    }

    fun dismissReminder() {
        prefs.edit().putLong("last_hydration_reminder", System.currentTimeMillis()).apply()
        _uiState.update { it.copy(showHydrationReminder = false) }
    }

    private fun refresh() {
        val todayMinutes = prefs.getInt(todayKey(), 0)
        val zone = VocalLoadCalculator.zone(todayMinutes)
        val progress = VocalLoadCalculator.progress(todayMinutes)
        val lastReminder = prefs.getLong("last_hydration_reminder", 0L)
        val showReminder = todayMinutes > 0 &&
            VocalLoadCalculator.shouldRemindHydration(lastReminder, System.currentTimeMillis())
        val weeklyData = loadWeeklyData()

        _uiState.update {
            VocalHealthUiState(
                todayMinutes = todayMinutes,
                vocalLoadZone = zone,
                loadProgress = progress,
                showHydrationReminder = showReminder,
                weeklyData = weeklyData,
            )
        }
    }

    private fun loadWeeklyData(): List<Pair<String, Int>> {
        val dayFormat = SimpleDateFormat("EEE", Locale.getDefault())
        val keyFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val cal = Calendar.getInstance(TimeZone.getDefault())

        return (6 downTo 0).map { daysAgo ->
            cal.timeInMillis = System.currentTimeMillis()
            cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
            val label = dayFormat.format(cal.time)
            val key = "practice_${keyFormat.format(cal.time)}"
            val minutes = prefs.getInt(key, 0)
            label to minutes
        }
    }

    private fun todayKey(): String {
        val keyFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return "practice_${keyFormat.format(System.currentTimeMillis())}"
    }
}
