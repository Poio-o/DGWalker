package com.alanturing.dgwalker.features.domain.repository

import com.alanturing.dgwalker.features.data.local.db.entities.LocalIncubatorSlotEntity
import kotlinx.coroutines.flow.Flow

interface IncubatorRepository {
    fun observeSlots(): Flow<List<LocalIncubatorSlotEntity>>
    suspend fun getSlotsSync(): List<LocalIncubatorSlotEntity>
    suspend fun applyWalkSteps(steps: Int): Boolean
    suspend fun syncIncubatorState(): Result<Unit>
    suspend fun syncPendingStepsAndState(): Result<Unit>
    suspend fun placeEgg(eggItemId: String, slotNumber: Int? = null): Result<Unit>
    suspend fun contributeSteps(steps: Int): Result<Unit>
    suspend fun hatchEgg(slotNumber: Int): Result<Unit>
}
