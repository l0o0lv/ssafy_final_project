package com.ssafy.readme.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import com.ssafy.readme.data.api.NetworkResult
import com.ssafy.readme.data.dto.CategoryBookDto
import com.ssafy.readme.data.local.UserManager
import com.ssafy.readme.repository.BookLikeRepository
import com.ssafy.readme.repository.BookRepository
import com.ssafy.readme.repository.toBookModel // BookRepository의 확장 함수 import

private const val TAG = "SearchViewModel_Debug"

// 검색 결과 데이터 클래스 (API 응답에 맞게 수정)
data class SearchResult(
    val id: Long, // Int -> Long으로 변경
    val title: String,
    val author: String,
    val price: String,
    val imageUrl: String,
    val rating: Float = 0f,
    val reviewCount: Int = 0,
    val category: String = "",
    val description: String = "",
    val isWishlisted: Boolean = false
)

// 검색 화면 UI 상태
data class SearchUiState(
    val searchQuery: String = "",
    val searchResults: List<SearchResult> = emptyList(),
    val recentSearches: List<String> = emptyList(),
    val popularSearches: List<String> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val hasSearched: Boolean = false
)

class SearchViewModel(
    private val context: Context? = null
) : ViewModel() {

    private val bookRepository = BookRepository() // BookRepository 사용
    private val bookLikeRepository = BookLikeRepository()
    private val userManager = context?.let { UserManager(it) }

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            try {
                // 인기 검색어와 최근 검색어 로드
                loadPopularSearches()
                loadRecentSearches()
            } catch (e: Exception) {
                Log.e(TAG, "초기 데이터 로드 실패: ${e.message}")
                _uiState.value = _uiState.value.copy(
                    errorMessage = "초기 데이터 로드 실패: ${e.message}"
                )
            }
        }
    }

    private suspend fun loadPopularSearches() {
        // TODO: 실제 인기 검색어 API 호출
        // val popularSearches = bookRepository.getPopularSearches()

        val mockPopularSearches = listOf(
            "소설", "자기계발", "경제경영", "과학", "역사", "심리학"
        )

        _uiState.value = _uiState.value.copy(
            popularSearches = mockPopularSearches
        )
    }

    private suspend fun loadRecentSearches() {
        // TODO: 로컬 저장소에서 최근 검색어 로드
        // SharedPreferences나 Room DB 사용
        val mockRecentSearches = listOf(
            "해리포터", "무라카미", "데이터분석"
        )

        _uiState.value = _uiState.value.copy(
            recentSearches = mockRecentSearches
        )
    }

    // 검색어 업데이트
    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(
            searchQuery = query,
            errorMessage = null
        )
    }

    // 검색 실행 (BookRepository 사용)
    fun search(query: String = _uiState.value.searchQuery) {
        if (query.isBlank()) {
            _uiState.value = _uiState.value.copy(
                searchResults = emptyList(),
                hasSearched = false
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                hasSearched = true
            )

            try {
                Log.d(TAG, "검색 API 호출 시작: keyword=$query")

                val result = bookRepository.searchBooks(query) // BookRepository의 검색 메서드 사용

                when (result) {
                    is NetworkResult.Success -> {
                        Log.d(TAG, "검색 API 성공: ${result.data.size}개 결과")

                        // BookRepository의 확장 함수 사용
                        val searchResults = result.data.map { categoryDto ->
                            val book = categoryDto.toBookModel() // BookRepository의 확장 함수 사용
                            book.toSearchResult() // SearchResult로 변환
                        }

                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            searchResults = searchResults
                        )

                        // 검색어를 최근 검색어에 추가
                        addToRecentSearches(query)
                    }
                    is NetworkResult.Error -> {
                        Log.e(TAG, "검색 API 실패: ${result.message}")
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            searchResults = emptyList(),
                            errorMessage = result.message
                        )
                    }
                    is NetworkResult.Loading -> {
                        Log.d(TAG, "검색 API 로딩 중")
                    }
                }

            } catch (e: Exception) {
                Log.e(TAG, "검색 실행 중 오류: ${e.message}")
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "검색 중 오류가 발생했습니다: ${e.message}"
                )
            }
        }
    }

    // 검색어 클리어
    fun clearSearchQuery() {
        _uiState.value = _uiState.value.copy(
            searchQuery = "",
            searchResults = emptyList(),
            hasSearched = false,
            errorMessage = null
        )
    }

    // 최근 검색어에 추가
    private fun addToRecentSearches(query: String) {
        val currentRecent = _uiState.value.recentSearches.toMutableList()

        // 중복 제거
        currentRecent.remove(query)
        // 맨 앞에 추가
        currentRecent.add(0, query)
        // 최대 10개까지만 유지
        if (currentRecent.size > 10) {
            currentRecent.removeAt(currentRecent.size - 1)
        }

        _uiState.value = _uiState.value.copy(
            recentSearches = currentRecent
        )

        // TODO: 로컬 저장소에 저장
        // SharedPreferences에 저장하는 로직 추가
    }

    // 최근 검색어 삭제
    fun removeRecentSearch(query: String) {
        val updatedRecent = _uiState.value.recentSearches.filter { it != query }
        _uiState.value = _uiState.value.copy(
            recentSearches = updatedRecent
        )

        // TODO: 로컬 저장소 업데이트
    }

    // 최근 검색어 전체 삭제
    fun clearRecentSearches() {
        _uiState.value = _uiState.value.copy(
            recentSearches = emptyList()
        )

        // TODO: 로컬 저장소 클리어
    }

    // 찜하기 토글 (실제 API 호출)
    fun toggleWishlist(bookId: Long) {
        viewModelScope.launch {
            try {
                val userId = userManager?.getUserId()
                if (userId == null) {
                    Log.e(TAG, "사용자 ID를 찾을 수 없습니다")
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "로그인이 필요합니다"
                    )
                    return@launch
                }

                Log.d(TAG, "찜하기 토글 API 호출: bookId=$bookId, userId=$userId")

                // 현재 찜하기 상태 확인
                val currentResult = _uiState.value.searchResults.find { it.id == bookId }
                val isCurrentlyWishlisted = currentResult?.isWishlisted ?: false

                val result = if (isCurrentlyWishlisted) {
                    // 찜 해제
                    bookLikeRepository.removeBookLike(bookId, userId)
                } else {
                    // 찜 추가
                    bookLikeRepository.addBookLike(userId, bookId)
                }

                when (result) {
                    is NetworkResult.Success -> {
                        Log.d(TAG, "찜하기 토글 성공: ${result.data}")

                        // UI 상태 업데이트
                        val updatedResults = _uiState.value.searchResults.map { searchResult ->
                            if (searchResult.id == bookId) {
                                searchResult.copy(isWishlisted = !isCurrentlyWishlisted)
                            } else {
                                searchResult
                            }
                        }

                        _uiState.value = _uiState.value.copy(
                            searchResults = updatedResults,
                            successMessage = result.data
                        )
                    }
                    is NetworkResult.Error -> {
                        Log.e(TAG, "찜하기 토글 실패: ${result.message}")
                        _uiState.value = _uiState.value.copy(
                            errorMessage = result.message
                        )
                    }
                    is NetworkResult.Loading -> {
                        Log.d(TAG, "찜하기 토글 중...")
                    }
                }

            } catch (e: Exception) {
                Log.e(TAG, "찜하기 처리 중 오류: ${e.message}")
                _uiState.value = _uiState.value.copy(
                    errorMessage = "찜하기 처리 중 오류가 발생했습니다: ${e.message}"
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

    // 에러 메시지만 클리어 (기존 메서드 유지)
    fun clearErrorMessage() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    // 검색 필터 적용 (카테고리별)
    fun filterByCategory(category: String) {
        viewModelScope.launch {
            search(category)
        }
    }

    // 정렬 옵션 적용
    fun sortResults(sortType: SortType) {
        val currentResults = _uiState.value.searchResults
        val sortedResults = when (sortType) {
            SortType.RELEVANCE -> currentResults // 기본 관련도 순
            SortType.PRICE_LOW_TO_HIGH -> currentResults.sortedBy {
                it.price.replace("[^0-9]".toRegex(), "").toIntOrNull() ?: 0
            }
            SortType.PRICE_HIGH_TO_LOW -> currentResults.sortedByDescending {
                it.price.replace("[^0-9]".toRegex(), "").toIntOrNull() ?: 0
            }
            SortType.RATING -> currentResults.sortedByDescending { it.rating }
            SortType.REVIEW_COUNT -> currentResults.sortedByDescending { it.reviewCount }
        }

        _uiState.value = _uiState.value.copy(
            searchResults = sortedResults
        )
    }

    // Book 도메인 모델을 SearchResult로 변환하는 확장 함수
    private fun Book.toSearchResult(): SearchResult {
        return SearchResult(
            id = this.id,
            title = this.title,
            author = this.author,
            price = this.price,
            imageUrl = this.imageUrl,
            rating = this.rating,
            reviewCount = this.reviewCount,
            category = this.category,
            description = this.description,
            isWishlisted = this.isWishlisted
        )
    }
}

// 정렬 타입
enum class SortType {
    RELEVANCE,      // 관련도순
    PRICE_LOW_TO_HIGH,  // 가격 낮은순
    PRICE_HIGH_TO_LOW,  // 가격 높은순
    RATING,         // 평점순
    REVIEW_COUNT    // 리뷰수순
}