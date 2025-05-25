package com.ssafy.readme.viewmodel


import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ssafy.readme.data.api.NetworkResult
import com.ssafy.readme.data.dto.BookDetailResponseDto
import com.ssafy.readme.data.local.UserManager
import com.ssafy.readme.repository.BookRepository
import com.ssafy.readme.repository.CartRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

private const val TAG = "BookDetailViewModel_tmdgnsle"

// 책 상세 정보 데이터 클래스
data class BookDetail(
    val id: Long,
    val title: String,
    val author: String,
    val rating: Float,
    val price: String,
    val originalPrice: String? = null,
    val description: String,
    val imageUrl: String,
    val totalRating: Float = 4.5f,
    val ratingBreakdown: Map<Int, Int> = mapOf(),
    val isLiked: Boolean = false,
    val category: String = "",
    val isAvailable: Boolean = true,
    val publisher: String = "", // 추가
    val publishDate: String = "" // 추가
)


// 책 상세 화면 UI 상태
data class BookDetailUiState(
    val book: BookDetail? = null,
    val quantity: Int = 1,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class BookDetailViewModel(
    private val context: Context? = null
) : ViewModel() {

    private val bookRepository = BookRepository()
    private val cartRepository = CartRepository() // 추가
    private val userManager = context?.let { UserManager(it) }
    private val _uiState = MutableStateFlow(BookDetailUiState())
    val uiState: StateFlow<BookDetailUiState> = _uiState.asStateFlow()

    // 책 상세 정보 로드
    fun loadBookDetail(bookId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            try {
                // UserManager에서 userId 가져오기
                val userId = userManager?.getUserId()
                if (userId == null) {
                    Log.e(TAG, "사용자 ID를 찾을 수 없습니다")
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "로그인이 필요합니다"
                    )
                    return@launch
                }

                Log.d(TAG, "책 상세 API 호출 시작: bookId=$bookId, userId=$userId")

                val result = bookRepository.getBookDetail(bookId, userId)

                when (result) {
                    is NetworkResult.Success -> {
                        Log.d(TAG, "책 상세 API 성공: ${result.data.title}")
                        Log.d(TAG, "찜하기 상태: ${result.data.like}") // 디버그 로그 추가

                        // DTO를 도메인 모델로 변환
                        val book = result.data.toDomainModel()

                        Log.d(TAG, "변환된 도메인 모델 찜하기 상태: ${book?.isLiked}") // 디버그 로그 추가

                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            book = book
                        )
                    }

                    is NetworkResult.Error -> {
                        Log.e(TAG, "책 상세 API 실패: ${result.message}")
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = result.message
                        )

                    }

                    is NetworkResult.Loading -> {
                        Log.d(TAG, "책 상세 API 로딩 중")
                    }
                }

            } catch (e: Exception) {
                Log.e(TAG, "책 상세 로드 실패: ${e.message}")
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "책 정보를 불러오는 중 오류가 발생했습니다: ${e.message}"
                )

            }
        }
    }

    // 책 상세 정보 로드 (Int 버전 - 호환성 유지)
    fun loadBookDetail(bookId: Int) {
        loadBookDetail(bookId.toLong())
    }

    // 수량 변경
    fun updateQuantity(newQuantity: Int) {
        if (newQuantity > 0) {
            _uiState.value = _uiState.value.copy(quantity = newQuantity)
        }
    }

    // 찜하기 토글 - UI 상태만 업데이트 (메시지는 LikeViewModel에서 처리)
    fun toggleWishlist() {
        viewModelScope.launch {
            try {
                val currentBook = _uiState.value.book ?: return@launch
                val currentLikeState = currentBook.isLiked

                Log.d(TAG, "찜하기 토글 호출: 현재 상태 = $currentLikeState")

                // UI 상태만 즉시 업데이트 (메시지는 LikeViewModel에서 처리)
                val updatedBook = currentBook.copy(isLiked = !currentLikeState)

                _uiState.value = _uiState.value.copy(
                    book = updatedBook
                    // successMessage 제거 - LikeViewModel에서 처리
                )

                Log.d(TAG, "찜하기 상태 변경: $currentLikeState -> ${updatedBook.isLiked}")

            } catch (e: Exception) {
                Log.e(TAG, "찜하기 처리 중 오류: ${e.message}")
                _uiState.value = _uiState.value.copy(
                    errorMessage = "찜하기 처리 중 오류가 발생했습니다: ${e.message}"
                )
            }
        }
    }

    // 찜하기 상태 직접 업데이트 (외부에서 호출)
    fun updateLikeState(isLiked: Boolean) {
        viewModelScope.launch {
            val currentBook = _uiState.value.book ?: return@launch

            if (currentBook.isLiked != isLiked) {
                Log.d(TAG, "찜하기 상태 동기화: ${currentBook.isLiked} -> $isLiked")

                val updatedBook = currentBook.copy(isLiked = isLiked)
                _uiState.value = _uiState.value.copy(book = updatedBook)
            }
        }
    }

    // 장바구니에 추가 (실제 API 호출)
    fun addToCart() {
        viewModelScope.launch {
            try {
                val currentBook = _uiState.value.book ?: return@launch
                val quantity = _uiState.value.quantity

                // UserManager에서 userId 가져오기
                val userId = userManager?.getUserId()
                if (userId == null) {
                    Log.e(TAG, "사용자 ID를 찾을 수 없습니다")
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "로그인이 필요합니다"
                    )
                    return@launch
                }

                Log.d(TAG, "장바구니 추가 API 호출: bookId=${currentBook.id}, quantity=$quantity, userId=$userId")

                val result = cartRepository.addToCart(userId, currentBook.id, quantity)

                when (result) {
                    is NetworkResult.Success -> {
                        Log.d(TAG, "장바구니 추가 성공: ${result.data}")
                        _uiState.value = _uiState.value.copy(
                            successMessage = result.data
                        )
                    }

                    is NetworkResult.Error -> {
                        Log.e(TAG, "장바구니 추가 실패: ${result.message}")
                        _uiState.value = _uiState.value.copy(
                            errorMessage = result.message
                        )
                    }

                    is NetworkResult.Loading -> {
                        Log.d(TAG, "장바구니 추가 중...")
                    }
                }

            } catch (e: Exception) {
                Log.e(TAG, "장바구니 추가 중 오류: ${e.message}")
                _uiState.value = _uiState.value.copy(
                    errorMessage = "장바구니 추가 중 오류가 발생했습니다: ${e.message}"
                )
            }
        }
    }


    // 새로고침
    fun refreshBookDetail() {
        val currentBook = _uiState.value.book
        if (currentBook != null) {
            loadBookDetail(currentBook.id)
        }
    }

    // 메시지 클리어
    fun clearMessage() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            successMessage = null
        )
    }


}