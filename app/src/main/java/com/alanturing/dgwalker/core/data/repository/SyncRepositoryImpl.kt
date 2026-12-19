package com.alanturing.dgwalker.core.data.repository

import com.alanturing.dgwalker.core.data.local.db.dao.PendingWalkSyncDao
import com.alanturing.dgwalker.core.data.local.db.entities.PendingWalkSyncEntity
import com.alanturing.dgwalker.core.data.remote.SyncApiService
import com.alanturing.dgwalker.core.data.remote.dto.WalkDigimonRewardRequestDto
import com.alanturing.dgwalker.core.data.remote.dto.WalkDropRewardRequestDto
import com.alanturing.dgwalker.core.data.remote.dto.WalkSyncRequestDto
import com.alanturing.dgwalker.core.domain.model.WalkRewardResult
import com.alanturing.dgwalker.core.domain.repository.SyncRepository
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncRepositoryImpl @Inject constructor(
    private val pendingWalkSyncDao: PendingWalkSyncDao,
    private val syncApiService: SyncApiService,
    private val gson: Gson
) : SyncRepository {

    override suspend fun enqueueWalkRewards(
        result: WalkRewardResult,
        startTime: Long,
        endTime: Long
    ) {
        val digimonRewards = result.digimonResults.map {
            WalkDigimonRewardRequestDto(
                digimonId = it.digimonId,
                expGained = it.expGained,
                friendshipGained = it.friendshipGained
            )
        }
        val drops = result.drops.map {
            WalkDropRewardRequestDto(
                itemId = it.item.itemId,
                quantity = it.quantity
            )
        }

        val mainReward = result.digimonResults.find { it.isMainWalker } ?: result.digimonResults.firstOrNull()

        val entity = PendingWalkSyncEntity(
            sessionId = UUID.randomUUID().toString(),
            stepsCount = result.processedSteps,
            startTime = startTime,
            endTime = maxOf(startTime, endTime),
            expGained = mainReward?.expGained ?: 0,
            friendshipGained = mainReward?.friendshipGained ?: 0,
            digimonRewardsJson = gson.toJson(digimonRewards),
            dropsJson = gson.toJson(drops)
        )
        pendingWalkSyncDao.insert(entity)
    }

    override suspend fun pushPendingWalks(): Result<Unit> = runCatching {
        val pendingList = pendingWalkSyncDao.getAllPending()
        val rewardsType = object : TypeToken<List<WalkDigimonRewardRequestDto>>() {}.type
        val dropsType = object : TypeToken<List<WalkDropRewardRequestDto>>() {}.type

        for (item in pendingList) {
            val digimonRewards: List<WalkDigimonRewardRequestDto> =
                gson.fromJson(item.digimonRewardsJson, rewardsType) ?: emptyList()
            val drops: List<WalkDropRewardRequestDto> =
                gson.fromJson(item.dropsJson, dropsType) ?: emptyList()

            val request = WalkSyncRequestDto(
                sessionId = item.sessionId,
                stepsCount = item.stepsCount,
                startTime = item.startTime,
                endTime = item.endTime,
                expGained = item.expGained,
                friendshipGained = item.friendshipGained,
                digimonRewards = digimonRewards,
                drops = drops
            )

            val response = syncApiService.syncWalker(request)
            check(response.isSuccessful) { "Error al sincronizar paseo: ${response.code()}" }
            pendingWalkSyncDao.deleteBySessionId(item.sessionId)
        }
    }

    override suspend fun hasPendingWalks(): Boolean =
        pendingWalkSyncDao.countPending() > 0
}