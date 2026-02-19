package com.baijum.singercompanion

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.viewmodel.compose.viewModel
import com.baijum.singercompanion.data.PitchMonitorSettings
import com.baijum.singercompanion.ui.PitchMonitorScreen
import com.baijum.singercompanion.ui.SettingsSheet
import com.baijum.singercompanion.ui.theme.SingerCompanionTheme
import com.baijum.singercompanion.viewmodel.PitchMonitorViewModel
import com.baijum.singercompanion.viewmodel.SettingsViewModel

class MainActivity : AppCompatActivity() {

    private val settingsViewModel: SettingsViewModel by viewModels()

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val appSettings by settingsViewModel.settings.collectAsState()
            val pitchMonitorViewModel: PitchMonitorViewModel = viewModel()
            var showSettings by remember { mutableStateOf(false) }

            LaunchedEffect(appSettings.pitchMonitor.noiseGateSensitivity) {
                pitchMonitorViewModel.setNoiseGateRms(
                    PitchMonitorSettings.sensitivityToRms(appSettings.pitchMonitor.noiseGateSensitivity)
                )
            }

            SingerCompanionTheme(themeMode = appSettings.display.themeMode) {
                Scaffold(
                    topBar = {
                        CenterAlignedTopAppBar(
                            title = {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    modifier = Modifier.semantics { heading() },
                                )
                            },
                            actions = {
                                IconButton(onClick = { showSettings = true }) {
                                    Icon(
                                        imageVector = Icons.Filled.Settings,
                                        contentDescription = stringResource(R.string.cd_open_settings),
                                    )
                                }
                            },
                        )
                    },
                ) { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                        PitchMonitorScreen(viewModel = pitchMonitorViewModel)
                    }
                }

                if (showSettings) {
                    SettingsSheet(
                        displaySettings = appSettings.display,
                        onDisplaySettingsChange = { settingsViewModel.updateDisplay { it } },
                        tunerSettings = appSettings.tuner,
                        onTunerSettingsChange = { settingsViewModel.updateTuner { it } },
                        pitchMonitorSettings = appSettings.pitchMonitor,
                        onPitchMonitorSettingsChange = { settingsViewModel.updatePitchMonitor { it } },
                        singerSettings = appSettings.singer,
                        onSingerSettingsChange = { settingsViewModel.updateSinger { it } },
                        versionName = BuildConfig.VERSION_NAME,
                        onDismiss = { showSettings = false },
                    )
                }
            }
        }
    }
}
