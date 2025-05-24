package com.ssafy.readme.viewmodel

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ssafy.readme.R
import com.ssafy.readme.data.dto.Book
import com.ssafy.readme.data.dto.Category
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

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
    val id: Int,
    val title: String,
    val subtitle: String,
    val description: String,
    val imageRes: Int
)

class HomeViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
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

                // 실제로는 병렬로 API 호출
                delay(1000) // API 호출 시뮬레이션

                _uiState.value = _uiState.value.copy(
                    isLoading = false
                )

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "데이터를 불러오는 중 오류가 발생했습니다: ${e.message}"
                )
            }
        }
    }

    private suspend fun loadBestSellers() {
        try {
            // TODO: 실제 API 호출
            // val bestSellers = homeRepository.getBestSellers()

            // 임시 데이터
            val mockBestSellers = listOf(
                Book(
                    id = 1,
                    title = "그린처의 슴",
                    author = "김미영",
                    price = "18,000원",
                    imageUrl = "https://image.yes24.com/goods/105773395/XL",
                    category = "소설",
                    rating = 4.5f,
                    reviewCount = 127,
                    description = "흥미진진한 모험과 성장의 이야기"
                ),
                Book(
                    id = 2,
                    title = "당신의 가능성",
                    author = "박지은",
                    price = "16,500원",
                    imageUrl = "https://image.yes24.com/goods/119304370/XL",
                    category = "자기계발",
                    rating = 4.3f,
                    reviewCount = 89,
                    description = "삶을 변화시키는 자기계발의 핵심"
                ),
                Book(
                    id = 3,
                    title = "경제의 미래",
                    author = "이성호",
                    price = "22,000원",
                    imageUrl = "https://image.yes24.com/goods/108947759/XL",
                    category = "경제/경영",
                    rating = 4.7f,
                    reviewCount = 203,
                    description = "미래 경제 전망과 투자 전략"
                ),
                Book(
                    id = 4,
                    title = "디지털 혁신",
                    author = "최현우",
                    price = "19,800원",
                    imageUrl = "https://image.yes24.com/goods/106029656/XL",
                    category = "컴퓨터/IT",
                    rating = 4.2f,
                    reviewCount = 156,
                    description = "디지털 시대의 혁신과 기술"
                ),
                Book(
                    id = 5,
                    title = "심리학의 이해",
                    author = "정수민",
                    price = "17,500원",
                    imageUrl = "https://image.yes24.com/goods/102341779/XL",
                    category = "인문",
                    rating = 4.6f,
                    reviewCount = 98,
                    description = "인간 심리의 깊은 이해"
                )
            )

            _uiState.value = _uiState.value.copy(
                bestSellers = mockBestSellers
            )

        } catch (e: Exception) {
            throw Exception("베스트셀러 데이터 로드 실패: ${e.message}")
        }
    }

    private suspend fun loadTodayRecommendedBook() {
        try {
            // TODO: 실제 API 호출
            // val todayBook = homeRepository.getTodayRecommendedBook()

            // 오늘의 추천 책 (베스트셀러와는 별도)
            val mockTodayBook = Book(
                id = 99,
                title = "생각의 그림자",
                author = "김이산",
                price = "19,800원",
                imageUrl = "https://image.yes24.com/goods/90142166/XL",
                category = "철학",
                rating = 4.8f,
                reviewCount = 1298,
                description = "현대인들이 내적 성찰과 사유에 관한 중요성에 대해 다루고 있습니다. 우리는 매일 수많은 생각들을 하지만, 그것들이 얼마나 깊이 있는 사유인지는 잘 모르는 경우가 많습니다. AI와 디지털 혁명 속에서도 변하지 않는 사람의 본질인 생각하는 능력에 대해 집중적으로 조명합니다.",
                publisher = "민디북하우스",
                publishDate = "2023년 3월 15일",
                pageCount = 342
            )

            _uiState.value = _uiState.value.copy(
                todayRecommendedBook = mockTodayBook
            )

        } catch (e: Exception) {
            throw Exception("오늘의 추천 책 로드 실패: ${e.message}")
        }
    }

    private fun loadCategories() {
        val mockCategories = listOf(
            Category(
                1,
                "소설",
                R.drawable.novel,
                Color(0xFFEFF6FF)
            ),
            Category(
                2,
                "인문",
                R.drawable.humanities,
                Color(0xFFFAF5FF)
            ),
            Category(
                3,
                "건강",
                R.drawable.health,
                Color(0xFFF0FDF4)
            ),
            Category(
                4,
                "경제/경영",
                R.drawable.economy,
                Color(0xFFFFFBEB)
            ),
            Category(
                5,
                "자기계발",
                R.drawable.self_development,
                Color(0xFFFEF2F2)
            ),
            Category(
                6,
                "역사/문화",
                R.drawable.history,
                Color(0xFFFFF7ED)
            ),
            Category(
                7,
                "과학",
                R.drawable.science,
                Color(0xFFECFEFF)
            ),
            Category(
                8,
                "여행",
                R.drawable.travel,
                Color(0xFFECFDF5)
            ),
            Category(
                9,
                "컴퓨터/IT",
                R.drawable.it,
                Color(0xFFECFDF5)
            )
        )

        _uiState.value = _uiState.value.copy(
            categories = mockCategories
        )
    }

    private suspend fun loadTodayRecommendation() {
        try {
            // TODO: 실제 API 호출
            // val todayRecommendation = homeRepository.getTodayRecommendation()

            val mockTodayRecommendation = TodayRecommendation(
                id = 1,
                title = "오늘의 추천",
                subtitle = "새로운 세계로의 초대",
                description = "매일 새롭게 선별된 책들을 만나보세요",
                imageRes = com.ssafy.readme.R.drawable.today_recommend
            )

            _uiState.value = _uiState.value.copy(
                todayRecommendation = mockTodayRecommendation
            )

        } catch (e: Exception) {
            throw Exception("오늘의 추천 데이터 로드 실패: ${e.message}")
        }
    }

    // 베스트셀러 새로고침
    fun refreshBestSellers() {
        viewModelScope.launch {
            try {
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
        loadHomeData()
    }

    // 에러 메시지 클리어
    fun clearErrorMessage() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    // 특정 책을 찜하기 (베스트셀러용)
    fun toggleBookWishlist(bookId: Int) {
        viewModelScope.launch {
            try {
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
                val currentBook = _uiState.value.todayRecommendedBook
                if (currentBook != null) {
                    // TODO: 실제 API 호출
                    // wishlistRepository.toggleWishlist(currentBook.id)

                    val updatedBook = currentBook.copy(isWishlisted = !currentBook.isWishlisted)
                    _uiState.value = _uiState.value.copy(
                        todayRecommendedBook = updatedBook
                    )
                }

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "찜하기 처리 중 오류가 발생했습니다: ${e.message}"
                )
            }
        }
    }

    // 카테고리별 책 검색
    fun searchBooksByCategory(categoryId: Int) {
        viewModelScope.launch {
            try {
                // TODO: 카테고리별 책 검색 API 호출
                // val books = homeRepository.getBooksByCategory(categoryId)

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "카테고리 검색 중 오류가 발생했습니다: ${e.message}"
                )
            }
        }
    }
}