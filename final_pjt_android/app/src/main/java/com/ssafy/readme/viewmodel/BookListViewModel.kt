package com.ssafy.readme.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

// 책 카테고리 데이터 클래스
data class BookCategory(
    val name: String,
    val isSelected: Boolean = false
)

// 책 아이템 데이터 클래스 (네트워크 이미지 포함)
data class BookItem(
    val id: Int,
    val title: String,
    val author: String,
    val publisher: String,
    val rating: Float,
    val price: String,
    val imageUrl: String, // 네트워크 이미지 URL (무조건 있음)
    val category: String,
    val reviewCount: Int = 0,
    val description: String = ""
)

// 정렬 타입
enum class BookSortType(val displayName: String) {
    LATEST("최신순"),
    POPULAR("인기순"),
    PRICE_LOW("가격 낮은순"),
    PRICE_HIGH("가격 높은순")
}

// 책 목록 화면 UI 상태
data class BookListUiState(
    val categoryName: String = "",
    val books: List<BookItem> = emptyList(),
    val categories: List<BookCategory> = emptyList(),
    val selectedSortType: BookSortType = BookSortType.LATEST,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class BookListViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(BookListUiState())
    val uiState: StateFlow<BookListUiState> = _uiState.asStateFlow()

    fun loadBooksByCategory(categoryName: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                categoryName = categoryName,
                errorMessage = null
            )

            try {
                // 정렬 카테고리 로드
                loadSortCategories()

                // 해당 카테고리의 책 목록 로드
                loadBooks(categoryName)

                // 로딩 시뮬레이션
                delay(1000)

                _uiState.value = _uiState.value.copy(
                    isLoading = false
                )

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "책 목록을 불러오는 중 오류가 발생했습니다: ${e.message}"
                )
            }
        }
    }

    private fun loadSortCategories() {
        val categories = BookSortType.values().map { sortType ->
            BookCategory(
                name = sortType.displayName,
                isSelected = sortType == _uiState.value.selectedSortType
            )
        }

        _uiState.value = _uiState.value.copy(
            categories = categories
        )
    }

    private suspend fun loadBooks(categoryName: String) {
        try {
            // TODO: 실제 API 호출
            // val books = bookRepository.getBooksByCategory(categoryName)

            // 임시 데이터 (카테고리별로 다른 데이터)
            val mockBooks = when (categoryName) {
                "소설" -> getMockNovelBooks()
                "경제/경영" -> getMockBusinessBooks()
                "자기계발" -> getMockSelfDevelopmentBooks()
                "컴퓨터/IT" -> getMockITBooks()
                else -> getMockGeneralBooks(categoryName)
            }

            _uiState.value = _uiState.value.copy(
                books = mockBooks
            )

        } catch (e: Exception) {
            throw Exception("책 목록 로드 실패: ${e.message}")
        }
    }

    // 정렬 변경
    fun changeSortType(sortTypeName: String) {
        val sortType = BookSortType.values().find { it.displayName == sortTypeName } ?: BookSortType.LATEST

        _uiState.value = _uiState.value.copy(
            selectedSortType = sortType
        )

        // 카테고리 선택 상태 업데이트
        val updatedCategories = _uiState.value.categories.map { category ->
            category.copy(isSelected = category.name == sortTypeName)
        }

        _uiState.value = _uiState.value.copy(
            categories = updatedCategories
        )

        // 정렬 적용
        applySorting(sortType)
    }

    private fun applySorting(sortType: BookSortType) {
        val currentBooks = _uiState.value.books
        val sortedBooks = when (sortType) {
            BookSortType.LATEST -> currentBooks // 기본 순서 (최신순)
            BookSortType.POPULAR -> currentBooks.sortedByDescending { it.reviewCount }
            BookSortType.PRICE_LOW -> currentBooks.sortedBy {
                it.price.replace("[^0-9]".toRegex(), "").toIntOrNull() ?: 0
            }
            BookSortType.PRICE_HIGH -> currentBooks.sortedByDescending {
                it.price.replace("[^0-9]".toRegex(), "").toIntOrNull() ?: 0
            }
        }

        _uiState.value = _uiState.value.copy(
            books = sortedBooks
        )
    }

    // 새로고침
    fun refreshBooks() {
        loadBooksByCategory(_uiState.value.categoryName)
    }

    // 에러 메시지 클리어
    fun clearErrorMessage() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    // 카테고리별 임시 데이터
    private fun getMockNovelBooks(): List<BookItem> {
        return listOf(
            BookItem(
                id = 1,
                title = "그림자의 잔영: 기분",
                author = "김민수",
                publisher = "말리리",
                rating = 4.5f,
                price = "18,000원",
                imageUrl = "https://image.yes24.com/goods/105773395/XL",
                category = "소설",
                reviewCount = 127,
                description = "현대인의 내면을 그린 소설"
            ),
            BookItem(
                id = 2,
                title = "아이가 실거지 우리",
                author = "이혜연",
                publisher = "문학동네",
                rating = 4.0f,
                price = "16,500원",
                imageUrl = "https://image.yes24.com/goods/119304370/XL",
                category = "소설",
                reviewCount = 89,
                description = "가족의 의미를 되새기는 감동 소설"
            ),
            BookItem(
                id = 3,
                title = "민관갈리 정앙기",
                author = "최훈영",
                publisher = "창비",
                rating = 4.0f,
                price = "19,800원",
                imageUrl = "https://image.yes24.com/goods/108947759/XL",
                category = "소설",
                reviewCount = 156,
                description = "한국 현대사를 배경으로 한 대하소설"
            ),
            BookItem(
                id = 4,
                title = "호철설 외외: 역시 소설",
                author = "박영국",
                publisher = "민음사",
                rating = 4.2f,
                price = "22,000원",
                imageUrl = "https://image.yes24.com/goods/102341779/XL",
                category = "소설",
                reviewCount = 203,
                description = "SF와 판타지가 결합된 독특한 소설"
            )
        )
    }

    private fun getMockBusinessBooks(): List<BookItem> {
        return listOf(
            BookItem(
                id = 11,
                title = "경제학 원론",
                author = "김경제",
                publisher = "경제출판사",
                rating = 4.3f,
                price = "25,000원",
                imageUrl = "https://image.yes24.com/goods/106029656/XL",
                category = "경제/경영",
                reviewCount = 245,
                description = "경제학의 기초를 다지는 필수서"
            ),
            BookItem(
                id = 12,
                title = "마케팅 전략",
                author = "박마케팅",
                publisher = "비즈니스북",
                rating = 4.1f,
                price = "23,000원",
                imageUrl = "https://image.yes24.com/goods/90604616/XL",
                category = "경제/경영",
                reviewCount = 178,
                description = "디지털 시대의 마케팅 전략"
            )
        )
    }

    private fun getMockSelfDevelopmentBooks(): List<BookItem> {
        return listOf(
            BookItem(
                id = 21,
                title = "자기계발의 힘",
                author = "정성장",
                publisher = "성장출판사",
                rating = 4.4f,
                price = "17,000원",
                imageUrl = "https://image.yes24.com/goods/108947760/XL",
                category = "자기계발",
                reviewCount = 321,
                description = "진정한 자기계발의 방법"
            ),
            BookItem(
                id = 22,
                title = "습관의 과학",
                author = "이습관",
                publisher = "라이프북",
                rating = 4.6f,
                price = "19,500원",
                imageUrl = "https://image.yes24.com/goods/90142166/XL",
                category = "자기계발",
                reviewCount = 287,
                description = "좋은 습관을 만드는 과학적 방법"
            )
        )
    }

    private fun getMockITBooks(): List<BookItem> {
        return listOf(
            BookItem(
                id = 31,
                title = "프로그래밍 입문",
                author = "코드마스터",
                publisher = "테크출판사",
                rating = 4.2f,
                price = "28,000원",
                imageUrl = "https://image.yes24.com/goods/105773396/XL",
                category = "컴퓨터/IT",
                reviewCount = 156,
                description = "프로그래밍의 기초부터 응용까지"
            ),
            BookItem(
                id = 32,
                title = "데이터 과학",
                author = "데이터박사",
                publisher = "사이언스북",
                rating = 4.5f,
                price = "32,000원",
                imageUrl = "https://image.yes24.com/goods/108947761/XL",
                category = "컴퓨터/IT",
                reviewCount = 234,
                description = "데이터 과학의 모든 것"
            )
        )
    }

    private fun getMockGeneralBooks(categoryName: String): List<BookItem> {
        return listOf(
            BookItem(
                id = 100,
                title = "${categoryName} 관련 도서 1",
                author = "저자명",
                publisher = "출판사",
                rating = 4.0f,
                price = "20,000원",
                imageUrl = "https://image.yes24.com/goods/105773395/XL",
                category = categoryName,
                reviewCount = 100,
                description = "${categoryName} 분야의 전문서"
            ),
            BookItem(
                id = 101,
                title = "${categoryName} 관련 도서 2",
                author = "저자명2",
                publisher = "출판사2",
                rating = 4.2f,
                price = "22,000원",
                imageUrl = "https://image.yes24.com/goods/119304370/XL",
                category = categoryName,
                reviewCount = 150,
                description = "${categoryName} 분야의 심화서"
            )
        )
    }
}