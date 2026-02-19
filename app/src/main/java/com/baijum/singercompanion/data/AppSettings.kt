package com.baijum.singercompanion.data

import com.baijum.singercompanion.domain.StyleMode

enum class ThemeMode(val label: String) {
    LIGHT("Light"),
    DARK("Dark"),
    SYSTEM("System"),
    HIGH_CONTRAST("High Contrast"),
}

data class DisplaySettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
)

data class PitchMonitorSettings(
    val noiseGateSensitivity: Float = DEFAULT_SENSITIVITY,
) {
    companion object {
        const val DEFAULT_SENSITIVITY = 0.0f
        const val MIN_SENSITIVITY = 0.0f
        const val MAX_SENSITIVITY = 1.0f

        fun sensitivityToRms(sensitivity: Float): Float =
            0.04f - (sensitivity.coerceIn(MIN_SENSITIVITY, MAX_SENSITIVITY) * 0.037f)
    }
}

data class TunerSettings(
    val a4Reference: Float = DEFAULT_A4_REFERENCE,
) {
    companion object {
        const val DEFAULT_A4_REFERENCE = 440.0f
        const val MIN_A4_REFERENCE = 415.0f
        const val MAX_A4_REFERENCE = 465.0f
    }
}

data class SingerSettings(
    val useSolfege: Boolean = false,
) {
    companion object {
        val SOLFEGE_NAMES = listOf("Do", "Re", "Mi", "Fa", "Sol", "La", "Ti")
        val SOLFEGE_BY_PITCH_CLASS = mapOf(
            0 to "Do", 2 to "Re", 4 to "Mi", 5 to "Fa",
            7 to "Sol", 9 to "La", 11 to "Ti",
        )
    }
}

data class AppSettings(
    val display: DisplaySettings = DisplaySettings(),
    val pitchMonitor: PitchMonitorSettings = PitchMonitorSettings(),
    val tuner: TunerSettings = TunerSettings(),
    val singer: SingerSettings = SingerSettings(),
    val styleMode: StyleMode = StyleMode.POP,
    val latencyCompensationMs: Int = 0,
) {
    companion object {
        const val MIN_LATENCY_MS = 0
        const val MAX_LATENCY_MS = 300
    }
}
