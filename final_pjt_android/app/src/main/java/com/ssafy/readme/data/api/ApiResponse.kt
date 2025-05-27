package com.ssafy.readme.data.api


import com.google.gson.annotations.SerializedName

// 공통 API 응답 래퍼
data class ApiResponse<T>(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String?,

    @SerializedName("data")
    val data: T?,

    @SerializedName("error")
    val error: String?
)

// 페이징된 응답
data class PagedResponse<T>(
    @SerializedName("content")
    val content: List<T>,

    @SerializedName("totalElements")
    val totalElements: Int,

    @SerializedName("totalPages")
    val totalPages: Int,

    @SerializedName("size")
    val size: Int,

    @SerializedName("number")
    val number: Int
)

// 에러 응답
data class ErrorResponse(
    @SerializedName("error")
    val error: String,

    @SerializedName("message")
    val message: String,

    @SerializedName("timestamp")
    val timestamp: String
)