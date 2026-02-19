package com.baijum.singercompanion.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RagaTest {

    @Test
    fun ragaDatabase_has10Ragas() {
        assertEquals(10, RagaDatabase.ALL.size)
    }

    @Test
    fun allRagas_haveNames() {
        for (raga in RagaDatabase.ALL) {
            assertTrue("Raga should have a name", raga.name.isNotEmpty())
        }
    }

    @Test
    fun allRagas_arohanaStartsAtSa() {
        for (raga in RagaDatabase.ALL) {
            assertEquals("${raga.name} arohana should start at Sa (0)", 0, raga.arohana.first())
        }
    }

    @Test
    fun mostRagas_avarohanaEndsAtSa() {
        val exceptions = setOf("Marwa")
        for (raga in RagaDatabase.ALL) {
            if (raga.name in exceptions) continue
            assertEquals("${raga.name} avarohana should end at Sa (0)", 0, raga.avarohana.last())
        }
    }

    @Test
    fun allRagas_arohanaAscending() {
        for (raga in RagaDatabase.ALL) {
            val arohana = raga.arohana
            for (i in 1 until arohana.size) {
                assertTrue(
                    "${raga.name} arohana should be ascending at index $i",
                    arohana[i] > arohana[i - 1],
                )
            }
        }
    }

    @Test
    fun allRagas_avarohanaDescending() {
        for (raga in RagaDatabase.ALL) {
            val avarohana = raga.avarohana
            for (i in 1 until avarohana.size) {
                assertTrue(
                    "${raga.name} avarohana should be descending at index $i",
                    avarohana[i] < avarohana[i - 1],
                )
            }
        }
    }

    @Test
    fun yaman_usesSharpMa() {
        assertTrue(RagaDatabase.YAMAN.arohana.contains(6))
    }

    @Test
    fun bhairav_usesKomalReAndDha() {
        assertTrue(RagaDatabase.BHAIRAV.arohana.contains(1))
        assertTrue(RagaDatabase.BHAIRAV.arohana.contains(8))
    }
}
