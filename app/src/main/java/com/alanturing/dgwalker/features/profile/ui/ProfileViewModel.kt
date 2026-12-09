package com.alanturing.dgwalker.features.profile.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alanturing.dgwalker.features.data.local.TokenManager
import com.alanturing.dgwalker.features.domain.model.FavoriteDigimonItem
import com.alanturing.dgwalker.features.domain.repository.AuthService
import com.alanturing.dgwalker.features.domain.repository.DigimonRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val isLoading: Boolean = true,
    val uid: String = "",
    val username: String = "",
    val bio: String = "",
    val avatarUrl: String = "",
    val todaySteps: Int = 0,
    val trainerLevel: Int = 1,
    val teamSprites: List<String> = emptyList(),
    val favoriteDigimons: List<FavoriteDigimonItem> = emptyList(),
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val tokenManager: TokenManager,
    private val authService: AuthService,
    digimonRepository: DigimonRepository
) : ViewModel() {

    init {
        viewModelScope.launch {
            runCatching { authService.getProfile() }
        }
    }

    val uiState: StateFlow<ProfileUiState> = combine(
        tokenManager.getUser(),
        tokenManager.userBioFlow,
        tokenManager.userAvatarFlow,
        tokenManager.userStepsFlow,
        digimonRepository.getWalkingTeam()
    ) { user, bio, avatar, steps, team ->
        val userBio = user?.bio?.takeIf { it.isNotBlank() } ?: bio
        val avgLevel = if (team.isNotEmpty()) team.sumOf { it.level } / team.size else 1
        ProfileUiState(
            isLoading = false,
            uid = user?.id ?: "676767696969",
            username = user?.username?.ifEmpty { "Entrenador" } ?: "Lein",
            bio = userBio,
            avatarUrl = avatar,
            todaySteps = steps,
            trainerLevel = maxOf(1, avgLevel),
            teamSprites = team.take(4).map { it.spriteUrl },
            favoriteDigimons = team
                .sortedByDescending { it.level }
                .take(3)
                .map {
                    FavoriteDigimonItem(
                        id = it.id,
                        nickname = it.nickname.ifBlank { it.speciesName },
                        level = it.level,
                        spriteUrl = it.spriteUrl
                    )
                }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ProfileUiState(isLoading = true)
    )

    fun updateBio(newBio: String) {
        viewModelScope.launch { tokenManager.saveUserBio(newBio.trim()) }
    }

    fun updateAvatar(newAvatarUrl: String) {
        viewModelScope.launch { tokenManager.saveUserAvatar(newAvatarUrl.trim()) }
    }
}