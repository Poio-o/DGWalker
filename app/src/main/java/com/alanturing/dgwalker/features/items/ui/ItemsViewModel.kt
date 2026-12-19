package com.alanturing.dgwalker.features.items.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alanturing.dgwalker.core.domain.model.InventoryItem
import com.alanturing.dgwalker.core.domain.repository.InventoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

import androidx.compose.ui.graphics.vector.ImageVector
import com.alanturing.dgwalker.core.ui.icons.backpack
import com.alanturing.dgwalker.core.ui.icons.eyeglasses_2
import com.alanturing.dgwalker.core.ui.icons.fastfood
import com.alanturing.dgwalker.core.ui.icons.inventory_2
import com.alanturing.dgwalker.core.ui.icons.pets
import com.alanturing.dgwalker.core.ui.icons.save

import com.alanturing.dgwalker.core.domain.model.resolvedCategory
import com.alanturing.dgwalker.core.domain.repository.IncubatorRepository

enum class ItemCategoryFilter(val label: String, val icon: ImageVector?) {
    ALL("Todos", backpack),
    FOOD("Comida", fastfood),
    CONSUMABLE("Consumibles", save),
    COSMETIC("Cosméticos", eyeglasses_2),
    MISC("Misc", inventory_2),

    EGG("Huevos", pets);

    fun matches(item: InventoryItem): Boolean {
        val resolved = item.resolvedCategory
        return when (this) {
            ALL -> true
            FOOD -> resolved == "FOOD"
            CONSUMABLE -> resolved == "CONSUMABLE"
            COSMETIC -> resolved == "COSMETIC"
            EGG -> resolved == "HUEVO"
            MISC -> resolved != "FOOD" && resolved != "CONSUMABLE" && resolved != "COSMETIC" && resolved != "HUEVO"
        }
    }
}

data class ItemsUiState(
    val isLoading: Boolean = true,
    val items: List<InventoryItem> = emptyList(),
    val selectedFilter: ItemCategoryFilter = ItemCategoryFilter.ALL,
    val totalCount: Int = 0,
    val maxCapacity: Int = 2000,
    val selectedItem: InventoryItem? = null,
    val error: String? = null
)

@HiltViewModel
class ItemsViewModel @Inject constructor(
    private val inventoryRepository: InventoryRepository,
    private val incubatorRepository: IncubatorRepository
) : ViewModel() {

    private val selectedFilter = MutableStateFlow(ItemCategoryFilter.ALL)
    private val selectedItem = MutableStateFlow<InventoryItem?>(null)
    private val errorState = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch {
            runCatching { inventoryRepository.syncInventoryFromRemote() }
        }
    }

    val uiState: StateFlow<ItemsUiState> = combine(
        inventoryRepository.getAllAvailableItems(),
        selectedFilter,
        selectedItem,
        errorState
    ) { allItems, filter, currentItem, error ->
        val filtered = allItems.filter { filter.matches(it) }
        ItemsUiState(
            isLoading = false,
            items = filtered,
            selectedFilter = filter,
            totalCount = allItems.sumOf { it.quantity },
            selectedItem = currentItem,
            error = error
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ItemsUiState(isLoading = true)
    )

    fun selectFilter(filter: ItemCategoryFilter) {
        selectedFilter.value = filter
    }

    fun selectItem(item: InventoryItem?) {
        selectedItem.value = item
    }

    fun discardOne(item: InventoryItem) {
        viewModelScope.launch {
            if (item.quantity > 1) {
                inventoryRepository.updateQuantity(item.id, item.quantity - 1)
            } else {
                inventoryRepository.deleteItem(item.id)
            }
            selectedItem.value = null
        }
    }

    fun incubateEgg(item: InventoryItem, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val slots = incubatorRepository.getSlotsSync()
            val hasEmptySlot = slots.isNotEmpty() && slots.any { it.eggItemId.isNullOrBlank() }
            if (!hasEmptySlot) {
                selectedItem.value = null
                errorState.value = "Todas las ranuras de la incubadora están ocupadas. Espera a que eclosione un huevo para colocar uno nuevo."
                return@launch
            }

            if (item.quantity > 1) {
                inventoryRepository.updateQuantity(item.id, item.quantity - 1)
            } else {
                inventoryRepository.deleteItem(item.id)
            }
            selectedItem.value = null
            onSuccess()

            val result = incubatorRepository.placeEgg(item.id)
            if (result.isFailure) {
                runCatching { inventoryRepository.syncInventoryFromRemote() }
                runCatching { incubatorRepository.syncIncubatorState() }
            }
        }
    }

    fun clearError() {
        errorState.value = null
    }
}
