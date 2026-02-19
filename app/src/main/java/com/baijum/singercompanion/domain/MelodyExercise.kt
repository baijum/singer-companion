package com.baijum.singercompanion.domain

data class MelodyNote(
    val scaleDegree: Int,
    val durationBeats: Float,
)

data class MelodyExercise(
    val name: String,
    val notes: List<MelodyNote>,
    val level: Int,
)

object MelodyBank {
    val LEVEL_1 = listOf(
        MelodyExercise(
            "Steps Up",
            listOf(
                MelodyNote(1, 1f), MelodyNote(2, 1f), MelodyNote(3, 1f),
                MelodyNote(2, 1f), MelodyNote(1, 2f),
            ),
            1,
        ),
        MelodyExercise(
            "Steps Down",
            listOf(
                MelodyNote(5, 1f), MelodyNote(4, 1f), MelodyNote(3, 1f),
                MelodyNote(2, 1f), MelodyNote(1, 2f),
            ),
            1,
        ),
        MelodyExercise(
            "Up and Back",
            listOf(
                MelodyNote(1, 1f), MelodyNote(2, 1f), MelodyNote(3, 1f),
                MelodyNote(4, 1f), MelodyNote(3, 1f), MelodyNote(2, 1f),
                MelodyNote(1, 2f),
            ),
            1,
        ),
    )

    val LEVEL_2 = listOf(
        MelodyExercise(
            "Third Leap",
            listOf(
                MelodyNote(1, 1f), MelodyNote(3, 1f), MelodyNote(2, 1f),
                MelodyNote(4, 1f), MelodyNote(3, 1f), MelodyNote(1, 2f),
            ),
            2,
        ),
        MelodyExercise(
            "Arpeggio Song",
            listOf(
                MelodyNote(1, 1f), MelodyNote(3, 1f), MelodyNote(5, 1f),
                MelodyNote(3, 1f), MelodyNote(1, 2f),
            ),
            2,
        ),
    )

    val LEVEL_3 = listOf(
        MelodyExercise(
            "Fourth Leap",
            listOf(
                MelodyNote(1, 1f), MelodyNote(4, 1f), MelodyNote(3, 1f),
                MelodyNote(5, 1f), MelodyNote(4, 2f), MelodyNote(1, 2f),
            ),
            3,
        ),
        MelodyExercise(
            "Range Builder",
            listOf(
                MelodyNote(1, 1f), MelodyNote(5, 1f), MelodyNote(3, 1f),
                MelodyNote(8, 2f), MelodyNote(5, 1f), MelodyNote(1, 2f),
            ),
            3,
        ),
    )

    val ALL = LEVEL_1 + LEVEL_2 + LEVEL_3

    fun forLevel(level: Int) = ALL.filter { it.level <= level }
}
