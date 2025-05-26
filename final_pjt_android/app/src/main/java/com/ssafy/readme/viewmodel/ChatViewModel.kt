package com.ssafy.readme.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ssafy.readme.repository.ChatRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ChatMessage(
    val id: Int,
    val message: String,
    val isFromUser: Boolean,
    val timestamp: String = ""
)

data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isLoading: Boolean = false,
    val sessionId: String? = null,
    val character: String = "",
    val bookTitle: String = "",
    val error: String? = null
)

class ChatViewModel(
    private val context: Context,
    private val chatRepository: ChatRepository = ChatRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    fun initializeChat(characterName: String, bookTitle: String = "해리포터와 죽음의성물2") {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                character = characterName,
                bookTitle = bookTitle,
                error = null
            )

            chatRepository.startChatSession(
                bookTitle = bookTitle,
                character = characterName
            ).fold(
                onSuccess = { response ->
                    // 서버에서 받은 첫 번째 인사말을 메시지로 추가
                    val welcomeMessage = ChatMessage(
                        id = 1,
                        message = response.reply,
                        isFromUser = false
                    )

                    _uiState.value = _uiState.value.copy(
                        sessionId = response.sessionId,
                        messages = listOf(welcomeMessage),
                        isLoading = false
                    )
                },
                onFailure = { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "채팅 세션 시작에 실패했습니다."
                    )
                }
            )
        }
    }

    fun sendMessage(messageText: String) {
        val currentState = _uiState.value
        val sessionId = currentState.sessionId



        if (sessionId == null) {
            _uiState.value = currentState.copy(
                error = "채팅 세션이 초기화되지 않았습니다."
            )
            return
        }

        if (messageText.isBlank()) return

        // 사용자 메시지를 먼저 UI에 추가
        val userMessage = ChatMessage(
            id = currentState.messages.size + 1,
            message = messageText,
            isFromUser = true
        )

        _uiState.value = currentState.copy(
            messages = currentState.messages + userMessage,
            isLoading = true
        )

        viewModelScope.launch {
            chatRepository.sendMessage(
                sessionId = sessionId,
                message = messageText
            ).fold(
                onSuccess = { response ->
                    // 서버 응답을 메시지로 추가
                    val botMessage = ChatMessage(
                        id = _uiState.value.messages.size + 1,
                        message = response.reply,
                        isFromUser = false
                    )

                    _uiState.value = _uiState.value.copy(
                        messages = _uiState.value.messages + botMessage,
                        isLoading = false
                    )
                },
                onFailure = { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "메시지 전송에 실패했습니다."
                    )
                }
            )
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun retryLastMessage() {
        val messages = _uiState.value.messages
        if (messages.isNotEmpty() && messages.last().isFromUser) {
            val lastUserMessage = messages.last().message
            sendMessage(lastUserMessage)
        }
    }
}