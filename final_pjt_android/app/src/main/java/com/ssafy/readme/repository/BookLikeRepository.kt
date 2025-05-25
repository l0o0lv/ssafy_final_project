package com.ssafy.readme.repository

import com.ssafy.readme.data.api.NetworkModule
import com.ssafy.readme.data.api.NetworkResult
import com.ssafy.readme.data.dto.BookLikeResponseDto
import com.ssafy.readme.data.dto.AddBookLikeRequest

class BookLikeRepository {

    private val apiService = NetworkModule.apiService

    // 찜한 책 목록 조회
    suspend fun getLikedBooks(userId: Long): NetworkResult<List<BookLikeResponseDto>> {
        return try {
            val response = apiService.getLikedBooks(userId)

            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    NetworkResult.Success(body)
                } else {
                    NetworkResult.Error("찜한 책 데이터가 비어있습니다")
                }
            } else {
                NetworkResult.Error(
                    "HTTP ${response.code()}: ${response.message()}",
                    response.code()
                )
            }
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: "찜한 책 조회 중 오류가 발생했습니다")
        }
    }

    // 찜하기 추가
    suspend fun addBookLike(userId: Long, bookId: Long): NetworkResult<String> {
        return try {
            val request = AddBookLikeRequest(userId = userId, bookId = bookId)
            val response = apiService.addBookLike(request)

            if (response.isSuccessful) {
                NetworkResult.Success("찜하기가 추가되었습니다")
            } else {
                NetworkResult.Error(
                    "HTTP ${response.code()}: ${response.message()}",
                    response.code()
                )
            }
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: "찜하기 추가 중 오류가 발생했습니다")
        }
    }

    // 찜하기 삭제
    suspend fun removeBookLike(bookId: Long, userId: Long): NetworkResult<String> {
        return try {
            val response = apiService.removeBookLike(bookId, userId)

            if (response.isSuccessful) {
                NetworkResult.Success("찜하기가 삭제되었습니다")
            } else {
                NetworkResult.Error(
                    "HTTP ${response.code()}: ${response.message()}",
                    response.code()
                )
            }
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: "찜하기 삭제 중 오류가 발생했습니다")
        }
    }
}