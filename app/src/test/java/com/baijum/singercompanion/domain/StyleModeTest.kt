package com.baijum.singercompanion.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StyleModeTest {

    @Test
    fun allStyleModes_has5() {
        assertEquals(5, StyleMode.entries.size)
    }

    @Test
    fun indianClassical_usesSargam() {
        assertEquals(
            NotationSystem.SARGAM,
            StyleModeConfig.notationSystem(StyleMode.INDIAN_CLASSICAL),
        )
    }

    @Test
    fun pop_usesLetter() {
        assertEquals(
            NotationSystem.LETTER,
            StyleModeConfig.notationSystem(StyleMode.POP),
        )
    }

    @Test
    fun classical_usesSolfege() {
        assertEquals(
            NotationSystem.SOLFEGE,
            StyleModeConfig.notationSystem(StyleMode.WESTERN_CLASSICAL),
        )
    }

    @Test
    fun pitchTolerance_popTighterThanClassical() {
        assertTrue(
            StyleModeConfig.pitchToleranceCents(StyleMode.POP)
                < StyleModeConfig.pitchToleranceCents(StyleMode.WESTERN_CLASSICAL),
        )
    }

    @Test
    fun pitchTolerance_indianClassicalWidest() {
        val indianTolerance = StyleModeConfig.pitchToleranceCents(StyleMode.INDIAN_CLASSICAL)
        for (mode in StyleMode.entries) {
            assertTrue(indianTolerance >= StyleModeConfig.pitchToleranceCents(mode))
        }
    }

    @Test
    fun sargamNames_has7() {
        assertEquals(7, StyleModeConfig.SARGAM_NAMES.size)
    }

    @Test
    fun sargamByPitchClass_startsWithSa() {
        assertEquals("Sa", StyleModeConfig.SARGAM_BY_PITCH_CLASS[0])
    }
}
