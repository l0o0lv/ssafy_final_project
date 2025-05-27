package com.ssafy.readme.repository

import android.util.Log
import com.ssafy.readme.data.api.NetworkModule.apiService
import com.ssafy.readme.data.dto.ChatStartRequest
import com.ssafy.readme.data.dto.ChatStartResponse
import com.ssafy.readme.data.dto.ChatMessageRequest
import com.ssafy.readme.data.dto.ChatMessageResponse


import java.util.UUID

private const val TAG = "ChatRepository_싸피"

class ChatRepository {


    suspend fun startChatSession(
        bookTitle: String,
        character: String
    ): Result<ChatStartResponse> {
        return try {
            val sessionId = UUID.randomUUID().toString()
            val request = ChatStartRequest(
                sessionId = sessionId,
                bookTitle = bookTitle,
                character = character
            )

            val response = apiService.startChatSession(request)

            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to start chat session: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sendMessage(
        sessionId: String,
        message: String
    ): Result<ChatMessageResponse> {
        return try {
            val request = ChatMessageRequest(
                sessionId = sessionId,
                message = message
            )

            val response = apiService.sendChatMessage(request)

            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to send message: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}