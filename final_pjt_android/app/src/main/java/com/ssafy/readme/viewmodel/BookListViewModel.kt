package com.ssafy.readme.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ssafy.readme.data.api.NetworkResult
import com.ssafy.readme.repository.BookRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// API 카테고리 enum (ID 기반)
enum class ApiCategory(val id: Int, val displayName: String, val apiValue: String) {
    NOVEL(1, "소설", "NOVEL"),
    HUMANITIES(2, "인문", "HUMANITIES"),
    HEALTH(3, "건강", "HEALTH"),
    ECONOMY_MANAGEMENT(4, "경제/경영", "ECONOMY_MANAGEMENT"),
    SELF_IMPROVEMENT(5, "자기계발", "SELF_IMPROVEMENT"),
    HISTORY_CULTURE(6, "역사/문화", "HISTORY_CULTURE"),
    SCIENCE(7, "과학", "SCIENCE"),
    TRAVEL(8, "여행", "TRAVEL"),
    COMPUTER_IT(9, "컴퓨터/IT", "COMPUTER_IT");

    companion object {
        fun fromId(id: Int): ApiCategory? {
            return values().find { it.id == id }
        }

        fun fromDisplayName(displayName: String): ApiCategory? {
            return values().find { it.displayName == displayName }
        }
    }
}

// API 정렬 타입 enum
enum class ApiSortType(val displayName: String, val apiValue: String) {
    LATEST("최신순", "LATEST"),
    POPULAR("인기순", "POPULAR"),
    PRICE_LOW("가격 낮은순", "PRICE_LOW"),
    PRICE_HIGH("가격 높은순", "PRICE_HIGH");

    companion object {
        fun fromDisplayName(displayName: String): ApiSortType? {
            return values().find { it.displayName == displayName }
        }
    }
}

// 책 카테고리 데이터 클래스 (정렬용)
data class BookCategory(
    val name: String,
    val isSelected: Boolean = false
)

// 책 아이템 데이터 클래스
data class BookItem(
    val id: Long, // Long으로 변경
    val title: String,
    val author: String,
    val publisher: String = "", // 기본값 설정
    val rating: Float,
    val price: String,
    val imageUrl: String,
    val category: String,
    val reviewCount: Int = 0,
    val description: String = ""
)

// 책 목록 화면 UI 상태
data class BookListUiState(
    val categoryName: String = "",
    val books: List<BookItem> = emptyList(),
    val categories: List<BookCategory> = emptyList(),
    val selectedSortType: ApiSortType = ApiSortType.LATEST,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class BookListViewModel : ViewModel() {

    private val bookRepository = BookRepository()
    private val _uiState = MutableStateFlow(BookListUiState())
    val uiState: StateFlow<BookListUiState> = _uiState.asStateFlow()

    // 카테고리 ID로 로드하는 메서드 추가
    fun loadBooksByCategoryId(categoryId: Int) {
        viewModelScope.launch {
            val apiCategory = ApiCategory.fromId(categoryId)
            if (apiCategory == null) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "지원하지 않는 카테고리입니다"
                )
                return@launch
            }

            _uiState.value = _uiState.value.copy(
                isLoading = true,
                categoryName = apiCategory.displayName,
                errorMessage = null
            )

            try {
                // 정렬 카테고리 로드
                loadSortCategories()

                // 해당 카테고리의 책 목록 로드
                loadBooks(apiCategory.apiValue, _uiState.value.selectedSortType.apiValue)

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "책 목록을 불러오는 중 오류가 발생했습니다: ${e.message}"
                )
            }
        }
    }

    // 기존 메서드도 유지 (backward compatibility)
    fun loadBooksByCategory(categoryName: String) {
        val apiCategory = ApiCategory.fromDisplayName(categoryName)
        if (apiCategory != null) {
            loadBooksByCategoryId(apiCategory.id)
        } else {
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                errorMessage = "지원하지 않는 카테고리입니다: $categoryName"
            )
        }
    }

    private fun loadSortCategories() {
        val categories = ApiSortType.values().map { sortType ->
            BookCategory(
                name = sortType.displayName,
                isSelected = sortType == _uiState.value.selectedSortType
            )
        }

        _uiState.value = _uiState.value.copy(
            categories = categories
        )
    }

    private suspend fun loadBooks(categoryApiValue: String, sortType: String) {
        try {
            // API 호출
            val result = bookRepository.getBooksByCategory(categoryApiValue, sortType)

            when (result) {
                is NetworkResult.Success -> {
                    val books = result.data.map { dto ->
                        BookItem(
                            id = dto.bookId,
                            title = dto.title,
                            author = dto.author,
                            publisher = "", // API에서 제공하지 않음
                            rating = dto.averageRating,
                            price = "${dto.salePrice}원",
                            imageUrl = dto.imgUrl,
                            category = _uiState.value.categoryName,
                            reviewCount = 0, // API에서 제공하지 않음
                            description = "" // API에서 제공하지 않음
                        )
                    }

                    _uiState.value = _uiState.value.copy(
                        books = books,
                        isLoading = false
                    )
                }
                is NetworkResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = result.message
                    )
                }
                is NetworkResult.Loading -> {
                    // 이미 로딩 상태 처리됨
                }
            }

        } catch (e: Exception) {
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                errorMessage = "책 목록 로드 실패: ${e.message}"
            )
        }
    }

    // changeSortType 메서드 수정
    fun changeSortType(sortTypeName: String) {
        val sortType = ApiSortType.fromDisplayName(sortTypeName) ?: ApiSortType.LATEST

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

        // 현재 카테고리의 API 값으로 새로운 정렬로 다시 로드
        val currentCategoryName = _uiState.value.categoryName
        val apiCategory = ApiCategory.fromDisplayName(currentCategoryName)

        if (apiCategory != null) {
            viewModelScope.launch {
                _uiState.value = _uiState.value.copy(isLoading = true)
                loadBooks(apiCategory.apiValue, sortType.apiValue)
            }
        }
    }

    // 새로고침
    fun refreshBooks() {
        if (_uiState.value.categoryName.isNotBlank()) {
            loadBooksByCategory(_uiState.value.categoryName)
        }
    }

    // 에러 메시지 클리어
    fun clearErrorMessage() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}