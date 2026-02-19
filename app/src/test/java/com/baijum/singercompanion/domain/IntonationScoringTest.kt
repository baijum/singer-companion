package com.baijum.singercompanion.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IntonationScoringTest {

    @Test
    fun calculatePoints_perfectHit_easy_fullPoints() {
        val points = IntonationScoring.calculatePoints(0f, DifficultyLevel.EASY, 500L)
        assertEquals(10, points)
    }

    @Test
    fun calculatePoints_perfectHit_expert_fullPoints() {
        val points = IntonationScoring.calculatePoints(0f, DifficultyLevel.EXPERT, 2000L)
        assertEquals(100, points)
    }

    @Test
    fun calculatePoints_outsideThreshold_zeroPoints() {
        val points = IntonationScoring.calculatePoints(60f, DifficultyLevel.EASY, 500L)
        assertEquals(0, points)
    }

    @Test
    fun calculatePoints_halfOff_reducedPoints() {
        val points = IntonationScoring.calculatePoints(25f, DifficultyLevel.EASY, 500L)
        assertTrue(points > 0)
        assertTrue(points < 10)
    }

    @Test
    fun calculatePoints_longerHold_bonusMultiplier() {
        val base = IntonationScoring.calculatePoints(0f, DifficultyLevel.EASY, 500L)
        val bonus = IntonationScoring.calculatePoints(0f, DifficultyLevel.EASY, 1000L)
        assertTrue(bonus >= base)
    }

    @Test
    fun difficultyLevels_thresholdsDecreasing() {
        assertTrue(DifficultyLevel.EASY.centsThreshold > DifficultyLevel.MEDIUM.centsThreshold)
        assertTrue(DifficultyLevel.MEDIUM.centsThreshold > DifficultyLevel.HARD.centsThreshold)
        assertTrue(DifficultyLevel.HARD.centsThreshold > DifficultyLevel.EXPERT.centsThreshold)
    }

    @Test
    fun difficultyLevels_pointsIncreasing() {
        assertTrue(DifficultyLevel.EASY.basePoints < DifficultyLevel.MEDIUM.basePoints)
        assertTrue(DifficultyLevel.MEDIUM.basePoints < DifficultyLevel.HARD.basePoints)
        assertTrue(DifficultyLevel.HARD.basePoints < DifficultyLevel.EXPERT.basePoints)
    }
}
