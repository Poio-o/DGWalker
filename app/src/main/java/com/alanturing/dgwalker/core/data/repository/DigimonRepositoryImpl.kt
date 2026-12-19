package com.alanturing.dgwalker.core.data.repository

import com.alanturing.dgwalker.core.data.local.db.dao.DigimonDao
import com.alanturing.dgwalker.core.data.local.db.dao.PendingWalkSyncDao
import com.alanturing.dgwalker.core.data.mapper.toDomain
import com.alanturing.dgwalker.core.data.mapper.toEntity
import com.alanturing.dgwalker.core.data.remote.DigimonApiService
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

    override suspend fun deleteDigimon(id: String): Boolean =
        digimonDao.deleteDigimonById(id) > 0

    //sincronizacion
    override suspend fun syncTeamFromRemote(): Result<Unit> = runCatching {
        val response = apiService.getDigimons()
        check(response.isSuccessful) { "Error al sincronizar digimons: ${response.code()}" }

        val apiResponse = response.body()
        val remoteList = apiResponse?.data.orEmpty()

        val localTeam = digimonDao.getAllLocalDigimons()
        val localMap = localTeam.associateBy { it.digimonId }
        val hasPendingWalks = pendingWalkSyncDao.countPending() > 0

        val walkingList = remoteList.filter { dto ->
            val dtoId = dto.id.ifBlank { dto.digimonId ?: "" }
            dto.isWalking || localMap.containsKey(dtoId)
        }.take(4)

        val mergedEntities = walkingList
            .mapIndexed { index, dto ->
                val remoteEntity = dto.toEntity(slot = index + 1).copy(isWalking = true)
                val localEntity = localMap[remoteEntity.digimonId]
                if (localEntity != null) {
                    remoteEntity.copy(
                        nickname = localEntity.nickname.ifBlank { remoteEntity.nickname },
                        level = if (hasPendingWalks) maxOf(localEntity.level, remoteEntity.level) else remoteEntity.level,
                        currentExp = if (hasPendingWalks) maxOf(localEntity.currentExp, remoteEntity.currentExp) else remoteEntity.currentExp,
                        hunger = remoteEntity.hunger,
                        friendship = if (hasPendingWalks) maxOf(localEntity.friendship, remoteEntity.friendship) else remoteEntity.friendship,
                        fatigue = remoteEntity.fatigue,
                        stepsWalked = localEntity.stepsWalked,
                        slotNumber = index + 1,
                        isWalking = true
                    )
                } else {
                    remoteEntity
                }
            }

        val remoteWalkingIds = mergedEntities.map { it.digimonId }.toSet()
        for (localEntity in localTeam) {
            if (localEntity.digimonId !in remoteWalkingIds) {
                digimonDao.deleteDigimonById(localEntity.digimonId)
            }
        }

        if (mergedEntities.isNotEmpty()) {
            digimonDao.insertTeam(mergedEntities)
        } else {
            digimonDao.clearTeam()
        }
    }
}
