package com.ssafy.readme.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

// 검색 결과 데이터 클래스 (네트워크 이미지 포함)
data class SearchResult(
    val id: Int,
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
    val hasSearched: Boolean = false
)

class SearchViewModel : ViewModel() {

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
                _uiState.value = _uiState.value.copy(
                    errorMessage = "초기 데이터 로드 실패: ${e.message}"
                )
            }
        }
    }

    private suspend fun loadPopularSearches() {
        // TODO: 실제 API 호출
        // val popularSearches = searchRepository.getPopularSearches()

        val mockPopularSearches = listOf(
            "해리포터", "무라카미 하루키", "미스터리", "자기계발", "경제경영"
        )

        _uiState.value = _uiState.value.copy(
            popularSearches = mockPopularSearches
        )
    }

    private suspend fun loadRecentSearches() {
        // TODO: 로컬 저장소에서 최근 검색어 로드
        // val recentSearches = localRepository.getRecentSearches()

        val mockRecentSearches = listOf(
            "소설", "심리학", "데이터분석"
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

    // 검색 실행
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
                // TODO: 실제 검색 API 호출
                // val results = searchRepository.searchBooks(query)

                // 검색 지연 시뮬레이션
                delay(1000)

                // 임시 검색 결과
                val mockResults = getMockSearchResults().filter {
                    it.title.contains(query, ignoreCase = true) ||
                            it.author.contains(query, ignoreCase = true) ||
                            it.category.contains(query, ignoreCase = true)
                }

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    searchResults = mockResults
                )

                // 검색어를 최근 검색어에 추가
                addToRecentSearches(query)

            } catch (e: Exception) {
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
        // localRepository.saveRecentSearches(currentRecent)
    }

    // 최근 검색어 삭제
    fun removeRecentSearch(query: String) {
        val updatedRecent = _uiState.value.recentSearches.filter { it != query }
        _uiState.value = _uiState.value.copy(
            recentSearches = updatedRecent
        )

        // TODO: 로컬 저장소 업데이트
        // localRepository.saveRecentSearches(updatedRecent)
    }

    // 최근 검색어 전체 삭제
    fun clearRecentSearches() {
        _uiState.value = _uiState.value.copy(
            recentSearches = emptyList()
        )

        // TODO: 로컬 저장소 클리어
        // localRepository.clearRecentSearches()
    }

    // 찜하기 토글
    fun toggleWishlist(bookId: Int) {
        viewModelScope.launch {
            try {
                // TODO: 실제 API 호출
                // wishlistRepository.toggleWishlist(bookId)

                val updatedResults = _uiState.value.searchResults.map { result ->
                    if (result.id == bookId) {
                        result.copy(isWishlisted = !result.isWishlisted)
                    } else {
                        result
                    }
                }

                _uiState.value = _uiState.value.copy(
                    searchResults = updatedResults
                )

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "찜하기 처리 중 오류가 발생했습니다: ${e.message}"
                )
            }
        }
    }

    // 에러 메시지 클리어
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

    // 임시 검색 결과 데이터
    private fun getMockSearchResults(): List<SearchResult> {
        return listOf(
            SearchResult(
                id = 1,
                title = "해리 포터와 마법사의 돌",
                author = "J.K. 롤링",
                price = "15,000원",
                imageUrl = "https://image.yes24.com/goods/65656395/XL",
                rating = 4.8f,
                reviewCount = 1250,
                category = "소설",
                description = "마법사 해리 포터의 모험이 시작되는 첫 번째 이야기"
            ),
            SearchResult(
                id = 2,
                title = "해리 포터와 비밀의 방",
                author = "J.K. 롤링",
                price = "15,000원",
                imageUrl = "https://image.yes24.com/goods/65656396/XL",
                rating = 4.7f,
                reviewCount = 980,
                category = "소설",
                description = "호그와트에 숨겨진 비밀의 방을 둘러싼 모험"
            ),
            SearchResult(
                id = 3,
                title = "해변의 카프카",
                author = "무라카미 하루키",
                price = "16,500원",
                imageUrl = "https://image.yes24.com/goods/90604616/XL",
                rating = 4.5f,
                reviewCount = 756,
                category = "소설",
                description = "현실과 환상이 교차하는 신비로운 이야기"
            ),
            SearchResult(
                id = 4,
                title = "1984",
                author = "조지 오웰",
                price = "14,000원",
                imageUrl = "https://image.yes24.com/goods/90142166/XL",
                rating = 4.9f,
                reviewCount = 2340,
                category = "소설",
                description = "전체주의 사회를 그린 디스토피아 소설의 걸작"
            ),
            SearchResult(
                id = 5,
                title = "데미안",
                author = "헤르만 헤세",
                price = "13,500원",
                imageUrl = "https://image.yes24.com/goods/86932943/XL",
                rating = 4.6f,
                reviewCount = 1890,
                category = "소설",
                description = "성장과 자아 발견의 과정을 그린 성장소설"
            ),
            SearchResult(
                id = 6,
                title = "심리학 개론",
                author = "김영호",
                price = "25,000원",
                imageUrl = "https://image.yes24.com/goods/102341779/XL",
                rating = 4.3f,
                reviewCount = 432,
                category = "심리학",
                description = "인간 심리의 기초부터 응용까지 다룬 교과서"
            ),
            SearchResult(
                id = 7,
                title = "데이터 분석 입문",
                author = "박데이터",
                price = "28,000원",
                imageUrl = "https://image.yes24.com/goods/108947759/XL",
                rating = 4.4f,
                reviewCount = 567,
                category = "컴퓨터/IT",
                description = "파이썬을 활용한 데이터 분석 기초서"
            )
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