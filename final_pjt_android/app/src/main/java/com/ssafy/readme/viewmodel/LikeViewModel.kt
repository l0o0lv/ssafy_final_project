package com.ssafy.readme.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

// 찜한 책 데이터 클래스 (네트워크 이미지 포함)
data class LikedBook(
    val id: Long,
    val title: String,
    val author: String,
    val price: String,
    val originalPrice: String? = null,
    val rating: Float,
    val reviewCount: Int,
    val imageUrl: String, // 네트워크 이미지 URL (무조건 있음)
    val isLiked: Boolean = true,
    val category: String = "",
    val description: String = "",
    val isAvailable: Boolean = true
)

// 보기 모드
enum class ViewMode {
    GRID, LIST
}

// 찜 화면 UI 상태
data class LikeUiState(
    val likedBooks: List<LikedBook> = emptyList(),
    val viewMode: ViewMode = ViewMode.GRID,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isEmpty: Boolean = false
)

class LikeViewModel : ViewModel() {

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
                // TODO: 실제 API 호출
                // val likedBooks = wishlistRepository.getLikedBooks()

                // 로딩 시뮬레이션
                delay(1000)

                // 임시 데이터
                val mockLikedBooks = getMockLikedBooks()

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    likedBooks = mockLikedBooks,
                    isEmpty = mockLikedBooks.isEmpty()
                )

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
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

    // 찜하기 토글
    fun toggleLike(bookId: Long) {
        viewModelScope.launch {
            try {
                // TODO: 실제 API 호출
                // val result = wishlistRepository.toggleWishlist(bookId)

                // UI 상태 업데이트
                val updatedBooks = _uiState.value.likedBooks.map { book ->
                    if (book.id == bookId) {
                        book.copy(isLiked = !book.isLiked)
                    } else {
                        book
                    }
                }.filter { it.isLiked } // 찜 해제된 책은 목록에서 제거

                _uiState.value = _uiState.value.copy(
                    likedBooks = updatedBooks,
                    isEmpty = updatedBooks.isEmpty()
                )

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "찜하기 처리 중 오류가 발생했습니다: ${e.message}"
                )
            }
        }
    }

    // 장바구니에 추가
    fun addToCart(bookId: Long) {
        viewModelScope.launch {
            try {
                // TODO: 실제 API 호출
                // cartRepository.addToCart(bookId)

                // 성공 메시지 표시 (선택사항)
                // _uiState.value = _uiState.value.copy(
                //     successMessage = "장바구니에 추가되었습니다"
                // )

            } catch (e: Exception) {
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
                // TODO: 실제 API 호출
                // wishlistRepository.clearAllWishlist()

                _uiState.value = _uiState.value.copy(
                    likedBooks = emptyList(),
                    isEmpty = true
                )

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "찜 목록 삭제 중 오류가 발생했습니다: ${e.message}"
                )
            }
        }
    }

    // 카테고리별 필터링
    fun filterByCategory(category: String) {
        viewModelScope.launch {
            try {
                // TODO: 실제 API 호출로 카테고리별 찜한 책 가져오기
                // val filteredBooks = wishlistRepository.getLikedBooksByCategory(category)

                // 임시로 현재 목록에서 필터링
                val allBooks = getMockLikedBooks()
                val filteredBooks = if (category.isEmpty()) {
                    allBooks
                } else {
                    allBooks.filter { it.category == category }
                }

                _uiState.value = _uiState.value.copy(
                    likedBooks = filteredBooks,
                    isEmpty = filteredBooks.isEmpty()
                )

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "필터링 중 오류가 발생했습니다: ${e.message}"
                )
            }
        }
    }

    // 정렬 옵션 적용
    fun sortBooks(sortType: LikeSortType) {
        val currentBooks = _uiState.value.likedBooks
        val sortedBooks = when (sortType) {
            LikeSortType.RECENTLY_ADDED -> currentBooks // 최근 찜한 순 (기본)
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

    // 에러 메시지 클리어
    fun clearErrorMessage() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    // 임시 데이터 생성
    private fun getMockLikedBooks(): List<LikedBook> {
        return listOf(
            LikedBook(
                id = 1,
                title = "그린지의 숲",
                author = "김미영",
                price = "18,000원",
                originalPrice = "20,000원",
                rating = 4.5f,
                reviewCount = 120,
                imageUrl = "https://image.yes24.com/goods/105773395/XL",
                category = "소설",
                description = "신비로운 숲의 이야기"
            ),
            LikedBook(
                id = 2,
                title = "상업의 가르침",
                author = "박지은",
                price = "16,500원",
                rating = 4.8f,
                reviewCount = 98,
                imageUrl = "https://image.yes24.com/goods/119304370/XL",
                category = "경제/경영",
                description = "성공적인 비즈니스의 원칙"
            ),
            LikedBook(
                id = 3,
                title = "경제의 미래",
                author = "이성호",
                price = "22,000원",
                rating = 4.2f,
                reviewCount = 156,
                imageUrl = "https://image.yes24.com/goods/108947759/XL",
                category = "경제/경영",
                description = "미래 경제 전망과 투자 전략"
            ),
            LikedBook(
                id = 4,
                title = "한국의 역사",
                author = "오현정",
                price = "25,000원",
                rating = 4.7f,
                reviewCount = 87,
                imageUrl = "https://image.yes24.com/goods/102341779/XL",
                category = "역사/문화",
                description = "우리나라 역사의 흐름"
            ),
            LikedBook(
                id = 5,
                title = "우주의 비밀",
                author = "최우진",
                price = "19,800원",
                rating = 4.4f,
                reviewCount = 112,
                imageUrl = "https://image.yes24.com/goods/106029656/XL",
                category = "과학",
                description = "우주의 신비로운 현상들"
            ),
            LikedBook(
                id = 6,
                title = "제주도의 사계절",
                author = "한송희",
                price = "17,500원",
                rating = 4.6f,
                reviewCount = 75,
                imageUrl = "https://image.yes24.com/goods/90604616/XL",
                category = "여행",
                description = "제주도의 아름다운 자연"
            )
        )
    }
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