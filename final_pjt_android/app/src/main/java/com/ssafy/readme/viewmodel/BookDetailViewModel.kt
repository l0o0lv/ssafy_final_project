package com.ssafy.readme.viewmodel



import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

// 책 상세 정보 데이터 클래스
data class BookDetail(
    val id: Int,
    val title: String,
    val author: String,
    val rating: Float,
    val price: String,
    val originalPrice: String? = null,
    val description: String,
    val imageUrl: String, // 네트워크 이미지 URL
    val totalRating: Float = 4.5f,
    val ratingBreakdown: Map<Int, Int> = mapOf(),
    val isLiked: Boolean = false,
    val category: String = "",
    val isAvailable: Boolean = true
)

// 리뷰 데이터 클래스
data class ReviewDetail(
    val id: Int,
    val reviewer: String,
    val date: String,
    val rating: Int,
    val content: String
)

// 책 상세 화면 UI 상태
data class BookDetailUiState(
    val book: BookDetail? = null,
    val reviews: List<ReviewDetail> = emptyList(),
    val quantity: Int = 1,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class BookDetailViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(BookDetailUiState())
    val uiState: StateFlow<BookDetailUiState> = _uiState.asStateFlow()

    // 책 상세 정보 로드
    fun loadBookDetail(bookId: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            try {
                // TODO: 실제 API 호출
                // val bookDetail = bookRepository.getBookDetail(bookId)
                // val reviews = reviewRepository.getBookReviews(bookId)

                // 로딩 시뮬레이션
                delay(1000)

                // 임시 데이터
                val mockBook = getMockBookDetail(bookId)
                val mockReviews = getMockReviews()

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    book = mockBook,
                    reviews = mockReviews
                )

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "책 정보를 불러오는 중 오류가 발생했습니다: ${e.message}"
                )
            }
        }
    }

    // 수량 변경
    fun updateQuantity(newQuantity: Int) {
        if (newQuantity > 0) {
            _uiState.value = _uiState.value.copy(quantity = newQuantity)
        }
    }

    // 찜하기 토글
    fun toggleWishlist() {
        viewModelScope.launch {
            try {
                val currentBook = _uiState.value.book ?: return@launch

                // TODO: 실제 API 호출
                // val result = wishlistRepository.toggleWishlist(currentBook.id)

                // UI 상태 업데이트
                val updatedBook = currentBook.copy(isLiked = !currentBook.isLiked)
                _uiState.value = _uiState.value.copy(
                    book = updatedBook,
                    successMessage = if (updatedBook.isLiked) "찜 목록에 추가되었습니다" else "찜 목록에서 제거되었습니다"
                )

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "찜하기 처리 중 오류가 발생했습니다: ${e.message}"
                )
            }
        }
    }

    // 장바구니에 추가
    fun addToCart() {
        viewModelScope.launch {
            try {
                val currentBook = _uiState.value.book ?: return@launch
                val quantity = _uiState.value.quantity

                // TODO: 실제 API 호출
                // cartRepository.addToCart(currentBook.id, quantity)

                _uiState.value = _uiState.value.copy(
                    successMessage = "장바구니에 추가되었습니다"
                )

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "장바구니 추가 중 오류가 발생했습니다: ${e.message}"
                )
            }
        }
    }

    // 리뷰 작성
    fun submitReview(rating: Int, reviewText: String) {
        viewModelScope.launch {
            try {
                val currentBook = _uiState.value.book ?: return@launch

                // TODO: 실제 API 호출
                // val newReview = reviewRepository.submitReview(currentBook.id, rating, reviewText)

                // 임시로 새 리뷰 추가
                val newReview = ReviewDetail(
                    id = System.currentTimeMillis().toInt(),
                    reviewer = "나",
                    date = "2024.03.20",
                    rating = rating,
                    content = reviewText
                )

                val updatedReviews = listOf(newReview) + _uiState.value.reviews
                _uiState.value = _uiState.value.copy(
                    reviews = updatedReviews,
                    successMessage = "리뷰가 등록되었습니다"
                )

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "리뷰 등록 중 오류가 발생했습니다: ${e.message}"
                )
            }
        }
    }

    // 메시지 클리어
    fun clearMessage() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            successMessage = null
        )
    }

    // 임시 데이터 생성
    private fun getMockBookDetail(id: Int): BookDetail {
        val books = mapOf(
            1 to BookDetail(
                id = 1,
                title = "그린지의 숲",
                author = "김미영",
                rating = 4.5f,
                price = "18,000원",
                originalPrice = "20,000원",
                description = "신비로운 숲의 이야기. 이번에 새롭게 출간되는 소설로 현대인의 심리를 깊이 있게 다룬 작품입니다. 작가는 우리가 일상에서 느끼는 복잡한 감정들과 인간관계의 미묘한 변화를 섬세하게 그려냅니다.",
                imageUrl = "https://image.yes24.com/goods/105773395/XL",
                category = "소설",
                totalRating = 4.5f,
                ratingBreakdown = mapOf(5 to 72, 4 to 18, 3 to 7, 2 to 2, 1 to 1)
            ),
            2 to BookDetail(
                id = 2,
                title = "상업의 가르침",
                author = "박지은",
                rating = 4.8f,
                price = "16,500원",
                description = "성공적인 비즈니스의 원칙을 담은 경영서입니다. 실무진들의 실제 경험담과 함께 체계적인 경영 이론을 소개합니다.",
                imageUrl = "https://image.yes24.com/goods/119304370/XL",
                category = "경제/경영",
                totalRating = 4.8f,
                ratingBreakdown = mapOf(5 to 80, 4 to 15, 3 to 3, 2 to 1, 1 to 1)
            ),
            3 to BookDetail(
                id = 3,
                title = "경제의 미래",
                author = "이성호",
                rating = 4.2f,
                price = "22,000원",
                description = "미래 경제 전망과 투자 전략에 대한 전문가의 분석서입니다. 글로벌 경제 동향과 새로운 투자 기회를 제시합니다.",
                imageUrl = "https://image.yes24.com/goods/108947759/XL",
                category = "경제/경영",
                totalRating = 4.2f,
                ratingBreakdown = mapOf(5 to 45, 4 to 35, 3 to 15, 2 to 3, 1 to 2)
            )
        )

        return books[id] ?: books[1]!!
    }

    private fun getMockReviews(): List<ReviewDetail> {
        return listOf(
            ReviewDetail(
                id = 1,
                reviewer = "독서매니아",
                date = "2024.03.15",
                rating = 5,
                content = "정말 감동적인 소설이었습니다. 작가의 섬세한 심리 묘사가 인상적이고, 현대인의 고독감을 너무나 잘 표현했다고 생각합니다."
            ),
            ReviewDetail(
                id = 2,
                reviewer = "책사랑",
                date = "2024.03.12",
                rating = 4,
                content = "스토리 전개가 흥미롭고 몰입도가 높았습니다. 다만 중간 부분이 조금 늘어진다는 느낌이 있어서 별 하나 뺐습니다."
            ),
            ReviewDetail(
                id = 3,
                reviewer = "문학소녀",
                date = "2024.03.10",
                rating = 5,
                content = "올해 읽은 책 중에서 가장 좋았습니다. 캐릭터들이 너무 생생하고 현실적이어서 마치 실제 인물들을 보는 것 같았어요."
            )
        )
    }
}