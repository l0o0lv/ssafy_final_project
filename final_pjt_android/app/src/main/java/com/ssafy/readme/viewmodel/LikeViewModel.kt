package com.ssafy.readme.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import android.util.Log
import com.ssafy.readme.repository.BookLikeRepository
import com.ssafy.readme.repository.CartRepository
import com.ssafy.readme.data.api.NetworkResult
import com.ssafy.readme.data.local.UserManager
import com.ssafy.readme.data.dto.BookLikeResponseDto

private const val TAG = "LikeViewModel_Debug"

// 찜한 책 데이터 클래스 (bookLikeId 추가)
data class LikedBook(
    val bookLikeId: Long, // API에서 필요한 bookLikeId 추가
    val id: Long,         // bookId
    val title: String,
    val author: String,
    val price: String,
    val originalPrice: String? = null,
    val rating: Float,
    val reviewCount: Int = 0, // API에서 제공하지 않음
    val imageUrl: String,
    val isLiked: Boolean = true,
    val category: String = "",
    val description: String = "",
    val isAvailable: Boolean = true
)

// 보기 모드
enum class ViewMode {
    GRID, LIST
}

// 정렬 타입
enum class LikeSortType {
    RECENTLY_ADDED,     // 최근 찜한 순
    TITLE,              // 제목순
    AUTHOR,             // 저자순
    PRICE_LOW_TO_HIGH,  // 가격 낮은순
    PRICE_HIGH_TO_LOW,  // 가격 높은순
    RATING              // 평점순
}

// 찜 화면 UI 상태
data class LikeUiState(
    val likedBooks: List<LikedBook> = emptyList(),
    val viewMode: ViewMode = ViewMode.GRID,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isEmpty: Boolean = false
)

class LikeViewModel(
    private val context: Context? = null,
    private val bookLikeRepository: BookLikeRepository = BookLikeRepository(),
    private val cartRepository: CartRepository = CartRepository()
) : ViewModel() {

    private val userManager = context?.let { UserManager(it) }
    private val _uiState = MutableStateFlow(LikeUiState())
    val uiState: StateFlow<LikeUiState> = _uiState.asStateFlow()

    init {
        loadLikedBooks()
    }

    // 찜한 책 목록 로드
    private fun loadLikedBooks() {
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
                        likedBooks = emptyList(),
                        isEmpty = true
                    )
                    return@launch
                }

                Log.d(TAG, "찜한 책 API 호출 시작: userId=$userId")

                val result = bookLikeRepository.getLikedBooks(userId)

                when (result) {
                    is NetworkResult.Success -> {
                        Log.d(TAG, "찜한 책 API 성공: ${result.data.size}개")
                        val likedBooks = result.data.map { it.toDomainModel() }
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            likedBooks = likedBooks,
                            isEmpty = likedBooks.isEmpty()
                        )
                    }
                    is NetworkResult.Error -> {
                        Log.e(TAG, "찜한 책 API 실패: ${result.message}")
                        // API 실패 시 빈 목록으로 설정 (또는 Mock 데이터)
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            likedBooks = emptyList(),
                            isEmpty = true,
                            errorMessage = result.message
                        )
                    }
                    is NetworkResult.Loading -> {
                        Log.d(TAG, "찜한 책 API 로딩 중")
                    }
                }

            } catch (e: Exception) {
                Log.e(TAG, "찜한 책 로드 실패: ${e.message}")
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    likedBooks = emptyList(),
                    isEmpty = true,
                    errorMessage = "찜한 책 목록을 불러오는 중 오류가 발생했습니다: ${e.message}"
                )
            }
        }
    }

    // 보기 모드 토글
    fun toggleViewMode() {
        val currentMode = _uiState.value.viewMode
        _uiState.value = _uiState.value.copy(
            viewMode = if (currentMode == ViewMode.GRID) ViewMode.LIST else ViewMode.GRID
        )
    }

    // 찜하기 토글 (찜 해제만 가능 - 찜하기 화면이므로)
    fun toggleLike(bookId: Long) {
        viewModelScope.launch {
            try {
                // UserManager에서 userId 가져오기
                val userId = userManager?.getUserId()
                if (userId == null) {
                    Log.e(TAG, "사용자 ID를 찾을 수 없습니다")
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "로그인이 필요합니다"
                    )
                    return@launch
                }

                Log.d(TAG, "찜하기 삭제 API 호출: bookId=$bookId, userId=$userId")

                val result = bookLikeRepository.removeBookLike(bookId, userId)

                when (result) {
                    is NetworkResult.Success -> {
                        Log.d(TAG, "찜하기 삭제 성공: ${result.data}")

                        // 성공 시 로컬 상태에서 해당 아이템 제거
                        val updatedBooks = _uiState.value.likedBooks.filter { it.id != bookId }
                        _uiState.value = _uiState.value.copy(
                            likedBooks = updatedBooks,
                            isEmpty = updatedBooks.isEmpty(),
                            successMessage = result.data
                        )
                    }
                    is NetworkResult.Error -> {
                        Log.e(TAG, "찜하기 삭제 실패: ${result.message}")
                        _uiState.value = _uiState.value.copy(
                            errorMessage = result.message
                        )
                    }
                    is NetworkResult.Loading -> {
                        Log.d(TAG, "찜하기 삭제 중...")
                    }
                }

            } catch (e: Exception) {
                Log.e(TAG, "찜하기 삭제 중 오류: ${e.message}")
                _uiState.value = _uiState.value.copy(
                    errorMessage = "찜하기 처리 중 오류가 발생했습니다: ${e.message}"
                )
            }
        }
    }

    // 찜하기 추가 (다른 화면에서 사용)
    fun addBookLike(bookId: Long) {
        viewModelScope.launch {
            try {
                // UserManager에서 userId 가져오기
                val userId = userManager?.getUserId()
                if (userId == null) {
                    Log.e(TAG, "사용자 ID를 찾을 수 없습니다")
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "로그인이 필요합니다"
                    )
                    return@launch
                }

                Log.d(TAG, "찜하기 추가 API 호출: bookId=$bookId, userId=$userId")

                val result = bookLikeRepository.addBookLike(userId, bookId)

                when (result) {
                    is NetworkResult.Success -> {
                        Log.d(TAG, "찜하기 추가 성공: ${result.data}")
                        _uiState.value = _uiState.value.copy(
                            successMessage = result.data
                        )
                        // 찜하기 목록 새로고침
                        loadLikedBooks()
                    }
                    is NetworkResult.Error -> {
                        Log.e(TAG, "찜하기 추가 실패: ${result.message}")
                        _uiState.value = _uiState.value.copy(
                            errorMessage = result.message
                        )
                    }
                    is NetworkResult.Loading -> {
                        Log.d(TAG, "찜하기 추가 중...")
                    }
                }

            } catch (e: Exception) {
                Log.e(TAG, "찜하기 추가 중 오류: ${e.message}")
                _uiState.value = _uiState.value.copy(
                    errorMessage = "찜하기 추가 중 오류가 발생했습니다: ${e.message}"
                )
            }
        }
    }

    // 장바구니에 추가 (실제 API 호출)
    fun addToCart(bookId: Long) {
        viewModelScope.launch {
            try {
                // UserManager에서 userId 가져오기
                val userId = userManager?.getUserId()
                if (userId == null) {
                    Log.e(TAG, "사용자 ID를 찾을 수 없습니다")
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "로그인이 필요합니다"
                    )
                    return@launch
                }

                Log.d(TAG, "장바구니 추가 API 호출: bookId=$bookId, userId=$userId")

                val result = cartRepository.addToCart(userId, bookId, 1) // 기본 수량 1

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

    // 찜한 책 새로고침
    fun refreshLikedBooks() {
        loadLikedBooks()
    }

    // 찜한 책 전체 삭제
    fun clearAllLikedBooks() {
        viewModelScope.launch {
            try {
                // 모든 찜한 책을 개별적으로 삭제
                val userId = userManager?.getUserId()
                if (userId == null) {
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "로그인이 필요합니다"
                    )
                    return@launch
                }

                val likedBooks = _uiState.value.likedBooks
                var successCount = 0
                var errorCount = 0

                for (book in likedBooks) {
                    val result = bookLikeRepository.removeBookLike(book.id, userId)
                    when (result) {
                        is NetworkResult.Success -> successCount++
                        is NetworkResult.Error -> errorCount++
                        is NetworkResult.Loading -> {}
                    }
                }

                if (errorCount == 0) {
                    // 모든 삭제 성공
                    _uiState.value = _uiState.value.copy(
                        likedBooks = emptyList(),
                        isEmpty = true,
                        successMessage = "모든 찜하기가 삭제되었습니다"
                    )
                } else {
                    // 일부 실패
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "일부 아이템 삭제에 실패했습니다"
                    )
                    // 최신 상태로 새로고침
                    loadLikedBooks()
                }

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "찜 목록 삭제 중 오류가 발생했습니다: ${e.message}"
                )
            }
        }
    }

    // 카테고리별 필터링 (로컬 필터링)
    fun filterByCategory(category: String) {
        // TODO: 서버에서 카테고리별 찜한 책을 가져오는 것이 좋음
        // 현재는 로컬 데이터 필터링으로 구현

        val allBooks = _uiState.value.likedBooks
        val filteredBooks = if (category.isEmpty()) {
            allBooks
        } else {
            allBooks.filter { it.category == category }
        }

        _uiState.value = _uiState.value.copy(
            likedBooks = filteredBooks,
            isEmpty = filteredBooks.isEmpty()
        )
    }

    // 정렬 옵션 적용
    fun sortBooks(sortType: LikeSortType) {
        val currentBooks = _uiState.value.likedBooks
        val sortedBooks = when (sortType) {
            LikeSortType.RECENTLY_ADDED -> currentBooks // 기본 순서 유지
            LikeSortType.TITLE -> currentBooks.sortedBy { it.title }
            LikeSortType.AUTHOR -> currentBooks.sortedBy { it.author }
            LikeSortType.PRICE_LOW_TO_HIGH -> currentBooks.sortedBy {
                it.price.replace("[^0-9]".toRegex(), "").toIntOrNull() ?: 0
            }
            LikeSortType.PRICE_HIGH_TO_LOW -> currentBooks.sortedByDescending {
                it.price.replace("[^0-9]".toRegex(), "").toIntOrNull() ?: 0
            }
            LikeSortType.RATING -> currentBooks.sortedByDescending { it.rating }
        }

        _uiState.value = _uiState.value.copy(
            likedBooks = sortedBooks
        )
    }

    // 메시지 클리어
    fun clearMessage() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            successMessage = null
        )
    }

    // 에러 메시지만 클리어 (기존 메서드 유지)
    fun clearErrorMessage() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    // DTO를 도메인 모델로 변환하는 확장 함수
    private fun BookLikeResponseDto.toDomainModel(): LikedBook {
        return LikedBook(
            bookLikeId = this.bookLikeId,
            id = this.bookId,
            title = this.title,
            author = this.author,
            price = "${this.salePrice}원", // salePrice를 메인 가격으로 사용
            originalPrice = if (this.price != this.salePrice) "${this.price}원" else null,
            rating = this.averageRating,
            reviewCount = 0, // API에서 제공하지 않음
            imageUrl = this.imgUrl,
            isLiked = true, // 찜 목록이므로 항상 true
            category = "", // API에서 제공하지 않음 (필요시 별도 API)
            description = "", // API에서 제공하지 않음
            isAvailable = true // 기본값
        )
    }
}