package com.ssafy.readme.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import android.util.Log
import com.ssafy.readme.repository.BookRepository
import com.ssafy.readme.data.api.NetworkResult
import com.ssafy.readme.data.dto.ReviewDto
import com.ssafy.readme.data.local.UserManager

private const val TAG = "ReviewViewModel_Debug"

// 리뷰 데이터 클래스 (기존과 동일)
data class ReviewDetail(
    val id: Long,
    val reviewer: String,
    val date: String,
    val rating: Int,
    val content: String
)

// 리뷰 UI 상태 (리뷰 작성 상태 추가)
data class ReviewUiState(
    val reviews: List<ReviewDetail> = emptyList(),
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false, // 리뷰 작성 중 상태
    val errorMessage: String? = null,
    val successMessage: String? = null // 성공 메시지 추가
)

class ReviewViewModel(
    private val context: Context? = null,
    private val bookRepository: BookRepository = BookRepository()
) : ViewModel() {

    private val userManager = context?.let { UserManager(it) }
    private val _uiState = MutableStateFlow(ReviewUiState())
    val uiState: StateFlow<ReviewUiState> = _uiState.asStateFlow()

    // 특정 책의 리뷰 로드
    fun loadBookReviews(bookId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            try {
                Log.d(TAG, "리뷰 API 호출 시작: bookId=$bookId")

                val result = bookRepository.getBookReviews(bookId)

                when (result) {
                    is NetworkResult.Success -> {
                        Log.d(TAG, "리뷰 API 성공: ${result.data.size}개")
                        val reviews = result.data.map { it.toDomainModel() }
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            reviews = reviews
                        )
                    }
                    is NetworkResult.Error -> {
                        Log.e(TAG, "리뷰 API 실패: ${result.message}")

                    }
                    is NetworkResult.Loading -> {
                        Log.d(TAG, "리뷰 API 로딩 중")
                    }
                }

            } catch (e: Exception) {
                Log.e(TAG, "리뷰 로드 실패 - 목 데이터로 폴백: ${e.message}")

            }
        }
    }

    // 리뷰 작성
    fun submitReview(bookId: Long, rating: Int, content: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSubmitting = true,
                errorMessage = null,
                successMessage = null
            )

            try {
                // UserManager에서 userId 가져오기
                val userId = userManager?.getUserId()
                if (userId == null) {
                    Log.e(TAG, "사용자 ID를 찾을 수 없습니다")
                    _uiState.value = _uiState.value.copy(
                        isSubmitting = false,
                        errorMessage = "로그인이 필요합니다"
                    )
                    return@launch
                }

                Log.d(TAG, "리뷰 작성 API 호출: bookId=$bookId, userId=$userId, rating=$rating")

                val result = bookRepository.createReview(bookId, userId, content, rating)

                when (result) {
                    is NetworkResult.Success -> {
                        Log.d(TAG, "리뷰 작성 성공: ${result.data}")

                        _uiState.value = _uiState.value.copy(
                            isSubmitting = false,
                            successMessage = result.data // 성공 메시지
                        )

                        // 리뷰 작성 후 목록 새로고침
                        loadBookReviews(bookId)
                    }
                    is NetworkResult.Error -> {
                        Log.e(TAG, "리뷰 작성 실패: ${result.message}")
                        _uiState.value = _uiState.value.copy(
                            isSubmitting = false,
                            errorMessage = result.message
                        )
                    }
                    is NetworkResult.Loading -> {
                        Log.d(TAG, "리뷰 작성 중...")
                    }
                }

            } catch (e: Exception) {
                Log.e(TAG, "리뷰 작성 중 오류: ${e.message}")
                _uiState.value = _uiState.value.copy(
                    isSubmitting = false,
                    errorMessage = "리뷰 작성 중 오류가 발생했습니다: ${e.message}"
                )
            }
        }
    }


    // 리뷰 새로고침
    fun refreshReviews(bookId: Long) {
        loadBookReviews(bookId)
    }

    // 메시지 클리어
    fun clearMessage() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            successMessage = null
        )
    }

    // 에러 메시지 클리어
    fun clearErrorMessage() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    // DTO를 도메인 모델로 변환하는 확장 함수
    private fun ReviewDto.toDomainModel(): ReviewDetail {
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
}