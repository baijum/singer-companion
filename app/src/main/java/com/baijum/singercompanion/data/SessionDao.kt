package com.baijum.singercompanion.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface SessionDao {
    @Insert
    suspend fun insert(session: SessionRecord): Long

    @Query("SELECT * FROM session_records ORDER BY timestampMs DESC")
    suspend fun getAll(): List<SessionRecord>

    @Query("SELECT * FROM session_records WHERE timestampMs >= :sinceMs ORDER BY timestampMs DESC")
    suspend fun getSince(sinceMs: Long): List<SessionRecord>

    @Query("SELECT * FROM session_records ORDER BY timestampMs DESC LIMIT 1")
    suspend fun getLatest(): SessionRecord?

    @Query("SELECT COUNT(*) FROM session_records")
    suspend fun count(): Int

    @Query("DELETE FROM session_records WHERE id IN (SELECT id FROM session_records ORDER BY timestampMs ASC LIMIT :count)")
    suspend fun deleteOldest(count: Int)
}
