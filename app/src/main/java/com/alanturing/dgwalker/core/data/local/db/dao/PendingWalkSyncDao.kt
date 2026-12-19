package com.alanturing.dgwalker.core.data.local.db.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import com.alanturing.dgwalker.core.data.local.db.entities.PendingWalkSyncEntity

@Dao
interface PendingWalkSyncDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: PendingWalkSyncEntity)

    @Query("SELECT * FROM pending_walk_sync ORDER BY startTime ASC")
    suspend fun getAllPending(): List<PendingWalkSyncEntity>

    @Query("SELECT COUNT(*) FROM pending_walk_sync")
    suspend fun countPending(): Int

    @Query("DELETE FROM pending_walk_sync WHERE sessionId = :sessionId")
    suspend fun deleteBySessionId(sessionId: String)
}