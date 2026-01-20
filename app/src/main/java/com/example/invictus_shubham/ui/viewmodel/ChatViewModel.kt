package com.example.invictus_shubham.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.invictus_shubham.data.repository.ChatRepository
import com.example.invictus_shubham.domain.model.Message
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chatRepository: ChatRepository
) : ViewModel() {
    fun sessions(userId: String) = chatRepository.getSessions(userId).asLiveData()

    fun conversation(userId: String, otherUserId: String) =
        chatRepository.getConversation(userId, otherUserId).asLiveData()

    private val _sendState = MutableLiveData(UiState<Message>())
    val sendState: LiveData<UiState<Message>> = _sendState

    fun sendMessage(senderId: String, receiverId: String, content: String) {
        _sendState.value = UiState(loading = true)
        viewModelScope.launch {
            val result = chatRepository.sendMessage(senderId, receiverId, content)
            _sendState.value = result.fold(
                onSuccess = { UiState(data = it) },
                onFailure = { UiState(error = it.message ?: "SEND_FAILED") }
            )
        }
    }

    fun markRead(userId: String, otherUserId: String) {
        viewModelScope.launch { chatRepository.markRead(userId, otherUserId) }
    }
}
