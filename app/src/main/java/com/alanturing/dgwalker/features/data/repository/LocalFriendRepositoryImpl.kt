package com.alanturing.dgwalker.features.data.repository

import com.alanturing.dgwalker.features.domain.model.FavoriteDigimonItem
import com.alanturing.dgwalker.features.domain.model.Friend
import com.alanturing.dgwalker.features.domain.model.FriendRequest
import com.alanturing.dgwalker.features.domain.repository.FriendRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalFriendRepositoryImpl @Inject constructor() : FriendRepository {

    private val friendsFlow = MutableStateFlow(
        listOf(
            Friend(
                uid = "100234",
                username = "Squirvithan",
                level = 42,
                bio = "Entrenando a BeelStarmon y explorando el Digimundo.",
                isOnline = true,
                favoriteDigimonName = "BeelStarmon",
                avatarUrl = "",
                teamSprites = listOf(
                    "https://res.cloudinary.com/mjznyz3n/image/upload/v1740000000/beelstarmon.png",
                    "https://res.cloudinary.com/mjznyz3n/image/upload/v1740000000/agumon.png"
                ),
                favoriteDigimons = listOf(
                    FavoriteDigimonItem("1", "BeelStarmon", 42, "https://res.cloudinary.com/mjznyz3n/image/upload/v1740000000/beelstarmon.png"),
                    FavoriteDigimonItem("2", "Agumon", 25, "https://res.cloudinary.com/mjznyz3n/image/upload/v1740000000/agumon.png")
                ),
                todaySteps = 8450
            ),
            Friend(
                uid = "100512",
                username = "TaiKamiya",
                level = 67,
                bio = "Paseando por el Mundo Digital con el Emblema del Valor.",
                isOnline = false,
                favoriteDigimonName = "Agumon",
                avatarUrl = "",
                teamSprites = listOf(
                    "https://res.cloudinary.com/mjznyz3n/image/upload/v1740000000/agumon.png",
                    "https://res.cloudinary.com/mjznyz3n/image/upload/v1740000000/greymon.png",
                    "https://res.cloudinary.com/mjznyz3n/image/upload/v1740000000/metalgreymon.png",
                    "https://res.cloudinary.com/mjznyz3n/image/upload/v1740000000/wargreymon.png"
                ),
                favoriteDigimons = listOf(
                    FavoriteDigimonItem("1", "WarGreymon", 67, "https://res.cloudinary.com/mjznyz3n/image/upload/v1740000000/wargreymon.png"),
                    FavoriteDigimonItem("2", "MetalGreymon", 50, "https://res.cloudinary.com/mjznyz3n/image/upload/v1740000000/metalgreymon.png"),
                    FavoriteDigimonItem("3", "Greymon", 35, "https://res.cloudinary.com/mjznyz3n/image/upload/v1740000000/greymon.png")
                ),
                todaySteps = 12300
            )
        )
    )

    private val requestsFlow = MutableStateFlow(
        listOf(
            FriendRequest(
                requestId = "req_1",
                fromUid = "200889",
                username = "MimiTachikawa",
                level = 35
            )
        )
    )

    private val directory = listOf(
        Friend(
            uid = "300111",
            username = "MattIshida",
            level = 58,
            bio = "Buscando un Gabumon con el Emblema de la Amistad.",
            isOnline = true,
            favoriteDigimonName = "Gabumon",
            todaySteps = 9100
        ),
        Friend(
            uid = "300222",
            username = "KariKamiya",
            level = 51,
            bio = "Siempre junto a Gatomon.",
            isOnline = true,
            favoriteDigimonName = "Gatomon",
            todaySteps = 7300
        )
    )

    override fun getFriends(): Flow<List<Friend>> = friendsFlow.asStateFlow()

    override fun getPendingRequests(): Flow<List<FriendRequest>> = requestsFlow.asStateFlow()

    override fun getFriendById(uid: String): Flow<Friend?> =
        friendsFlow.map { list -> list.find { it.uid == uid } }

    override suspend fun searchTrainers(query: String): List<Friend> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return emptyList()
        val currentIds = friendsFlow.value.map { it.uid }.toSet()
        return directory.filter {
            it.uid !in currentIds && (it.username.lowercase().contains(q) || it.uid.contains(q))
        }
    }

    override suspend fun sendFriendRequest(uid: String) {
    }

    override suspend fun acceptRequest(requestId: String) {
        val req = requestsFlow.value.find { it.requestId == requestId } ?: return
        requestsFlow.update { list -> list.filterNot { it.requestId == requestId } }
        friendsFlow.update { list ->
            list + Friend(
                uid = req.fromUid,
                username = req.username,
                level = req.level,
                bio = "¡Recientemente añadidos como amigos!",
                isOnline = true,
                favoriteDigimonName = "Koromon"
            )
        }
    }

    override suspend fun rejectRequest(requestId: String) {
        requestsFlow.update { list -> list.filterNot { it.requestId == requestId } }
    }

    override suspend fun removeFriend(uid: String) {
        friendsFlow.update { list -> list.filterNot { it.uid == uid } }
    }
}