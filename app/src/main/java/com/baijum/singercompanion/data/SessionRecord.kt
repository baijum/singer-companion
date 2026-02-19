package com.baijum.singercompanion.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "session_records")
data class SessionRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestampMs: Long,
    val durationSeconds: Int,
    val accuracyPercent: Float,
    val avgCentsOffset: Float,
    val stabilityScore: Float,
    val lowestNote: String,
    val highestNote: String,
    val rangeSemitones: Int,
    val exerciseType: String? = null,
)
