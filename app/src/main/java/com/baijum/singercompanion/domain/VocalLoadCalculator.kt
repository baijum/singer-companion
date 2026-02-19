package com.baijum.singercompanion.domain

enum class VocalLoadZone(val label: String) {
    SAFE("Safe"), MODERATE("Moderate"), HEAVY("Heavy"), OVERLOAD("Overload")
}

object VocalLoadCalculator {

    fun zone(totalMinutesToday: Int): VocalLoadZone = when {
        totalMinutesToday < 45 -> VocalLoadZone.SAFE
        totalMinutesToday < 90 -> VocalLoadZone.MODERATE
        totalMinutesToday < 120 -> VocalLoadZone.HEAVY
        else -> VocalLoadZone.OVERLOAD
    }

    fun progress(totalMinutesToday: Int): Float =
        (totalMinutesToday / 120f).coerceIn(0f, 1f)

    fun shouldRemindHydration(lastReminderMs: Long, nowMs: Long): Boolean =
        (nowMs - lastReminderMs) > 20 * 60 * 1000L
}
