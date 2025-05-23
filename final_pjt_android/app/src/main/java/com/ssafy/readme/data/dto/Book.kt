package com.ssafy.readme.data.dto


// 확장된 Book 데이터 클래스
data class Book(
    val id: Int,
    val title: String,
    val author: String,
    val price: String,
    val imageUrl: String,
    val category: String = "",
    val rating: Float = 0f,
    val reviewCount: Int = 0,
    val description: String = "",
    val isWishlisted: Boolean = false,
    val isAvailable: Boolean = true,
    val publishDate: String = "",
    val publisher: String = "",
    val pageCount: Int = 0
)

