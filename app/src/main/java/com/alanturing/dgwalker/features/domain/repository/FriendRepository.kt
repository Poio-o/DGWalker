package com.alanturing.dgwalker.features.domain.repository

import com.alanturing.dgwalker.features.domain.model.Friend
import com.alanturing.dgwalker.features.domain.model.FriendRequest
import kotlinx.coroutines.flow.Flow

interface FriendRepository {
    fun getFriends(): Flow<List<Friend>>
    fun getPendingRequests(): Flow<List<FriendRequest>>
    fun getFriendById(uid: String): Flow<Friend?>
    suspend fun searchTrainers(query: String): List<Friend>
    suspend fun sendFriendRequest(uid: String)
    suspend fun acceptRequest(requestId: String)
    suspend fun rejectRequest(requestId: String)
    suspend fun removeFriend(uid: String)
}