package com.alanturing.dgwalker.features.data.repository

import com.alanturing.dgwalker.features.data.local.db.dao.IncubatorDao
import com.alanturing.dgwalker.features.data.local.db.entities.LocalIncubatorSlotEntity
import com.alanturing.dgwalker.features.data.remote.IncubatorApiService
import com.alanturing.dgwalker.features.data.remote.dto.ContributeStepsRequestDto
import com.alanturing.dgwalker.features.data.remote.dto.HatchEggRequestDto
import com.alanturing.dgwalker.features.data.remote.dto.PlaceEggRequestDto
import com.alanturing.dgwalker.features.domain.repository.IncubatorRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class IncubatorRepositoryImpl @Inject constructor(
    private val incubatorDao: IncubatorDao,
    private val incubatorApiService: IncubatorApiService
) : IncubatorRepository {

    override fun observeSlots(): Flow<List<LocalIncubatorSlotEntity>> =
        incubatorDao.observeSlots()

    override suspend fun getSlotsSync(): List<LocalIncubatorSlotEntity> =
        incubatorDao.getSlotsSync()

    override suspend fun applyWalkSteps(steps: Int): Boolean {
        if (steps <= 0) return false
        val slots = incubatorDao.getSlotsSync()
        if (slots.isEmpty()) return false

        var nearOrReady = false
        val updatedSlots = slots.map { slot ->
            if (!slot.eggItemId.isNullOrBlank()) {
                val newSteps = slot.stepsContributed + steps
                val newPending = slot.pendingStepsToSync + steps
                val currentTime = System.currentTimeMillis()
                val isTimeReady = slot.hatchReadyAtMillis != null && currentTime >= slot.hatchReadyAtMillis
                val isProgressReady = slot.totalDurationSeconds > 0 && (slot.hatchReadyAtMillis != null && (slot.hatchReadyAtMillis - currentTime) <= 300_000)

                if (isTimeReady || isProgressReady) {
                    nearOrReady = true
                }

                slot.copy(
                    stepsContributed = newSteps,
                    pendingStepsToSync = newPending
                )
            } else {
                slot
            }
        }

        incubatorDao.upsertSlots(updatedSlots)
        return nearOrReady
    }

    override suspend fun syncIncubatorState(): Result<Unit> = runCatching {
        val response = incubatorApiService.getIncubatorState()
        check(response.isSuccessful) { "Error al sincronizar incubadora: ${response.code()}" }

        val body = response.body()?.data ?: return@runCatching
        val entities = body.slots.map { slotDto ->
            LocalIncubatorSlotEntity(
                slotNumber = slotDto.slotNumber,
                eggItemId = slotDto.eggItemId,
                eggName = slotDto.eggName,
                eggDescription = slotDto.eggDescription,
                eggIconUrl = slotDto.eggIconUrl,
                placedAtMillis = null,
                hatchReadyAtMillis = null,
                stepsContributed = slotDto.stepsContributed,
                totalDurationSeconds = slotDto.totalDurationSeconds,
                remainingSeconds = slotDto.remainingSeconds,
                pendingStepsToSync = 0
            )
        }
        if (entities.isNotEmpty()) {
            incubatorDao.clearAll()
            incubatorDao.upsertSlots(entities)
        }
    }

    override suspend fun syncPendingStepsAndState(): Result<Unit> = runCatching {
        val slots = incubatorDao.getSlotsSync()
        val totalPendingSteps = slots.sumOf { it.pendingStepsToSync }
        if (totalPendingSteps > 0) {
            val response = incubatorApiService.contributeSteps(ContributeStepsRequestDto(totalPendingSteps))
            check(response.isSuccessful) { "Error al sincronizar pasos pendientes: ${response.code()}" }
        }
        syncIncubatorState().getOrThrow()
    }

    override suspend fun placeEgg(eggItemId: String, slotNumber: Int?): Result<Unit> = runCatching {
        val response = incubatorApiService.placeEgg(PlaceEggRequestDto(eggItemId, slotNumber))
        check(response.isSuccessful) { "Error al colocar huevo: ${response.code()}" }
        syncIncubatorState()
    }

    override suspend fun contributeSteps(steps: Int): Result<Unit> = runCatching {
        val response = incubatorApiService.contributeSteps(ContributeStepsRequestDto(steps))
        check(response.isSuccessful) { "Error al dar pasos: ${response.code()}" }
        syncIncubatorState()
    }

    override suspend fun hatchEgg(slotNumber: Int): Result<Unit> = runCatching {
        val response = incubatorApiService.hatchEgg(HatchEggRequestDto(slotNumber))
        check(response.isSuccessful) { "Error al eclosionar huevo: ${response.code()}" }
        syncIncubatorState()
    }
}
