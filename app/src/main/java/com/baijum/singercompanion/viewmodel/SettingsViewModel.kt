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
import com.baijum.singercompanion.domain.StyleMode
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

    fun updateStyleMode(mode: StyleMode) {
        _settings.update { current ->
            current.copy(styleMode = mode).also { saveSettings(it) }
        }
    }

    fun updateLatencyCompensation(ms: Int) {
        _settings.update { current ->
            current.copy(
                latencyCompensationMs = ms.coerceIn(
                    AppSettings.MIN_LATENCY_MS,
                    AppSettings.MAX_LATENCY_MS,
                ),
            ).also { saveSettings(it) }
        }
    }

    fun exportSettings(): AppSettings = _settings.value

    private fun saveSettings(s: AppSettings) {
        prefs.edit()
            .putString(KEY_THEME_MODE, s.display.themeMode.name)
            .putFloat(KEY_A4_REFERENCE, s.tuner.a4Reference)
            .putFloat(KEY_NOISE_GATE_SENSITIVITY, s.pitchMonitor.noiseGateSensitivity)
            .putBoolean(KEY_USE_SOLFEGE, s.singer.useSolfege)
            .putString(KEY_STYLE_MODE, s.styleMode.name)
            .putInt(KEY_LATENCY_COMPENSATION, s.latencyCompensationMs)
            .apply()
    }

    private fun loadSettings(): AppSettings {
        if (!prefs.contains(KEY_THEME_MODE)) return AppSettings()

        val styleMode = try {
            StyleMode.valueOf(prefs.getString(KEY_STYLE_MODE, StyleMode.POP.name)!!)
        } catch (_: Exception) {
            StyleMode.POP
        }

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
            styleMode = styleMode,
            latencyCompensationMs = prefs.getInt(KEY_LATENCY_COMPENSATION, 0),
        )
    }

    companion object {
        private const val PREFS_NAME = "singer_settings"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_A4_REFERENCE = "a4_reference"
        private const val KEY_NOISE_GATE_SENSITIVITY = "noise_gate_sensitivity"
        private const val KEY_USE_SOLFEGE = "use_solfege"
        private const val KEY_STYLE_MODE = "style_mode"
        private const val KEY_LATENCY_COMPENSATION = "latency_compensation_ms"
    }
}
