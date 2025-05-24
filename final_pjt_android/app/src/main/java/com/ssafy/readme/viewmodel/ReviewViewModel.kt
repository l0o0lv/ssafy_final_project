package com.ssafy.readme.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import android.util.Log
import com.ssafy.readme.repository.BookRepository
import com.ssafy.readme.data.api.NetworkResult

private const val TAG = "ReviewViewModel_Debug"

// 리뷰 데이터 클래스 (기존과 동일)
data class ReviewDetail(
    val id: Long,
    val reviewer: String,
    val date: String,
    val rating: Int,
    val content: String
)

// 리뷰 UI 상태
data class ReviewUiState(
    val reviews: List<ReviewDetail> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class ReviewViewModel(
    private val bookRepository: BookRepository = BookRepository()
) : ViewModel() {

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
                        // API 실패 시 목 데이터로 폴백
                        loadMockReviews()
                    }
                    is NetworkResult.Loading -> {
                        Log.d(TAG, "리뷰 API 로딩 중")
                    }
                }

            } catch (e: Exception) {
                Log.e(TAG, "리뷰 로드 실패 - 목 데이터로 폴백: ${e.message}")
                loadMockReviews()
            }
        }
    }

    // 목 데이터 로드 (API 실패 시 사용)
    private fun loadMockReviews() {
        val mockReviews = listOf(
            ReviewDetail(
                id = 1L,
                reviewer = "행복한독서",
                date = "2024.03.19",
                rating = 5,
                content = "정말로 좋은 책입니다. 생각에 대한 깊이 있는 성찰을 할 수 있었고, 일상에서 놓치기 쉬운 부분들을 다시 한번 돌아볼 수 있는 계기가 되었습니다."
            ),
            ReviewDetail(
                id = 2L,
                reviewer = "책사랑",
                date = "2024.03.18",
                rating = 4,
                content = "현대 사회에서 자신만의 사고를 가지는 일이 얼마나 중요한지 다시 한번 느끼게 해주는 책입니다. 철학적이면서도 실용적인 내용이 인상적이었습니다."
            ),
            ReviewDetail(
                id = 3L,
                reviewer = "철학탐구자",
                date = "2024.03.17",
                rating = 5,
                content = "사고의 깊이와 철학적 통찰이 돋보이는 작품입니다. 생각하는 것에 대해 생각해보는 메타 인지의 중요성을 일깨워주는 좋은 책입니다."
            )
        )

        _uiState.value = _uiState.value.copy(
            isLoading = false,
            reviews = mockReviews
        )
    }

    // 리뷰 새로고침
    fun refreshReviews(bookId: Long) {
        loadBookReviews(bookId)
    }

    // 에러 메시지 클리어
    fun clearErrorMessage() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    // DTO를 도메인 모델로 변환하는 확장 함수
    private fun com.ssafy.readme.data.dto.ReviewDto.toDomainModel(): ReviewDetail {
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