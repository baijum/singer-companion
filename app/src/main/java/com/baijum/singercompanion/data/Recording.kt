package com.baijum.singercompanion.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recordings")
data class Recording(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestampMs: Long,
    val durationSeconds: Int,
    val audioFilePath: String,
    val pitchDataFilePath: String,
    val accuracyPercent: Float? = null,
    val label: String? = null,
)
