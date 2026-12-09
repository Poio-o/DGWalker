package com.alanturing.dgwalker.features.domain.model

data class FavoriteDigimonItem(
    val id: String,
    val nickname: String,
    val level: Int,
    val spriteUrl: String
)

data class Friend(
    val uid: String,
    val username: String,
    val level: Int,
    val bio: String,
    val isOnline: Boolean = true,
    val favoriteDigimonName: String = "",
    val avatarUrl: String = "",
    val teamSprites: List<String> = emptyList(),
    val favoriteDigimons: List<FavoriteDigimonItem> = emptyList(),
    val todaySteps: Int = 0
)

data class FriendRequest(
    val requestId: String,
    val fromUid: String,
    val username: String,
    val level: Int
)
