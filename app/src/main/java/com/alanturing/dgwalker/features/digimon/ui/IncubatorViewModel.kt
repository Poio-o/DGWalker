package com.alanturing.dgwalker.features.digimon.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alanturing.dgwalker.core.data.local.db.entities.LocalIncubatorSlotEntity
import com.alanturing.dgwalker.core.domain.model.Digimon
import com.alanturing.dgwalker.core.domain.repository.DigimonRepository
import com.alanturing.dgwalker.core.domain.repository.IncubatorRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

data class EggUiState(
    val isLoading: Boolean = true,
    val slots: List<LocalIncubatorSlotEntity> = emptyList(),
    val activeCount: Int = 0,
    val error: String? = null,
    val hatchedDigimon: Digimon? = null,
    val hatchingSlotNumber: Int? = null
)

@HiltViewModel
class IncubatorViewModel @Inject constructor(
    private val incubatorRepository: IncubatorRepository,
    private val digimonRepository: DigimonRepository
) : ViewModel() {

    private val hatchedDigimonState = MutableStateFlow<Digimon?>(null)
    private val hatchingSlotState = MutableStateFlow<Int?>(null)
    private val errorState = MutableStateFlow<String?>(null)

    private val tickerFlow = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(1000L.milliseconds)
        }
    }

    init {
        syncSlots()
    }

    val eggUiState: StateFlow<EggUiState> = combine(
        incubatorRepository.observeSlots(),
        tickerFlow,
        hatchedDigimonState,
        hatchingSlotState,
        errorState
    ) { slots, currentTime, hatchedDigimon, hatchingSlot, error ->
        val updatedSlots = slots.map { slot ->
            if (!slot.eggItemId.isNullOrBlank() && slot.hatchReadyAtMillis != null) {
                val remainingSecs = ((slot.hatchReadyAtMillis - currentTime) / 1000).coerceAtLeast(0).toInt()
                slot.copy(remainingSeconds = remainingSecs)
            } else {
                slot
            }
        }
        val activeCount = updatedSlots.count { !it.eggItemId.isNullOrBlank() }
        EggUiState(
            isLoading = false,
            slots = updatedSlots,
            activeCount = activeCount,
            error = error,
            hatchedDigimon = hatchedDigimon,
            hatchingSlotNumber = hatchingSlot
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = EggUiState(isLoading = true)
    )

    fun syncSlots() {
        viewModelScope.launch {
            runCatching {
                incubatorRepository.syncPendingStepsAndState()
            }
        }
    }

    fun hatchEgg(slotNumber: Int, onSuccess: (Digimon) -> Unit = {}) {
        viewModelScope.launch {
            val team = digimonRepository.getWalkingTeam().first()
            if (team.size >= 4) {
                errorState.value = "Tu equipo está lleno (4/4 Digimons). Para eclosionar un huevo debes tener al menos un espacio libre en tu equipo."
                return@launch
            }

            hatchingSlotState.value = slotNumber
            val result = incubatorRepository.hatchEgg(slotNumber)
            hatchingSlotState.value = null

            result.onSuccess { digimon ->
                hatchedDigimonState.value = digimon
                onSuccess(digimon)
            }.onFailure { exception ->
                val msg = exception.message ?: "No se pudo eclosionar el huevo."
                errorState.value = if (msg.contains("full", ignoreCase = true) || msg.contains("lleno", ignoreCase = true)) {
                    "Tu equipo está lleno (4/4 Digimons). No puedes eclosionar más huevos."
                } else {
                    msg
                }
            }
        }
    }

    fun clearHatchedDigimon() {
        hatchedDigimonState.value = null
    }

    fun clearError() {
        errorState.value = null
    }
}
