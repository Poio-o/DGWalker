package com.alanturing.dgwalker.features.friends.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alanturing.dgwalker.core.domain.model.Friend
import com.alanturing.dgwalker.core.domain.repository.FriendRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FriendDetailViewModel @Inject constructor(
    private val friendRepository: FriendRepository
) : ViewModel() {

    fun observeFriend(uid: String): Flow<Friend?> = friendRepository.getFriendById(uid)

    fun removeFriend(uid: String, onRemoved: () -> Unit) {
        viewModelScope.launch {
            runCatching { friendRepository.removeFriend(uid) }
                .onSuccess { onRemoved() }
        }
    }
}