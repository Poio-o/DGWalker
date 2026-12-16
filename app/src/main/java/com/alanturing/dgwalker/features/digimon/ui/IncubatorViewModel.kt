package com.alanturing.dgwalker.features.digimon.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alanturing.dgwalker.features.data.local.db.entities.LocalIncubatorSlotEntity
import com.alanturing.dgwalker.features.domain.repository.IncubatorRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EggUiState(
    val isLoading: Boolean = true,
    val slots: List<LocalIncubatorSlotEntity> = emptyList(),
    val activeCount: Int = 0,
    val error: String? = null
)

@HiltViewModel
class IncubatorViewModel @Inject constructor(
    private val incubatorRepository: IncubatorRepository
) : ViewModel() {

    init {
        syncSlots()
    }

    val eggUiState: StateFlow<EggUiState> = incubatorRepository.observeSlots()
        .map { slots ->
            val activeCount = slots.count { !it.eggItemId.isNullOrBlank() }
            EggUiState(
                isLoading = false,
                slots = slots,
                activeCount = activeCount
            )
        }
        .stateIn(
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

    fun hatchEgg(slotNumber: Int, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            val result = incubatorRepository.hatchEgg(slotNumber)
            if (result.isSuccess) {
                onSuccess()
            }
        }
    }
}
