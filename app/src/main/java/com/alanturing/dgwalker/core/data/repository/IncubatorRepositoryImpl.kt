package com.alanturing.dgwalker.core.data.repository

import com.alanturing.dgwalker.core.data.local.db.dao.DigimonDao
import com.alanturing.dgwalker.core.data.local.db.dao.IncubatorDao
import com.alanturing.dgwalker.core.data.local.db.entities.LocalIncubatorSlotEntity
import com.alanturing.dgwalker.core.data.mapper.toDomain
import com.alanturing.dgwalker.core.data.mapper.toEntity
import com.alanturing.dgwalker.core.data.remote.DigimonApiService
import com.alanturing.dgwalker.core.data.remote.IncubatorApiService
import com.alanturing.dgwalker.core.data.remote.dto.ContributeStepsRequestDto
import com.alanturing.dgwalker.core.data.remote.dto.HatchEggRequestDto
import com.alanturing.dgwalker.core.data.remote.dto.PlaceEggRequestDto
import com.alanturing.dgwalker.core.data.remote.dto.UpdateDigimonRequestDto
import com.alanturing.dgwalker.core.domain.model.Digimon
import com.alanturing.dgwalker.core.domain.repository.IncubatorRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class IncubatorRepositoryImpl @Inject constructor(
    private val incubatorDao: IncubatorDao,
    private val incubatorApiService: IncubatorApiService,
    private val digimonApiService: DigimonApiService,
    private val digimonDao: DigimonDao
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
        val reductionMs = steps * 1000L
        val currentTime = System.currentTimeMillis()

        val updatedSlots = slots.map { slot ->
            if (!slot.eggItemId.isNullOrBlank()) {
                val newSteps = slot.stepsContributed + steps
                val newPending = slot.pendingStepsToSync + steps
                val currentHatchReady = slot.hatchReadyAtMillis
                val newHatchReady = currentHatchReady?.let { it - reductionMs }

                val calcRemaining = newHatchReady?.let { ((it - currentTime) / 1000).coerceAtLeast(0).toInt() } ?: 0
                val isTimeReady = newHatchReady != null && currentTime >= newHatchReady
                val isProgressReady = slot.totalDurationSeconds > 0 && newHatchReady != null && (newHatchReady - currentTime) <= 300_000

                if (isTimeReady || isProgressReady) {
                    nearOrReady = true
                }

                slot.copy(
                    hatchReadyAtMillis = newHatchReady,
                    remainingSeconds = calcRemaining,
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
            val hatchMillis = slotDto.hatchReadyAt?.let {
                runCatching { java.time.Instant.parse(it).toEpochMilli() }.getOrNull()
            }
            val placedMillis = slotDto.placedAt?.let {
                runCatching { java.time.Instant.parse(it).toEpochMilli() }.getOrNull()
            }
            LocalIncubatorSlotEntity(
                slotNumber = slotDto.slotNumber,
                eggItemId = slotDto.eggItemId,
                eggName = slotDto.eggName,
                eggDescription = slotDto.eggDescription,
                eggIconUrl = slotDto.eggIconUrl,
                placedAtMillis = placedMillis,
                hatchReadyAtMillis = hatchMillis,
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
        val totalPendingSteps = slots.maxOfOrNull { it.pendingStepsToSync } ?: 0
        if (totalPendingSteps >= 100) {
            val response = incubatorApiService.contributeSteps(ContributeStepsRequestDto(totalPendingSteps))
            check(response.isSuccessful) { "Error al sincronizar pasos pendientes: ${response.code()}" }
        }
        syncIncubatorState().getOrThrow()
    }

    override suspend fun placeEgg(eggItemId: String, slotNumber: Int?): Result<Unit> = runCatching {
        val slots = incubatorDao.getSlotsSync()
        val targetSlot = slotNumber?.let { num -> slots.find { it.slotNumber == num } }
            ?: slots.find { it.eggItemId.isNullOrBlank() }

        if (targetSlot != null) {
            val optimisticSlot = targetSlot.copy(
                eggItemId = eggItemId,
                eggName = "Digihuevo",
                remainingSeconds = 1800
            )
            incubatorDao.upsertSlots(slots.map { if (it.slotNumber == optimisticSlot.slotNumber) optimisticSlot else it })
        }

        val response = incubatorApiService.placeEgg(PlaceEggRequestDto(eggItemId, slotNumber))
        check(response.isSuccessful) { "Error al colocar huevo: ${response.code()}" }
        syncIncubatorState().getOrThrow()
    }

    override suspend fun contributeSteps(steps: Int): Result<Unit> = runCatching {
        val response = incubatorApiService.contributeSteps(ContributeStepsRequestDto(steps))
        check(response.isSuccessful) { "Error al dar pasos: ${response.code()}" }
        syncIncubatorState().getOrThrow()
    }

    override suspend fun hatchEgg(slotNumber: Int): Result<Digimon> = runCatching {
        val response = incubatorApiService.hatchEgg(HatchEggRequestDto(slotNumber))
        check(response.isSuccessful) { "Error al eclosionar huevo: ${response.code()}" }

        val body = response.body()?.data ?: error("Respuesta de eclosión vacía")

        syncIncubatorState().getOrThrow()

        val digimonId = body.digimon.id.ifBlank { body.digimon.digimonId ?: "" }
        check(digimonId.isNotBlank()) { "El Digimon eclosionado no tiene identificador" }

        val updateResponse = digimonApiService.updateDigimon(
            id = digimonId,
            body = UpdateDigimonRequestDto(
                isWalking = true,
                isFarmWalking = false
            )
        )
        check(updateResponse.isSuccessful) {
            "Digimon enviado a la granja, no se pudo asignar al equipo móvil (${updateResponse.code()})"
        }

        val currentTeam = digimonDao.getAllLocalDigimons()
        val nextSlot = (currentTeam.size + 1).coerceAtMost(4)
        val digimonEntity = body.digimon.toEntity(slot = nextSlot).copy(isWalking = true)

        digimonDao.insertDigimon(digimonEntity)

        digimonEntity.toDomain()
    }
}
