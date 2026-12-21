package com.alanturing.dgwalker.core.data.repository

import com.alanturing.dgwalker.core.data.remote.FriendApiService
import com.alanturing.dgwalker.core.data.remote.dto.FriendProfileRemoteDto
import com.alanturing.dgwalker.core.data.remote.dto.FriendRequestRemoteDto
import com.alanturing.dgwalker.core.data.remote.dto.SendFriendRequestBodyDto
import com.alanturing.dgwalker.core.data.remote.dto.TrainerSearchRemoteDto
import com.alanturing.dgwalker.core.domain.model.FavoriteDigimonItem
import com.alanturing.dgwalker.core.domain.model.Friend
import com.alanturing.dgwalker.core.domain.model.FriendRequest
import com.alanturing.dgwalker.core.domain.repository.FriendRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FriendRepositoryImpl @Inject constructor(
    private val apiService: FriendApiService
) : FriendRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val friendsFlow = MutableStateFlow<List<Friend>>(emptyList())
    private val requestsFlow = MutableStateFlow<List<FriendRequest>>(emptyList())

    override fun getFriends(): Flow<List<Friend>> {
        scope.launch { refreshFriends() }
        return friendsFlow.asStateFlow()
    }

    override fun getPendingRequests(): Flow<List<FriendRequest>> {
        scope.launch { refreshPendingRequests() }
        return requestsFlow.asStateFlow()
    }

    override fun getFriendById(uid: String): Flow<Friend?> {
        if (friendsFlow.value.isEmpty()) {
            scope.launch { refreshFriends() }
        }
        return friendsFlow.map { list -> list.find { it.uid == uid } }
    }

    override suspend fun searchTrainers(query: String): List<Friend> {
        val trimmed = query.trim()
        if (trimmed.length < 2) return emptyList()

        val response = apiService.searchTrainers(trimmed)
        check(response.isSuccessful) { "Error al buscar entrenadores (${response.code()})" }

        return response.body()?.data.orEmpty().map { it.toDomain() }
    }

    override suspend fun sendFriendRequest(uid: String) {
        val response = apiService.sendFriendRequest(SendFriendRequestBodyDto(targetUserId = uid))
        if (!response.isSuccessful) {
            val errorBody = response.errorBody()?.string() ?: ""
            if (response.code() == 400 || errorBody.contains("already", ignoreCase = true) || errorBody.contains("enviada", ignoreCase = true)) {
                return
            }
            check(response.isSuccessful) { "Error al enviar solicitud (${response.code()})" }
        }
    }

    override suspend fun acceptRequest(requestId: String) {
        val response = apiService.acceptRequest(requestId)
        check(response.isSuccessful) { "Error al aceptar solicitud (${response.code()})" }
        refreshPendingRequests()
        refreshFriends()
    }

    override suspend fun rejectRequest(requestId: String) {
        val response = apiService.rejectRequest(requestId)
        check(response.isSuccessful) { "Error al rechazar solicitud (${response.code()})" }
        refreshFriends()
    }

    override suspend fun removeFriend(uid: String) {
        val response = apiService.removeFriend(uid)
        check(response.isSuccessful) { "Error al eliminar amigo (${response.code()})" }
        refreshFriends()
    }

    private suspend fun refreshFriends() {
        runCatching {
            val response = apiService.getMyFriends()
            if (response.isSuccessful) {
                friendsFlow.value = response.body()?.data.orEmpty().map { it.toDomain() }
            }
        }
    }

    private suspend fun refreshPendingRequests() {
        runCatching {
            val response = apiService.getPendingRequests()
            if (response.isSuccessful) {
                requestsFlow.value = response.body()?.data?.incoming.orEmpty().map { it.toDomain() }
            }
        }
    }
}

private fun FriendProfileRemoteDto.toDomain(): Friend = Friend(
    uid = uid,
    username = username,
    level = level,
    bio = bio,
    isOnline = true,
    favoriteDigimonName = favoriteDigimonName,
    teamSprites = teamSprites,
    favoriteDigimons = favoriteDigimons.map {
        FavoriteDigimonItem(
            id = it.id,
            nickname = it.nickname,
            level = it.level,
            spriteUrl = it.spriteUrl
        )
    }
)

private fun FriendRequestRemoteDto.toDomain(): FriendRequest = FriendRequest(
    requestId = requestId,
    fromUid = fromUid,
    username = username,
    level = level
)

private fun TrainerSearchRemoteDto.toDomain(): Friend = Friend(
    uid = uid,
    username = username,
    level = level,
    bio = bio,
    isOnline = true,
    teamSprites = teamSprites
)
