package com.alanturing.dgwalker.features.friends.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alanturing.dgwalker.core.domain.model.Friend
import com.alanturing.dgwalker.core.domain.model.FriendRequest
import com.alanturing.dgwalker.core.domain.repository.FriendRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FriendListUiState(
    val friends: List<Friend> = emptyList(),
    val requests: List<FriendRequest> = emptyList(),
    val selectedTab: Int = 0
)

@HiltViewModel
class FriendListViewModel @Inject constructor(
    private val friendRepository: FriendRepository
) : ViewModel() {

    private val selectedTab = MutableStateFlow(0)

    val uiState: StateFlow<FriendListUiState> = combine(
        friendRepository.getFriends(),
        friendRepository.getPendingRequests(),
        selectedTab
    ) { friends, requests, tab ->
        FriendListUiState(friends = friends, requests = requests, selectedTab = tab)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FriendListUiState())

    fun selectTab(tab: Int) { selectedTab.value = tab }
    fun acceptRequest(id: String) = viewModelScope.launch { runCatching { friendRepository.acceptRequest(id) } }
    fun rejectRequest(id: String) = viewModelScope.launch { runCatching { friendRepository.rejectRequest(id) } }
}