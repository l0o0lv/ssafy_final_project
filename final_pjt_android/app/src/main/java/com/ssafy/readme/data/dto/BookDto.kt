package com.ssafy.readme.data.dto

import com.google.gson.annotations.SerializedName

// 책 목록 응답 DTO
data class BookDto(
    @SerializedName("id")
    val id: Long, // Int -> Long

    @SerializedName("title")
    val title: String,

    @SerializedName("author")
    val author: String,

    @SerializedName("price")
    val price: Int,

    @SerializedName("originalPrice")
    val originalPrice: Int?,

    @SerializedName("imageUrl")
    val imageUrl: String,

    @SerializedName("rating")
    val rating: Float,

    @SerializedName("reviewCount")
    val reviewCount: Int,

    @SerializedName("category")
    val category: String,

    @SerializedName("description")
    val description: String,

    @SerializedName("isAvailable")
    val isAvailable: Boolean
)

// 베스트셀러 응답 DTO
data class BestSellerDto(
    @SerializedName("bookId")
    val bookId: Long,

    @SerializedName("title")
    val title: String,

    @SerializedName("author")
    val author: String,

    @SerializedName("averageRating")
    val averageRating: Float,

    @SerializedName("salePrice")
    val salePrice: Int,

    @SerializedName("imgUrl")
    val imgUrl: String
)

// 책 상세 응답 DTO
data class BookDetailDto(
    @SerializedName("id")
    val id: Long, // Int -> Long

    @SerializedName("title")
    val title: String,

    @SerializedName("author")
    val author: String,

    @SerializedName("price")
    val price: Int,

    @SerializedName("originalPrice")
    val originalPrice: Int?,

    @SerializedName("imageUrl")
    val imageUrl: String,

    @SerializedName("rating")
    val rating: Float,

    @SerializedName("description")
    val description: String,

    @SerializedName("category")
    val category: String,

    @SerializedName("totalRating")
    val totalRating: Float,

    @SerializedName("ratingBreakdown")
    val ratingBreakdown: Map<String, Int>,

    @SerializedName("isLiked")
    val isLiked: Boolean,

    @SerializedName("isAvailable")
    val isAvailable: Boolean
)

// 리뷰 DTO
data class ReviewDto(
    @SerializedName("id")
    val id: Long, // Int -> Long

    @SerializedName("reviewer")
    val reviewer: String,

    @SerializedName("date")
    val date: String,

    @SerializedName("rating")
    val rating: Int,

    @SerializedName("content")
    val content: String
)

// 리뷰 작성 요청 DTO
data class CreateReviewRequest(
    @SerializedName("bookId")
    val bookId: Long, // Int -> Long

    @SerializedName("rating")
    val rating: Int,

    @SerializedName("content")
    val content: String
)