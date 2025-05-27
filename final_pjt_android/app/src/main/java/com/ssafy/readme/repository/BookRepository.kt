package com.ssafy.readme.repository

import com.ssafy.readme.data.api.NetworkModule
import com.ssafy.readme.data.api.NetworkResult
import com.ssafy.readme.data.dto.*
import com.ssafy.readme.viewmodel.Book
import com.ssafy.readme.viewmodel.BookDetail
import com.ssafy.readme.viewmodel.ReviewDetail

// 카테고리별 책 DTO를 Book 도메인 모델로 변환
fun CategoryBookDto.toBookModel(): Book {
    return Book(
        id = this.bookId,
        title = this.title,
        author = this.author,
        price = "${this.salePrice}원",
        imageUrl = this.imgUrl,
        category = "", // API에서 제공하지 않음
        rating = this.averageRating,
        reviewCount = 0, // API에서 제공하지 않음
        description = "", // API에서 제공하지 않음
        isWishlisted = false, // 기본값
        publisher = "", // API에서 제공하지 않음
        publishDate = "", // API에서 제공하지 않음
        pageCount = 0 // API에서 제공하지 않음
    )
}

class BookRepository {

    private val apiService = NetworkModule.apiService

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
    suspend fun getTodayRecommendBook(userId: Long): NetworkResult<RecommendBookDto> {
        return try {
            val response = apiService.getTodayRecommendBook(userId)

            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    NetworkResult.Success(body)
                } else {
                    NetworkResult.Error("오늘의 추천 데이터가 비어있습니다")
                }
            } else {
                NetworkResult.Error(
                    "HTTP ${response.code()}: ${response.message()}",
                    response.code()
                )
            }
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: "오늘의 추천 조회 중 오류가 발생했습니다")
        }
    }

    // 카테고리별 책 조회
    suspend fun getBooksByCategory(
        category: String,
        sort: String
    ): NetworkResult<List<CategoryBookDto>> {
        return try {
            val response = apiService.getBooksByCategory(category, sort)

            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    NetworkResult.Success(body)
                } else {
                    NetworkResult.Error("카테고리 도서 데이터가 비어있습니다")
                }
            } else {
                NetworkResult.Error(
                    "HTTP ${response.code()}: ${response.message()}",
                    response.code()
                )
            }
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: "카테고리 도서 조회 중 오류가 발생했습니다")
        }
    }



    // 책의 리뷰 목록 조회
    suspend fun getBookReviews(bookId: Long): NetworkResult<List<ReviewDto>> {
        return try {
            val response = apiService.getBookReviews(bookId)

            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    NetworkResult.Success(body)
                } else {
                    NetworkResult.Error("리뷰 데이터가 비어있습니다")
                }
            } else {
                NetworkResult.Error(
                    "HTTP ${response.code()}: ${response.message()}",
                    response.code()
                )
            }
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: "리뷰 조회 중 오류가 발생했습니다")
        }
    }

    // 책 상세 정보 조회
    suspend fun getBookDetail(bookId: Long, userId: Long): NetworkResult<BookDetailResponseDto> {
        return try {
            val response = apiService.getBookDetail(bookId, userId)

            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    NetworkResult.Success(body)
                } else {
                    NetworkResult.Error("책 상세 데이터가 비어있습니다")
                }
            } else {
                NetworkResult.Error(
                    "HTTP ${response.code()}: ${response.message()}",
                    response.code()
                )
            }
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: "책 상세 조회 중 오류가 발생했습니다")
        }
    }

    // 리뷰 작성 (200 OK 응답만 확인)
    suspend fun createReview(
        bookId: Long,
        userId: Long,
        content: String,
        rating: Int
    ): NetworkResult<String> {
        return try {
            val request = CreateReviewRequest(
                bookId = bookId,
                userId = userId,
                content = content,
                rating = rating
            )

            val response = apiService.createReview(request)

            if (response.isSuccessful) {
                // 200 OK 응답이면 성공
                NetworkResult.Success("리뷰가 성공적으로 등록되었습니다")
            } else {
                NetworkResult.Error(
                    "HTTP ${response.code()}: ${response.message()}",
                    response.code()
                )
            }
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: "리뷰 작성 중 오류가 발생했습니다")
        }
    }

    // 책 검색
    suspend fun searchBooks(keyword: String): NetworkResult<List<CategoryBookDto>> {
        return try {
            val response = apiService.searchBooks(keyword)

            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    NetworkResult.Success(body)
                } else {
                    NetworkResult.Error("검색 결과 데이터가 비어있습니다")
                }
            } else {
                NetworkResult.Error(
                    "HTTP ${response.code()}: ${response.message()}",
                    response.code()
                )
            }
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: "검색 중 오류가 발생했습니다")
        }
    }



    // DTO를 도메인 모델로 변환하는 확장 함수들
    fun BookDetailDto.toDomainModel(): BookDetail {
        return BookDetail(
            id = this.id,
            title = this.title,
            author = this.author,
            rating = this.rating,
            price = "${this.price}원",
            originalPrice = this.originalPrice?.let { "${it}원" },
            description = this.description,
            imageUrl = this.imageUrl,
            totalRating = this.totalRating,
            ratingBreakdown = this.ratingBreakdown.mapKeys { it.key.toInt() },
            isLiked = this.isLiked,
            category = this.category,
            isAvailable = this.isAvailable
        )
    }



    // 리뷰 DTO를 도메인 모델로 변환
    fun ReviewDto.toDomainModel(): ReviewDetail {
        // 날짜 포맷 변환 (2025-05-24 -> 2025.05.24)
        val formattedDate = try {
            this.createdAt.replace("-", ".")
        } catch (e: Exception) {
            this.createdAt
        }

        return ReviewDetail(
            id = this.reviewId,
            reviewer = this.writer,
            date = formattedDate,
            rating = this.rating,
            content = this.content
        )
    }

    // 베스트셀러 DTO를 Book 도메인 모델로 변환
    fun BestSellerDto.toBookModel(): Book {
        return Book(
            id = this.bookId,
            title = this.title,
            author = this.author,
            price = "${this.salePrice}원",
            imageUrl = this.imgUrl,
            category = "", // API에서 제공하지 않음
            rating = this.averageRating,
            reviewCount = 0, // API에서 제공하지 않음
            description = "", // API에서 제공하지 않음
            isWishlisted = false, // 기본값
            publisher = "", // API에서 제공하지 않음
            publishDate = "", // API에서 제공하지 않음
            pageCount = 0 // API에서 제공하지 않음
        )
    }

    // 오늘의 추천 DTO를 Book 도메인 모델로 변환
    fun RecommendBookDto.toBookModel(): Book {
        // 날짜 포맷 변환 (2025-05-24 -> 2025년 05월 24일)
        val formattedDate = try {
            val parts = this.publishedDate.split("-")
            if (parts.size == 3) {
                "${parts[0]}년 ${parts[1]}월 ${parts[2]}일"
            } else {
                this.publishedDate
            }
        } catch (e: Exception) {
            this.publishedDate
        }

        return Book(
            id = this.id,
            title = this.title,
            author = this.author,
            price = "${this.price}원",
            imageUrl = this.imgUrl,
            category = "", // API에서 제공하지 않음
            rating = this.avgRating,
            reviewCount = 0, // API에서 제공하지 않음
            description = this.description,
            isWishlisted = this.like,
            publisher = this.publisher,
            publishDate = formattedDate,
            pageCount = 0 // API에서 제공하지 않음
        )
    }
}