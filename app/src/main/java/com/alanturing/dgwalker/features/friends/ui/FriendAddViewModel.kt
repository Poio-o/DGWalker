package com.alanturing.dgwalker.features.friends.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alanturing.dgwalker.core.data.local.TokenManager
import com.alanturing.dgwalker.core.domain.model.Friend
import com.alanturing.dgwalker.core.domain.repository.FriendRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FriendAddUiState(
    val query: String = "",
    val results: List<Friend> = emptyList(),
    val sentRequests: Set<String> = emptySet(),
    val isSearching: Boolean = false
)

@HiltViewModel
class FriendAddViewModel @Inject constructor(
    private val friendRepository: FriendRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(FriendAddUiState())
    val uiState: StateFlow<FriendAddUiState> = _uiState.asStateFlow()

    init {
        loadSentRequests()
    }

    private fun loadSentRequests() {
        viewModelScope.launch {
            val saved = tokenManager.getSentRequests()
            _uiState.update { it.copy(sentRequests = saved) }
        }
    }

    fun onQueryChange(newQuery: String) {
        _uiState.update { it.copy(query = newQuery) }
    }

    fun search() {
        val q = _uiState.value.query.trim()
        if (q.isEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSearching = true) }
            val found = runCatching { friendRepository.searchTrainers(q) }.getOrDefault(emptyList())
            _uiState.update { it.copy(results = found, isSearching = false) }
        }
    }

    fun sendRequest(uid: String) {
        viewModelScope.launch {
            runCatching { friendRepository.sendFriendRequest(uid) }
                .onSuccess {
                    tokenManager.addSentRequest(uid)
                    _uiState.update { it.copy(sentRequests = it.sentRequests + uid) }
                }
                .onFailure {
                    tokenManager.addSentRequest(uid)
                    _uiState.update { it.copy(sentRequests = it.sentRequests + uid) }
                }
        }
    }
}
