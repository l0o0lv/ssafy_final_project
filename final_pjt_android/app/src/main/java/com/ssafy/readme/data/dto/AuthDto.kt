package com.ssafy.readme.data.dto

import com.google.gson.annotations.SerializedName

// 회원가입 요청 DTO
data class RegisterRequest(
    @SerializedName("email")
    val email: String,

    @SerializedName("password")
    val password: String,

    @SerializedName("name")
    val name: String,

    @SerializedName("phoneNum")
    val phoneNum: String,

    @SerializedName("address")
    val address: String,

    )

// 로그인 요청 DTO
data class LoginRequest(
    @SerializedName("email")
    val email: String,

    @SerializedName("password")
    val password: String
)



// 로그인 응답 DTO
data class LoginResponse(
    @SerializedName("message")
    val message: String,

    @SerializedName("userId")
    val userId: Int? = null,

    @SerializedName("userInfo")
    val userInfo: UserInfo? = null
)

// 사용자 정보 DTO
data class UserInfo(
    @SerializedName("id")
    val id: Int,

    @SerializedName("email")
    val email: String,

    @SerializedName("name")
    val name: String,

    @SerializedName("phoneNumber")
    val phoneNumber: String,

    @SerializedName("address")
    val address: String
)