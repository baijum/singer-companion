package com.baijum.singercompanion.viewmodel

import android.app.Application
import android.content.SharedPreferences
import androidx.lifecycle.AndroidViewModel
import com.baijum.singercompanion.data.AppSettings
import com.baijum.singercompanion.data.DisplaySettings
import com.baijum.singercompanion.data.PitchMonitorSettings
import com.baijum.singercompanion.data.SingerSettings
import com.baijum.singercompanion.data.ThemeMode
import com.baijum.singercompanion.data.TunerSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs: SharedPreferences =
        application.getSharedPreferences(PREFS_NAME, android.content.Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(loadSettings())

    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    fun updateDisplay(transform: (DisplaySettings) -> DisplaySettings) {
        _settings.update { current ->
            current.copy(display = transform(current.display)).also { saveSettings(it) }
        }
    }

    fun updateTuner(transform: (TunerSettings) -> TunerSettings) {
        _settings.update { current ->
            current.copy(tuner = transform(current.tuner)).also { saveSettings(it) }
        }
    }

    fun updatePitchMonitor(transform: (PitchMonitorSettings) -> PitchMonitorSettings) {
        _settings.update { current ->
            current.copy(pitchMonitor = transform(current.pitchMonitor)).also { saveSettings(it) }
        }
    }

    fun updateSinger(transform: (SingerSettings) -> SingerSettings) {
        _settings.update { current ->
            current.copy(singer = transform(current.singer)).also { saveSettings(it) }
        }
    }

    fun exportSettings(): AppSettings = _settings.value

    private fun saveSettings(s: AppSettings) {
        prefs.edit()
            .putString(KEY_THEME_MODE, s.display.themeMode.name)
            .putFloat(KEY_A4_REFERENCE, s.tuner.a4Reference)
            .putFloat(KEY_NOISE_GATE_SENSITIVITY, s.pitchMonitor.noiseGateSensitivity)
            .putBoolean(KEY_USE_SOLFEGE, s.singer.useSolfege)
            .apply()
    }

    private fun loadSettings(): AppSettings {
        if (!prefs.contains(KEY_THEME_MODE)) return AppSettings()

        return AppSettings(
            display = DisplaySettings(
                themeMode = try {
                    ThemeMode.valueOf(prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.name)!!)
                } catch (_: Exception) {
                    ThemeMode.SYSTEM
                },
            ),
            tuner = TunerSettings(
                a4Reference = prefs.getFloat(KEY_A4_REFERENCE, TunerSettings.DEFAULT_A4_REFERENCE),
            ),
            pitchMonitor = PitchMonitorSettings(
                noiseGateSensitivity = prefs.getFloat(KEY_NOISE_GATE_SENSITIVITY, PitchMonitorSettings.DEFAULT_SENSITIVITY),
            ),
            singer = SingerSettings(
                useSolfege = prefs.getBoolean(KEY_USE_SOLFEGE, false),
            ),
        )
    }

    companion object {
        private const val PREFS_NAME = "singer_settings"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_A4_REFERENCE = "a4_reference"
        private const val KEY_NOISE_GATE_SENSITIVITY = "noise_gate_sensitivity"
        private const val KEY_USE_SOLFEGE = "use_solfege"
    }
}
