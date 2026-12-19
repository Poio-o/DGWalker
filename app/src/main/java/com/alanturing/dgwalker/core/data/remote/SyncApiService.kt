package com.alanturing.dgwalker.core.data.remote

import com.alanturing.dgwalker.core.data.remote.dto.WalkSyncRequestDto
import com.alanturing.dgwalker.core.data.remote.dto.WalkSyncResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface SyncApiService {
    @POST("sync/walker")
    suspend fun syncWalker(@Body body: WalkSyncRequestDto): Response<WalkSyncResponseDto>
}