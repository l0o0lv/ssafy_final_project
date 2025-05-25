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

    @SerializedName("phoneNum") // phoneNumber -> phoneNum으로 수정
    val phoneNum: String,

    @SerializedName("address")
    val address: String,

    @SerializedName("isCompanyUser")
    val isCompanyUser: Int = 0  // 0: 일반사용자, 1: 기업사용자 (예상)
)

// 로그인 요청 DTO
data class LoginRequest(
    @SerializedName("email")
    val email: String,

    @SerializedName("password")
    val password: String
)

// 로그인 응답 DTO - 사용자 정보 직접 반환
data class LoginResponse(
    @SerializedName("id")
    val id: Long,

    @SerializedName("email")
    val email: String,

    @SerializedName("password")
    val password: String?, // null로 올 수 있음

    @SerializedName("name")
    val name: String,

    @SerializedName("phoneNum")
    val phoneNum: String,

    @SerializedName("address")
    val address: String,

    @SerializedName("stampQuantity")
    val stampQuantity: Int
)

// 사용자 정보 조회 응답 DTO (로그인 응답과 동일한 구조)
data class UserInfoResponse(
    @SerializedName("id")
    val id: Int,

    @SerializedName("email")
    val email: String,

    @SerializedName("password")
    val password: String?, // null로 올 수 있음

    @SerializedName("name")
    val name: String,

    @SerializedName("phoneNum")
    val phoneNum: String,

    @SerializedName("address")
    val address: String,

    @SerializedName("stampQuantity")
    val stampQuantity: Int
)

// 주문 내역 응답 DTO
data class OrderResponse(
    @SerializedName("orderId")
    val orderId: Int,

    @SerializedName("orderDate")
    val orderDate: String,

    @SerializedName("title")
    val title: String,

    @SerializedName("summary")
    val summary: String,

    @SerializedName("imgUrl")
    val imgUrl: String,

    @SerializedName("totalSalePrice")
    val totalSalePrice: Int,

    @SerializedName("delivered")
    val delivered: Boolean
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