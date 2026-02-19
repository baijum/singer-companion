package com.baijum.singercompanion.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query

@Dao
interface RecordingDao {
    @Insert
    suspend fun insert(recording: Recording): Long

    @Query("SELECT * FROM recordings ORDER BY timestampMs DESC")
    suspend fun getAll(): List<Recording>

    @Delete
    suspend fun delete(recording: Recording)

    @Query("SELECT COUNT(*) FROM recordings")
    suspend fun count(): Int
}
