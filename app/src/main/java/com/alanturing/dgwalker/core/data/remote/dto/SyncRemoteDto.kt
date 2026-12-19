package com.alanturing.dgwalker.core.data.remote.dto

import com.google.gson.annotations.SerializedName

data class WalkDigimonRewardRequestDto(
    @SerializedName("digimonId") val digimonId: String,
    @SerializedName("expGained") val expGained: Int,
    @SerializedName("friendshipGained") val friendshipGained: Int
)

data class WalkDropRewardRequestDto(
    @SerializedName("itemId") val itemId: String,
    @SerializedName("quantity") val quantity: Int
)

data class WalkSyncRequestDto(
    @SerializedName("sessionId") val sessionId: String,
    @SerializedName("stepsCount") val stepsCount: Int,
    @SerializedName("startTime") val startTime: Long,
    @SerializedName("endTime") val endTime: Long,
    @SerializedName("expGained") val expGained: Int,
    @SerializedName("friendshipGained") val friendshipGained: Int,
    @SerializedName("digimonRewards") val digimonRewards: List<WalkDigimonRewardRequestDto>,
    @SerializedName("drops") val drops: List<WalkDropRewardRequestDto>
)

data class WalkSyncResponseDto(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("syncedSessionId") val syncedSessionId: String
)