package com.baijum.singercompanion.domain

data class Raga(
    val name: String,
    val arohana: List<Int>,
    val avarohana: List<Int>,
    val thaat: String,
)

object RagaDatabase {
    val YAMAN = Raga("Yaman", listOf(0, 2, 4, 6, 7, 9, 11), listOf(11, 9, 7, 6, 4, 2, 0), "Kalyan")
    val BHAIRAV = Raga("Bhairav", listOf(0, 1, 4, 5, 7, 8, 11), listOf(11, 8, 7, 5, 4, 1, 0), "Bhairav")
    val KAFI = Raga("Kafi", listOf(0, 2, 3, 5, 7, 9, 10), listOf(10, 9, 7, 5, 3, 2, 0), "Kafi")
    val BHIMPALASI = Raga("Bhimpalasi", listOf(0, 3, 5, 7, 10), listOf(10, 9, 7, 5, 3, 2, 0), "Kafi")
    val BILAWAL = Raga("Bilawal", listOf(0, 2, 4, 5, 7, 9, 11), listOf(11, 9, 7, 5, 4, 2, 0), "Bilawal")
    val ASAVARI = Raga("Asavari", listOf(0, 2, 3, 5, 7, 8, 10), listOf(10, 8, 7, 5, 3, 2, 0), "Asavari")
    val TODI = Raga("Todi", listOf(0, 1, 3, 6, 7, 8, 11), listOf(11, 8, 7, 6, 3, 1, 0), "Todi")
    val MARWA = Raga("Marwa", listOf(0, 1, 4, 6, 7, 9, 11), listOf(11, 9, 7, 6, 4, 1), "Marwa")
    val PURVI = Raga("Purvi", listOf(0, 1, 4, 6, 7, 8, 11), listOf(11, 8, 7, 6, 4, 1, 0), "Purvi")
    val BHAIRAVI = Raga("Bhairavi", listOf(0, 1, 3, 5, 7, 8, 10), listOf(10, 8, 7, 5, 3, 1, 0), "Bhairavi")

    val ALL = listOf(YAMAN, BHAIRAV, KAFI, BHIMPALASI, BILAWAL, ASAVARI, TODI, MARWA, PURVI, BHAIRAVI)
}
