package com.baijum.singercompanion

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.baijum.singercompanion.data.PitchMonitorSettings
import com.baijum.singercompanion.ui.SingerAppScreen
import com.baijum.singercompanion.ui.theme.SingerCompanionTheme
import com.baijum.singercompanion.viewmodel.PitchMonitorViewModel
import com.baijum.singercompanion.viewmodel.SettingsViewModel

class MainActivity : AppCompatActivity() {

    private val settingsViewModel: SettingsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val appSettings by settingsViewModel.settings.collectAsState()
            val pitchMonitorViewModel: PitchMonitorViewModel = viewModel()

            LaunchedEffect(appSettings.pitchMonitor.noiseGateSensitivity) {
                pitchMonitorViewModel.setNoiseGateRms(
                    PitchMonitorSettings.sensitivityToRms(appSettings.pitchMonitor.noiseGateSensitivity)
                )
            }

            SingerCompanionTheme(themeMode = appSettings.display.themeMode) {
                SingerAppScreen(
                    appSettings = appSettings,
                    pitchMonitorViewModel = pitchMonitorViewModel,
                    versionName = BuildConfig.VERSION_NAME,
                    onDisplaySettingsChange = { settingsViewModel.updateDisplay { it } },
                    onTunerSettingsChange = { settingsViewModel.updateTuner { it } },
                    onPitchMonitorSettingsChange = { settingsViewModel.updatePitchMonitor { it } },
                    onSingerSettingsChange = { settingsViewModel.updateSinger { it } },
                    onLatencyChange = { settingsViewModel.updateLatencyCompensation(it) },
                    onExportSessions = { /* TODO: wire CSV export via share sheet */ },
                )
            }
        }
    }
}
