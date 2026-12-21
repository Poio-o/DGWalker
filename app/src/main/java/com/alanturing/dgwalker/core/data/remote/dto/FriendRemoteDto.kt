package com.alanturing.dgwalker.core.data.remote.dto

import com.google.gson.annotations.SerializedName

data class FriendDigimonRemoteDto(
    @SerializedName("id") val id: String,
    @SerializedName("nickname") val nickname: String,
    @SerializedName("level") val level: Int,
    @SerializedName("spriteUrl") val spriteUrl: String = ""
)

data class FriendProfileRemoteDto(
    @SerializedName("uid") val uid: String,
    @SerializedName("username") val username: String,
    @SerializedName("bio") val bio: String = "",
    @SerializedName("level") val level: Int = 1,
    @SerializedName("createdAt") val createdAt: String = "",
    @SerializedName("friendshipId") val friendshipId: String = "",
    @SerializedName("favoriteDigimonName") val favoriteDigimonName: String = "",
    @SerializedName("teamSprites") val teamSprites: List<String> = emptyList(),
    @SerializedName("favoriteDigimons") val favoriteDigimons: List<FriendDigimonRemoteDto> = emptyList(),
    @SerializedName("unreadMessages") val unreadMessages: Int = 0
)

data class FriendRequestRemoteDto(
    @SerializedName("requestId") val requestId: String,
    @SerializedName("fromUid") val fromUid: String,
    @SerializedName("toUid") val toUid: String = "",
    @SerializedName("username") val username: String,
    @SerializedName("bio") val bio: String = "",
    @SerializedName("level") val level: Int = 1,
    @SerializedName("createdAt") val createdAt: String = ""
)

data class FriendRequestsListRemoteDto(
    @SerializedName("incoming") val incoming: List<FriendRequestRemoteDto> = emptyList(),
    @SerializedName("outgoing") val outgoing: List<FriendRequestRemoteDto> = emptyList()
)

data class TrainerSearchRemoteDto(
    @SerializedName("uid") val uid: String,
    @SerializedName("username") val username: String,
    @SerializedName("bio") val bio: String = "",
    @SerializedName("level") val level: Int = 1,
    @SerializedName("teamSprites") val teamSprites: List<String> = emptyList(),
    @SerializedName("friendshipStatus") val friendshipStatus: String = "NONE",
    @SerializedName("friendshipId") val friendshipId: String? = null
)

data class SendFriendRequestBodyDto(
    @SerializedName("targetUserId") val targetUserId: String
)

data class FriendshipActionRemoteDto(
    @SerializedName("id") val id: String,
    @SerializedName("requesterId") val requesterId: String,
    @SerializedName("addresseeId") val addresseeId: String,
    @SerializedName("status") val status: String
)
