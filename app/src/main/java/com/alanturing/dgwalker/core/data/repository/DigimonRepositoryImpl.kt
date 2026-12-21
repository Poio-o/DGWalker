package com.alanturing.dgwalker.core.data.repository

import com.alanturing.dgwalker.core.data.local.db.dao.DigimonDao
import com.alanturing.dgwalker.core.data.local.db.dao.PendingWalkSyncDao
import com.alanturing.dgwalker.core.data.mapper.toDomain
import com.alanturing.dgwalker.core.data.mapper.toEntity
import com.alanturing.dgwalker.core.data.remote.DigimonApiService
import com.alanturing.dgwalker.core.data.remote.dto.UpdateDigimonRequestDto
import com.alanturing.dgwalker.core.data.remote.dto.FeedRequestDto
import com.alanturing.dgwalker.core.domain.model.Digimon
import com.alanturing.dgwalker.core.domain.repository.DigimonRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DigimonRepositoryImpl @Inject constructor(
    private val digimonDao: DigimonDao,
    private val apiService: DigimonApiService,
    private val pendingWalkSyncDao: PendingWalkSyncDao
) : DigimonRepository {

    //Traer datos
    override fun getWalkingTeam(): Flow<List<Digimon>> =
        digimonDao.getWalkingTeam().map { list -> list.map { it.toDomain() } }

    override fun getDigimonById(id: String): Flow<Digimon?> =
        digimonDao.getDigimonById(id).map { it?.toDomain() }

    //Operaciones locales
    override suspend fun saveDigimon(digimon: Digimon): Long =
        digimonDao.insertDigimon(digimon.toEntity())

    override suspend fun updateNickname(id: String, nickname: String): Boolean =
        digimonDao.updateNickname(id, nickname) > 0

    override suspend fun feedDigimonRemote(digimonId: String, itemId: String): Result<Unit> =
        runCatching {
            val response = apiService.feedDigimon(digimonId, FeedRequestDto(itemId))
            check(response.isSuccessful) {
                "Error al alimentar en el servidor: ${response.code()}"
            }
            val body = response.body() ?: error("La respuesta de alimentación está vacía")
            val fedDigimon = body.data.digimon
            digimonDao.updateHunger(digimonId, fedDigimon.hunger)
            digimonDao.updateFriendship(digimonId, fedDigimon.friendship)
        }

    override suspend fun updateHunger(id: String, newHunger: Int): Boolean =
        digimonDao.updateHunger(id, newHunger.coerceIn(0, 100)) > 0

    override suspend fun updateFatigue(id: String, newFatigue: Int): Boolean =
        digimonDao.updateFatigue(id, newFatigue.coerceIn(0, 100)) > 0

    override suspend fun updateFriendship(id: String, newFriendship: Int): Boolean =
        digimonDao.updateFriendship(id, newFriendship.coerceIn(0, 100)) > 0

    override suspend fun addSteps(id: String, steps: Int): Boolean =
        digimonDao.addSteps(id, steps) > 0

    override suspend fun addExp(id: String, exp: Int): Boolean =
        digimonDao.addExp(id, exp) > 0

    override suspend fun updateLevel(id: String, level: Int): Boolean =
        digimonDao.updateLevel(id, level) > 0

    override suspend fun setWalkingDigimon(id: String): Boolean =
        digimonDao.setWalkingDigimon(id) > 0

    override suspend fun deleteDigimon(id: String): Boolean {
        val response = runCatching {
            apiService.updateDigimon(
                id = id,
                body = UpdateDigimonRequestDto(
                    isWalking = false,
                    isFarmWalking = true
                )
            )
        }.getOrNull() ?: return false

        if (!response.isSuccessful) return false
        return digimonDao.deleteDigimonById(id) > 0
    }

    //sincronizacion
    override suspend fun syncTeamFromRemote(): Result<Unit> = runCatching {
        if (pendingWalkSyncDao.countPending() > 0) return@runCatching

        val response = apiService.getDigimons()
        check(response.isSuccessful) { "Error al sincronizar digimons: ${response.code()}" }

        val apiResponse = response.body()
        val remoteList = apiResponse?.data.orEmpty()

        val localMap = digimonDao.getAllLocalDigimons().associateBy { it.digimonId }

        val walkingList = remoteList
            .filter { it.isWalking }
            .take(4)

        val entities = walkingList.mapIndexed { index, dto ->
            val remoteEntity = dto.toEntity(slot = index + 1).copy(isWalking = true)
            val localEntity = localMap[remoteEntity.digimonId]
            if (localEntity != null) {
                remoteEntity.copy(
                    stepsWalked = localEntity.stepsWalked,
                    hunger = localEntity.hunger,
                    friendship = localEntity.friendship,
                    level = localEntity.level,
                    currentExp = localEntity.currentExp
                )
            } else {
                remoteEntity
            }
        }

        digimonDao.replaceAll(entities)
    }
}
