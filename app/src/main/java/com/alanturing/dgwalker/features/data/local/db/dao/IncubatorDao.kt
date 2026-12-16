package com.alanturing.dgwalker.features.data.local.db.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import com.alanturing.dgwalker.features.data.local.db.entities.LocalIncubatorSlotEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface IncubatorDao {
    @Query("SELECT * FROM local_incubator_slots ORDER BY slotNumber ASC")
    fun observeSlots(): Flow<List<LocalIncubatorSlotEntity>>

    @Query("SELECT * FROM local_incubator_slots ORDER BY slotNumber ASC")
    suspend fun getSlotsSync(): List<LocalIncubatorSlotEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSlots(slots: List<LocalIncubatorSlotEntity>)

    @Query("DELETE FROM local_incubator_slots")
    suspend fun clearAll()
}
