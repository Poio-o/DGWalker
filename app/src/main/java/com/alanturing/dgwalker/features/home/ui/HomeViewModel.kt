package com.alanturing.dgwalker.features.home.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alanturing.dgwalker.core.audio.SoundManager
import com.alanturing.dgwalker.core.service.StepRewardProcessor
import com.alanturing.dgwalker.core.data.local.TokenManager
import com.alanturing.dgwalker.core.domain.model.Digimon
import com.alanturing.dgwalker.core.domain.model.InventoryItem
import com.alanturing.dgwalker.core.domain.repository.DigimonRepository
import com.alanturing.dgwalker.core.domain.repository.InventoryRepository
import com.alanturing.dgwalker.core.domain.repository.SyncRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val isLoading: Boolean = true,
    val team: List<Digimon> = emptyList(),
    val inventory: List<InventoryItem> = emptyList(),
    val userSteps: Int = 0,
    val userMessage: String? = null,
    val error: String? = null,
    val pendingRewardSummary: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val digimonRepository: DigimonRepository,
    private val inventoryRepository: InventoryRepository,
    private val tokenManager: TokenManager? = null,
    private val stepRewardProcessor: StepRewardProcessor? = null,
    private val soundManager: SoundManager? = null,
    private val syncRepository: SyncRepository? = null
) : ViewModel() {

    private val _userMessage = MutableStateFlow<String?>(null)
    private val _error = MutableStateFlow<String?>(null)

    init {
        syncFromRemote()
        viewModelScope.launch {
            val result = stepRewardProcessor?.invoke()
            if (result?.hasRewards == true) {
                soundManager?.playSfx(SoundManager.SfxType.REWARD)
            }
        }
        viewModelScope.launch {
            tokenManager?.userStepsFlow?.collect { _ ->
                val result = stepRewardProcessor?.invoke()
                if (result?.hasRewards == true) {
                    soundManager?.playSfx(SoundManager.SfxType.REWARD)
                }
            }
        }
    }

    private val dataFlow = combine(
        digimonRepository.getWalkingTeam(),
        inventoryRepository.getAllAvailableItems(),
        tokenManager?.userStepsFlow ?: MutableStateFlow(0)
    ) { team, inventory, steps ->
        Triple(team, inventory, steps)
    }

    val uiState: StateFlow<HomeUiState> = combine(
        dataFlow,
        _userMessage,
        _error,
        tokenManager?.pendingRewardSummaryFlow ?: MutableStateFlow(null)
    ) { (team, inventory, steps), message, error, rewardSummary ->
        HomeUiState(
            isLoading = false,
            team = team,
            inventory = inventory,
            userSteps = steps,
            userMessage = message,
            error = error,
            pendingRewardSummary = rewardSummary
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState(isLoading = true)
    )

    fun feedDigimon(digimonId: String, item: InventoryItem) {
        viewModelScope.launch {
            val currentTeam = uiState.value.team
            val targetDigimon = currentTeam.find { it.id == digimonId } ?: return@launch

            digimonRepository.feedDigimonRemote(digimonId, item.id)
                .onSuccess {
                    digimonRepository.syncTeamFromRemote()
                        .onFailure { error ->
                            _error.value = error.message ?: "No se pudo actualizar el equipo"
                        }
                    inventoryRepository.syncInventoryFromRemote()
                        .onFailure { error ->
                            _error.value = error.message ?: "No se pudo actualizar el inventario"
                        }
                    _userMessage.value = "¡Has alimentado a ${targetDigimon.nickname} con ${item.name}!"
                }
                .onFailure { error ->
                    _error.value = error.message ?: "No se pudo alimentar al Digimon"
            }
        }
    }

    fun updateNickname(digimonId: String, newNickname: String) {
        if (newNickname.isBlank()) {
            _error.value = "El apodo no puede estar vacío"
            return
        }
        viewModelScope.launch {
            val success = digimonRepository.updateNickname(digimonId, newNickname.trim())
            if (success) {
                _userMessage.value = "Apodo actualizado correctamente"
            } else {
                _error.value = "Error al actualizar el apodo"
            }
        }
    }

    fun setWalkingDigimon(digimonId: String) {
        viewModelScope.launch {
            val success = digimonRepository.setWalkingDigimon(digimonId)
            val target = uiState.value.team.find { it.id == digimonId }
            if (success) {
                _userMessage.value = "${target?.nickname ?: "Digimon"} es ahora tu compañero activo"
            } else {
                _error.value = "Error al activar el Digimon"
            }
        }
    }

    fun deleteDigimon(digimonId: String) {
        viewModelScope.launch {
            val target = uiState.value.team.find { it.id == digimonId }
            val success = digimonRepository.deleteDigimon(digimonId)
            if (success) {
                _userMessage.value = "${target?.nickname ?: "Digimon"} devuelto al PC"
            } else {
                _error.value = "Error al devolver el digimon al PC"
            }
        }
    }

    fun syncFromRemote() {
        viewModelScope.launch {
            runCatching {
                syncRepository?.pushPendingWalks()
                digimonRepository.syncTeamFromRemote()
                inventoryRepository.syncInventoryFromRemote()
            }
        }
    }

    fun dismissRewardSummary() {
        viewModelScope.launch {
            tokenManager?.clearPendingRewardSummary()
        }
    }

    fun clearUserMessage() {
        _userMessage.value = null
    }

    fun clearError() {
        _error.value = null
    }
}