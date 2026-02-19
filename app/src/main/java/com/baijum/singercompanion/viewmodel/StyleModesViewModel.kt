package com.baijum.singercompanion.viewmodel

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.AndroidViewModel
import com.baijum.singercompanion.domain.StyleMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class StyleModesViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs: SharedPreferences =
        application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _selectedMode = MutableStateFlow(loadStyleMode())
    val selectedMode: StateFlow<StyleMode> = _selectedMode.asStateFlow()

    fun selectMode(mode: StyleMode) {
        _selectedMode.value = mode
        prefs.edit().putString(KEY_STYLE_MODE, mode.name).apply()
    }

    private fun loadStyleMode(): StyleMode = try {
        StyleMode.valueOf(prefs.getString(KEY_STYLE_MODE, StyleMode.POP.name)!!)
    } catch (_: Exception) {
        StyleMode.POP
    }

    companion object {
        private const val PREFS_NAME = "singer_settings"
        private const val KEY_STYLE_MODE = "style_mode"
    }
}
