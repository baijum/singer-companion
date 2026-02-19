package com.baijum.singercompanion.domain

enum class BreathingPhase { INHALE, HOLD_IN, EXHALE, HOLD_OUT }

data class BreathingExercise(
    val name: String,
    val inhaleSeconds: Int,
    val holdInSeconds: Int,
    val exhaleSeconds: Int,
    val holdOutSeconds: Int,
    val cycles: Int,
) {
    val phases: List<Pair<BreathingPhase, Int>> get() = buildList {
        if (inhaleSeconds > 0) add(BreathingPhase.INHALE to inhaleSeconds)
        if (holdInSeconds > 0) add(BreathingPhase.HOLD_IN to holdInSeconds)
        if (exhaleSeconds > 0) add(BreathingPhase.EXHALE to exhaleSeconds)
        if (holdOutSeconds > 0) add(BreathingPhase.HOLD_OUT to holdOutSeconds)
    }
    val cycleDurationSeconds: Int get() = inhaleSeconds + holdInSeconds + exhaleSeconds + holdOutSeconds
}

object BreathingPresets {
    val BASIC_RELAXATION = BreathingExercise("Basic Relaxation", 4, 4, 6, 0, 8)
    val BOX_BREATHING = BreathingExercise("Box Breathing", 4, 4, 4, 4, 8)
    val DIAPHRAGMATIC = BreathingExercise("Diaphragmatic Focus", 4, 0, 8, 0, 10)
    val STACCATO = BreathingExercise("Staccato Breath", 2, 0, 2, 0, 12)
    val SUSTAINED_EXHALE = BreathingExercise("Sustained Exhale", 4, 2, 12, 0, 6)
    val STRAW_BREATHING = BreathingExercise("Straw Breathing", 4, 0, 4, 0, 10)
    val RELAXATION_478 = BreathingExercise("4-7-8 Relaxation", 4, 7, 8, 0, 4)

    val ALL = listOf(
        BASIC_RELAXATION,
        BOX_BREATHING,
        DIAPHRAGMATIC,
        STACCATO,
        SUSTAINED_EXHALE,
        STRAW_BREATHING,
        RELAXATION_478,
    )
}
