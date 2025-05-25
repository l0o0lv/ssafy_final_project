package com.ssafy.readme.viewmodel

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.util.Log
import com.ssafy.readme.R
import com.ssafy.readme.repository.BookRepository
import com.ssafy.readme.data.api.NetworkResult
import com.ssafy.readme.data.dto.BestSellerDto
import com.ssafy.readme.data.dto.RecommendBookDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val TAG = "HomeViewModel_Debug"

// Book 데이터 클래스 (HomeScreen에서 사용)
data class Book(
    val id: Long, // Int -> Long
    val title: String,
    val author: String,
    val price: String,
    val imageUrl: String,
    val category: String,
    val rating: Float,
    val reviewCount: Int,
    val description: String,
    val isWishlisted: Boolean = false,
    val publisher: String = "",
    val publishDate: String = "",
    val pageCount: Int = 0
)

// Category 데이터 클래스
data class Category(
    val id: Int, // ID 필드 추가
    val name: String,
    val iconRes: Int,
    val backgroundColor: Color
)

// 홈 화면 UI 상태
data class HomeUiState(
    val isLoading: Boolean = false,
    val bestSellers: List<Book> = emptyList(),
    val categories: List<Category> = emptyList(),
    val todayRecommendation: TodayRecommendation? = null,
    val todayRecommendedBook: Book? = null, // 오늘의 추천 책 추가
    val errorMessage: String? = null
)

// 오늘의 추천 배너 데이터 클래스
data class TodayRecommendation(
    val id: Long, // Int -> Long
    val title: String,
    val subtitle: String,
    val description: String,
    val imageRes: Int
)

class HomeViewModel(
    private val bookRepository: BookRepository = BookRepository(),
    private val context: Context? = null
) : ViewModel() {

    private val userManager = context?.let {
        com.ssafy.readme.data.local.UserManager(it)
    }

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        Log.d(TAG, "HomeViewModel 초기화됨")
        loadHomeData()
    }

    private fun loadHomeData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            try {
                // 동시에 모든 데이터 로드
                loadBestSellers()
                loadCategories()
                loadTodayRecommendation()
                loadTodayRecommendedBook() // 오늘의 추천 책 로드 추가

                _uiState.value = _uiState.value.copy(
                    isLoading = false
                )

            } catch (e: Exception) {
                Log.e(TAG, "홈 데이터 로드 실패: ${e.message}")
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "데이터를 불러오는 중 오류가 발생했습니다: ${e.message}"
                )
            }
        }
    }

    private suspend fun loadBestSellers() {
        try {
            Log.d(TAG, "베스트셀러 API 호출 시작")

            // 실제 API 호출
            val result = bookRepository.getBestSellers()

            when (result) {
                is NetworkResult.Success -> {
                    Log.d(TAG, "베스트셀러 API 성공: ${result.data.size}개")
                    val bestSellers = result.data.map { it.toBookModel() }
                    _uiState.value = _uiState.value.copy(bestSellers = bestSellers)
                }

                is NetworkResult.Error -> {
                    Log.e(TAG, "베스트셀러 API 실패: ${result.message}")

                }

                is NetworkResult.Loading -> {
                    Log.d(TAG, "베스트셀러 API 로딩 중")
                }
            }

        } catch (e: Exception) {
            Log.e(TAG, "베스트셀러 로드 실패 - 목 데이터로 폴백: ${e.message}")
        }
    }


    private suspend fun loadTodayRecommendedBook() {
        try {
            // SharedPreferences에서 사용자 ID 가져오기
            val userId = userManager?.getUserId()

            if (userId != null) {
                Log.d(TAG, "오늘의 추천 API 호출 시작: userId=$userId")

                // 실제 API 호출
                val result = bookRepository.getTodayRecommendBook(userId)

                when (result) {
                    is NetworkResult.Success -> {
                        Log.d(TAG, "오늘의 추천 API 성공: ${result.data.title}")
                        val todayBook = result.data.toBookModel()
                        _uiState.value = _uiState.value.copy(todayRecommendedBook = todayBook)
                    }

                    is NetworkResult.Error -> {
                        Log.e(TAG, "오늘의 추천 API 실패: ${result.message}")


                    }

                    is NetworkResult.Loading -> {
                        Log.d(TAG, "오늘의 추천 API 로딩 중")
                    }
                }
            } else {
                Log.d(TAG, "사용자 ID가 없음 - 목 데이터 사용")

            }

        } catch (e: Exception) {
            Log.e(TAG, "오늘의 추천 로드 실패 - 목 데이터로 폴백: ${e.message}")

        }
    }

    // 오늘의 추천 도서 찜하기 상태 업데이트 (외부에서 호출)
    fun updateTodayBookLikeState(isLiked: Boolean) {
        viewModelScope.launch {
            val currentBook = _uiState.value.todayRecommendedBook
            if (currentBook != null && currentBook.isWishlisted != isLiked) {
                Log.d(TAG, "오늘의 추천 도서 찜하기 상태 동기화: ${currentBook.isWishlisted} -> $isLiked")

                val updatedBook = currentBook.copy(isWishlisted = isLiked)
                _uiState.value = _uiState.value.copy(todayRecommendedBook = updatedBook)
            }
        }
    }


    private fun loadCategories() {
        val categories = listOf(
            Category(
                id = 1,
                name = "소설",
                iconRes = R.drawable.novel,
                backgroundColor = Color(0xFFE3F2FD)
            ),
            Category(
                id = 2,
                name = "인문",
                iconRes = R.drawable.humanities,
                backgroundColor = Color(0xFFE0F2F1)
            ),
            Category(
                id = 3,
                name = "건강",
                iconRes = R.drawable.health,
                backgroundColor = Color(0xFFE8F5E8)
            ),
            Category(
                id = 4,
                name = "경제/경영",
                iconRes = R.drawable.economy,
                backgroundColor = Color(0xFFE8F5E8)
            ),
            Category(
                id = 5,
                name = "자기계발",
                iconRes = R.drawable.self_development,
                backgroundColor = Color(0xFFFFF3E0)
            ),


            Category(
                id = 6,
                name = "역사/문화",
                iconRes = R.drawable.history,
                backgroundColor = Color(0xFFFFF8E1)
            ),
            Category(
                id = 7,
                name = "과학",
                iconRes = R.drawable.science,
                backgroundColor = Color(0xFFE1F5FE)
            ),
            Category(
                id = 8,
                name = "여행",
                iconRes = R.drawable.travel,
                backgroundColor = Color(0xFFFCE4EC)
            ),
            Category(
                id = 9,
                name = "컴퓨터/IT",
                iconRes = R.drawable.it,
                backgroundColor = Color(0xFFF3E5F5)
            )

        )

        _uiState.value = _uiState.value.copy(
            categories = categories
        )
    }

    private fun loadTodayRecommendation() {
        try {


            val TodayRecommendation = TodayRecommendation(
                id = 1L,
                title = "오늘의 추천",
                subtitle = "새로운 세계로의 초대",
                description = "매일 새롭게 선별된 책들을 만나보세요",
                imageRes = R.drawable.today_recommend
            )

            _uiState.value = _uiState.value.copy(
                todayRecommendation = TodayRecommendation
            )

        } catch (e: Exception) {
            throw Exception("오늘의 추천 데이터 로드 실패: ${e.message}")
        }
    }

    // 베스트셀러 새로고침
    fun refreshBestSellers() {
        viewModelScope.launch {
            try {
                Log.d(TAG, "베스트셀러 새로고침 시작")
                loadBestSellers()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "베스트셀러 새로고침 실패: ${e.message}"
                )
            }
        }
    }

    // 전체 데이터 새로고침
    fun refreshHomeData() {
        Log.d(TAG, "홈 데이터 전체 새로고침")
        loadHomeData()
    }

    // 에러 메시지 클리어
    fun clearErrorMessage() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    // 특정 책을 찜하기 (베스트셀러용)
    fun toggleBookWishlist(bookId: Long) { // Int -> Long
        viewModelScope.launch {
            try {
                Log.d(TAG, "찜하기 토글: bookId=$bookId")

                // TODO: 실제 API 호출
                // wishlistRepository.toggleWishlist(bookId)

                // 임시로 UI 상태 업데이트 (실제로는 서버 응답 후 업데이트)
                val updatedBooks = _uiState.value.bestSellers.map { book ->
                    if (book.id == bookId) {
                        book.copy(isWishlisted = !book.isWishlisted)
                    } else {
                        book
                    }
                }

                _uiState.value = _uiState.value.copy(
                    bestSellers = updatedBooks
                )

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "찜하기 처리 중 오류가 발생했습니다: ${e.message}"
                )
            }
        }
    }


    // 오늘의 추천 책 찜하기
    fun toggleTodayBookWishlist() {
        viewModelScope.launch {
            try {
                val currentBook = _uiState.value.todayRecommendedBook ?: return@launch
                val currentState = currentBook.isWishlisted

                Log.d(TAG, "오늘의 추천 도서 찜하기 토글: $currentState -> ${!currentState}")

                // UI 상태만 즉시 업데이트 (실제 API는 LikeViewModel에서 처리)
                val updatedBook = currentBook.copy(isWishlisted = !currentState)
                _uiState.value = _uiState.value.copy(todayRecommendedBook = updatedBook)

            } catch (e: Exception) {
                Log.e(TAG, "오늘의 추천 도서 찜하기 처리 중 오류: ${e.message}")
                _uiState.value = _uiState.value.copy(
                    errorMessage = "찜하기 처리 중 오류가 발생했습니다: ${e.message}"
                )
            }
        }
    }

    // 카테고리별 책 검색
    fun searchBooksByCategory(categoryId: Long) { // Int -> Long
        viewModelScope.launch {
            try {
                Log.d(TAG, "카테고리별 검색: categoryId=$categoryId")

                // TODO: 카테고리별 책 검색 API 호출
                // val books = homeRepository.getBooksByCategory(categoryId)

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "카테고리 검색 중 오류가 발생했습니다: ${e.message}"
                )
            }
        }
    }

    // DTO를 도메인 모델로 변환하는 확장 함수들
    private fun BestSellerDto.toBookModel(): Book {
        return Book(
            id = this.bookId,
            title = this.title,
            author = this.author,
            price = "${this.salePrice}원",
            imageUrl = this.imgUrl,
            category = "", // API에서 제공하지 않음
            rating = this.averageRating,
            reviewCount = 0, // API에서 제공하지 않음 (필요시 별도 API 호출)
            description = "", // API에서 제공하지 않음
            isWishlisted = false, // 기본값 (찜 상태는 별도 확인 필요)
            publisher = "", // API에서 제공하지 않음
            publishDate = "", // API에서 제공하지 않음
            pageCount = 0 // API에서 제공하지 않음
        )
    }

    private fun RecommendBookDto.toBookModel(): Book {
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
            price = "${this.salePrice}원", // salePrice 사용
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