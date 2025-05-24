package com.ssafy.readme.repository

import com.ssafy.readme.data.api.NetworkModule
import com.ssafy.readme.data.api.NetworkResult
import com.ssafy.readme.data.api.safeApiCall
import com.ssafy.readme.data.dto.*
import com.ssafy.readme.viewmodel.BookDetail
import com.ssafy.readme.viewmodel.ReviewDetail

class BookRepository {

    private val apiService = NetworkModule.apiService

    // 책 목록 조회
//    suspend fun getBooks(
//        page: Int = 0,
//        size: Int = 20,
//        category: String? = null,
//        search: String? = null,
//        sort: String? = null
//    ): NetworkResult<PagedResponse<BookDto>> {
//        return safeApiCall {
//            apiService.getBooks(page, size, category, search, sort)
//        }
//    }

    // 책 상세 조회
//    suspend fun getBookDetail(bookId: Int): NetworkResult<BookDetailDto> {
//        return safeApiCall {
//            apiService.getBookDetail(bookId)
//        }
//    }

    // 베스트셀러 조회
    suspend fun getBestSellers(): NetworkResult<List<BestSellerDto>> {
        return try {
            val response = apiService.getBestSellers()

            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    NetworkResult.Success(body)
                } else {
                    NetworkResult.Error("베스트셀러 데이터가 비어있습니다")
                }
            } else {
                NetworkResult.Error(
                    "HTTP ${response.code()}: ${response.message()}",
                    response.code()
                )
            }
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: "베스트셀러 조회 중 오류가 발생했습니다")
        }
    }

    // 오늘의 추천 도서
//    suspend fun getTodayRecommendBooks(): NetworkResult<List<BookDto>> {
//        return safeApiCall {
//            apiService.getTodayRecommendBooks()
//        }
//    }

//    // 카테고리별 책 조회
//    suspend fun getBooksByCategory(
//        categoryName: String,
//        page: Int = 0,
//        size: Int = 20
//    ): NetworkResult<PagedResponse<BookDto>> {
//        return safeApiCall {
//            apiService.getBooksByCategory(categoryName, page, size)
//        }
//    }

//    // 책 검색
//    suspend fun searchBooks(
//        keyword: String,
//        page: Int = 0,
//        size: Int = 20,
//        sort: String? = null
//    ): NetworkResult<PagedResponse<BookDto>> {
//        return safeApiCall {
//            apiService.searchBooks(keyword, page, size, sort)
//        }
//    }



//    // DTO를 도메인 모델로 변환하는 확장 함수들
//    fun BookDetailDto.toDomainModel(): BookDetail {
//        return BookDetail(
//            id = this.id,
//            title = this.title,
//            author = this.author,
//            rating = this.rating,
//            price = "${this.price}원",
//            originalPrice = this.originalPrice?.let { "${it}원" },
//            description = this.description,
//            imageUrl = this.imageUrl,
//            totalRating = this.totalRating,
//            ratingBreakdown = this.ratingBreakdown.mapKeys { it.key.toInt() },
//            isLiked = this.isLiked,
//            category = this.category,
//            isAvailable = this.isAvailable
//        )
//    }

//    fun ReviewDto.toDomainModel(): ReviewDetail {
//        return ReviewDetail(
//            id = this.id,
//            reviewer = this.reviewer,
//            date = this.date,
//            rating = this.rating,
//            content = this.content
//        )
//    }

    // 베스트셀러 DTO를 Book 도메인 모델로 변환
//    fun BestSellerDto.toBookModel(): Book {
//        return Book(
//            id = this.bookId,
//            title = this.title,
//            author = this.author,
//            price = "${this.salePrice}원",
//            imageUrl = this.imgUrl,
//            category = "", // API에서 제공하지 않음
//            rating = this.averageRating,
//            reviewCount = 0, // API에서 제공하지 않음
//            description = "", // API에서 제공하지 않음
//            isWishlisted = false, // 기본값
//            publisher = "", // API에서 제공하지 않음
//            publishDate = "", // API에서 제공하지 않음
//            pageCount = 0 // API에서 제공하지 않음
//        )
//    }
}