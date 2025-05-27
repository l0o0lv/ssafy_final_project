package com.ssafy.readme.data.dto

import com.google.gson.annotations.SerializedName

// 채팅 세션 시작 요청 DTO
data class ChatStartRequest(
    @SerializedName("sessionId")
    val sessionId: String,

    @SerializedName("bookTitle")
    val bookTitle: String,

    @SerializedName("character")
    val character: String
)

// 채팅 세션 시작 응답 DTO
data class ChatStartResponse(
    @SerializedName("sessionId")
    val sessionId: String,

    @SerializedName("reply")
    val reply: String
)

// 채팅 메시지 요청 DTO
data class ChatMessageRequest(
    @SerializedName("sessionId")
    val sessionId: String,

    @SerializedName("message")
    val message: String
)

// 채팅 메시지 응답 DTO
data class ChatMessageResponse(
    @SerializedName("sessionId")
    val sessionId: String,

    @SerializedName("reply")
    val reply: String
)