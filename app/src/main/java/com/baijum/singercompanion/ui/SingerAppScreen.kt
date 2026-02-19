package com.baijum.singercompanion.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.baijum.singercompanion.R
import com.baijum.singercompanion.data.AppSettings
import com.baijum.singercompanion.viewmodel.AccompanimentViewModel
import com.baijum.singercompanion.viewmodel.BreathingViewModel
import com.baijum.singercompanion.viewmodel.DroneViewModel
import com.baijum.singercompanion.viewmodel.EarTrainingViewModel
import com.baijum.singercompanion.viewmodel.FeedbackViewModel
import com.baijum.singercompanion.viewmodel.IntonationViewModel
import com.baijum.singercompanion.viewmodel.PitchMonitorViewModel
import com.baijum.singercompanion.viewmodel.ProgressViewModel
import com.baijum.singercompanion.viewmodel.RecordingViewModel
import com.baijum.singercompanion.viewmodel.SightSingingViewModel
import com.baijum.singercompanion.viewmodel.SolfegeViewModel
import com.baijum.singercompanion.viewmodel.StyleModesViewModel
import com.baijum.singercompanion.viewmodel.VibratoViewModel
import com.baijum.singercompanion.viewmodel.VocalHealthViewModel
import com.baijum.singercompanion.viewmodel.WarmUpViewModel
import kotlinx.coroutines.launch

private const val NAV_PITCH_MONITOR = 0
private const val NAV_SOLFEGE_PRACTICE = 1
private const val NAV_SCALE_WARMUP = 2
private const val NAV_REFERENCE_TONE = 3
private const val NAV_SINGING_FEEDBACK = 4
private const val NAV_INTONATION_TRAINING = 5
private const val NAV_EAR_TRAINING = 6
private const val NAV_SIGHT_SINGING = 7
private const val NAV_VIBRATO_ANALYSIS = 8
private const val NAV_BREATHING_TRAINER = 9
private const val NAV_RECORDING_PLAYBACK = 10
private const val NAV_STYLE_MODES = 11
private const val NAV_ACCOMPANIMENT = 12
private const val NAV_VOCAL_HEALTH = 13
private const val NAV_PROGRESS_TRACKING = 14

private data class DrawerItem(
    val index: Int,
    val label: String,
    val icon: ImageVector,
)

private data class DrawerSection(
    val title: String,
    val items: List<DrawerItem>,
)

@Composable
private fun drawerSections(): List<DrawerSection> = listOf(
    DrawerSection(
        stringResource(R.string.nav_section_practice), listOf(
            DrawerItem(NAV_PITCH_MONITOR, stringResource(R.string.nav_pitch_monitor), Icons.Filled.Mic),
            DrawerItem(NAV_SOLFEGE_PRACTICE, stringResource(R.string.nav_solfege_practice), Icons.Filled.MusicNote),
            DrawerItem(NAV_SCALE_WARMUP, stringResource(R.string.nav_scale_warmup), Icons.Filled.PlayArrow),
            DrawerItem(NAV_REFERENCE_TONE, stringResource(R.string.nav_reference_tone), Icons.Filled.MusicNote),
            DrawerItem(NAV_SINGING_FEEDBACK, stringResource(R.string.nav_singing_feedback), Icons.Filled.Star),
        )
    ),
    DrawerSection(
        stringResource(R.string.nav_section_train), listOf(
            DrawerItem(NAV_INTONATION_TRAINING, stringResource(R.string.nav_intonation_training), Icons.Filled.Search),
            DrawerItem(NAV_EAR_TRAINING, stringResource(R.string.nav_ear_training), Icons.Filled.Favorite),
            DrawerItem(NAV_SIGHT_SINGING, stringResource(R.string.nav_sight_singing), Icons.AutoMirrored.Filled.List),
            DrawerItem(NAV_VIBRATO_ANALYSIS, stringResource(R.string.nav_vibrato_analysis), Icons.Filled.Refresh),
            DrawerItem(NAV_BREATHING_TRAINER, stringResource(R.string.nav_breathing_trainer), Icons.Filled.Info),
        )
    ),
    DrawerSection(
        stringResource(R.string.nav_section_advanced), listOf(
            DrawerItem(NAV_RECORDING_PLAYBACK, stringResource(R.string.nav_recording_playback), Icons.Filled.Mic),
            DrawerItem(NAV_STYLE_MODES, stringResource(R.string.nav_style_modes), Icons.Filled.Star),
            DrawerItem(NAV_ACCOMPANIMENT, stringResource(R.string.nav_accompaniment), Icons.Filled.PlayArrow),
            DrawerItem(NAV_VOCAL_HEALTH, stringResource(R.string.nav_vocal_health), Icons.Filled.Favorite),
            DrawerItem(NAV_PROGRESS_TRACKING, stringResource(R.string.nav_progress_tracking), Icons.Filled.Build),
        )
    ),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SingerAppScreen(
    appSettings: AppSettings,
    pitchMonitorViewModel: PitchMonitorViewModel,
    versionName: String,
    onDisplaySettingsChange: (com.baijum.singercompanion.data.DisplaySettings) -> Unit,
    onTunerSettingsChange: (com.baijum.singercompanion.data.TunerSettings) -> Unit,
    onPitchMonitorSettingsChange: (com.baijum.singercompanion.data.PitchMonitorSettings) -> Unit,
    onSingerSettingsChange: (com.baijum.singercompanion.data.SingerSettings) -> Unit,
    onLatencyChange: (Int) -> Unit = {},
    onExportSessions: () -> Unit = {},
) {
    val droneViewModel: DroneViewModel = viewModel()
    val warmUpViewModel: WarmUpViewModel = viewModel()
    val breathingViewModel: BreathingViewModel = viewModel()
    val feedbackViewModel: FeedbackViewModel = viewModel()
    val solfegeViewModel: SolfegeViewModel = viewModel()
    val intonationViewModel: IntonationViewModel = viewModel()
    val vibratoViewModel: VibratoViewModel = viewModel()
    val earTrainingViewModel: EarTrainingViewModel = viewModel()
    val sightSingingViewModel: SightSingingViewModel = viewModel()
    val recordingViewModel: RecordingViewModel = viewModel()
    val accompanimentViewModel: AccompanimentViewModel = viewModel()
    val progressViewModel: ProgressViewModel = viewModel()
    val vocalHealthViewModel: VocalHealthViewModel = viewModel()
    val styleModesViewModel: StyleModesViewModel = viewModel()

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var selectedSection by rememberSaveable { mutableIntStateOf(NAV_PITCH_MONITOR) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    val sections = drawerSections()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        text = "Singer Companion",
                        modifier = Modifier
                            .padding(horizontal = 28.dp, vertical = 24.dp)
                            .semantics { heading() },
                        style = MaterialTheme.typography.titleLarge,
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 28.dp))
                    Spacer(modifier = Modifier.height(12.dp))

                    sections.forEachIndexed { sectionIndex, section ->
                        Text(
                            text = section.title,
                            modifier = Modifier
                                .padding(horizontal = 28.dp, vertical = 8.dp)
                                .semantics { heading() },
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        section.items.forEach { item ->
                            NavigationDrawerItem(
                                icon = {
                                    Icon(item.icon, contentDescription = null)
                                },
                                label = { Text(item.label) },
                                selected = selectedSection == item.index,
                                onClick = {
                                    selectedSection = item.index
                                    scope.launch { drawerState.close() }
                                },
                                modifier = Modifier.padding(horizontal = 12.dp),
                            )
                        }
                        if (sectionIndex < sections.lastIndex) {
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        },
    ) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = currentScreenTitle(selectedSection, sections),
                            modifier = Modifier.semantics { heading() },
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(
                                imageVector = Icons.Filled.Menu,
                                contentDescription = stringResource(R.string.cd_open_drawer),
                            )
                        }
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
                when (selectedSection) {
                    NAV_PITCH_MONITOR -> PitchMonitorScreen(viewModel = pitchMonitorViewModel)
                    NAV_SOLFEGE_PRACTICE -> SolfegeScreen(viewModel = solfegeViewModel)
                    NAV_SCALE_WARMUP -> WarmUpScreen(viewModel = warmUpViewModel)
                    NAV_REFERENCE_TONE -> DroneScreen(viewModel = droneViewModel)
                    NAV_SINGING_FEEDBACK -> FeedbackScreen(viewModel = feedbackViewModel)
                    NAV_INTONATION_TRAINING -> IntonationScreen(viewModel = intonationViewModel)
                    NAV_EAR_TRAINING -> EarTrainingScreen(viewModel = earTrainingViewModel)
                    NAV_SIGHT_SINGING -> SightSingingScreen(viewModel = sightSingingViewModel)
                    NAV_VIBRATO_ANALYSIS -> VibratoScreen(viewModel = vibratoViewModel)
                    NAV_BREATHING_TRAINER -> BreathingScreen(viewModel = breathingViewModel)
                    NAV_RECORDING_PLAYBACK -> RecordingsScreen(viewModel = recordingViewModel)
                    NAV_STYLE_MODES -> StyleModesScreen(viewModel = styleModesViewModel)
                    NAV_ACCOMPANIMENT -> AccompanimentScreen(viewModel = accompanimentViewModel)
                    NAV_VOCAL_HEALTH -> VocalHealthScreen(viewModel = vocalHealthViewModel)
                    NAV_PROGRESS_TRACKING -> ProgressScreen(viewModel = progressViewModel)
                }
            }
        }

        if (showSettings) {
            SettingsSheet(
                displaySettings = appSettings.display,
                onDisplaySettingsChange = onDisplaySettingsChange,
                tunerSettings = appSettings.tuner,
                onTunerSettingsChange = onTunerSettingsChange,
                pitchMonitorSettings = appSettings.pitchMonitor,
                onPitchMonitorSettingsChange = onPitchMonitorSettingsChange,
                singerSettings = appSettings.singer,
                onSingerSettingsChange = onSingerSettingsChange,
                latencyCompensationMs = appSettings.latencyCompensationMs,
                onLatencyChange = onLatencyChange,
                onExportSessions = onExportSessions,
                versionName = versionName,
                onDismiss = { showSettings = false },
            )
        }
    }
}

private fun currentScreenTitle(
    selectedSection: Int,
    sections: List<DrawerSection>,
): String {
    for (section in sections) {
        for (item in section.items) {
            if (item.index == selectedSection) return item.label
        }
    }
    return ""
}
