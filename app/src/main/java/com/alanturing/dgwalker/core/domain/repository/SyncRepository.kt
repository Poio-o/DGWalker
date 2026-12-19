package com.alanturing.dgwalker.core.domain.repository

import com.alanturing.dgwalker.core.domain.model.WalkRewardResult

interface SyncRepository {
    suspend fun enqueueWalkRewards(result: WalkRewardResult, startTime: Long, endTime: Long)
    suspend fun pushPendingWalks(): Result<Unit>
    suspend fun hasPendingWalks(): Boolean
}