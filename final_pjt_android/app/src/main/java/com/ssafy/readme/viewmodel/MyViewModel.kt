package com.ssafy.readme.viewmodel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

// 사용자 정보 데이터 클래스
data class UserInfo(
    val id: Int,
    val name: String,
    val nickname: String,
    val email: String,
    val profileImageUrl: String
)

// 최근 주문 내역 데이터 클래스 (네트워크 이미지 포함)
data class RecentOrder(
    val id: Int,
    val date: String,
    val title: String,
    val price: String,
    val status: String,
    val imageUrl: String // 네트워크 이미지 URL (무조건 있음)
)

// 추천 상품 데이터 클래스 (네트워크 이미지 포함)
data class RecommendedBook(
    val id: Int,
    val title: String,
    val author: String,
    val price: String,
    val imageUrl: String // 네트워크 이미지 URL (무조건 있음)
)

// 마이페이지 화면 UI 상태
data class MyUiState(
    val userInfo: UserInfo? = null,
    val recentOrders: List<RecentOrder> = emptyList(),
    val recommendedBooks: List<RecommendedBook> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class MyViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(MyUiState())
    val uiState: StateFlow<MyUiState> = _uiState.asStateFlow()

    init {
        loadMyPageData()
    }

    private fun loadMyPageData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            try {
                // 병렬로 데이터 로드
                loadUserInfo()
                loadRecentOrders()
                loadRecommendedBooks()

                // 로딩 시뮬레이션
                delay(1000)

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

    private suspend fun loadUserInfo() {
        try {
            // TODO: 실제 API 호출
            // val userInfo = userRepository.getUserInfo()

            val mockUserInfo = UserInfo(
                id = 1,
                name = "이승훈 바보",
                nickname = "승훈이 책 벌레",
                email = "seunghun@example.com",
                profileImageUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150"
            )

            _uiState.value = _uiState.value.copy(
                userInfo = mockUserInfo
            )

        } catch (e: Exception) {
            throw Exception("사용자 정보 로드 실패: ${e.message}")
        }
    }

    private suspend fun loadRecentOrders() {
        try {
            // TODO: 실제 API 호출
            // val recentOrders = orderRepository.getRecentOrders()

            val mockRecentOrders = listOf(
                RecentOrder(
                    id = 1,
                    date = "2025.05.18",
                    title = "법칙의 힘에 사로잡히다",
                    price = "52,000원",
                    status = "배송중",
                    imageUrl = "https://image.yes24.com/goods/105773395/XL"
                ),
                RecentOrder(
                    id = 2,
                    date = "2025.05.10",
                    title = "마음의 정원",
                    price = "16,500원",
                    status = "배송완료",
                    imageUrl = "https://image.yes24.com/goods/119304370/XL"
                ),
                RecentOrder(
                    id = 3,
                    date = "2025.05.05",
                    title = "데이터 과학 입문",
                    price = "28,000원",
                    status = "배송완료",
                    imageUrl = "https://image.yes24.com/goods/108947759/XL"
                )
            )

            _uiState.value = _uiState.value.copy(
                recentOrders = mockRecentOrders
            )

        } catch (e: Exception) {
            throw Exception("최근 주문 내역 로드 실패: ${e.message}")
        }
    }

    private suspend fun loadRecommendedBooks() {
        try {
            // TODO: 실제 API 호출
            // val recommendedBooks = recommendationRepository.getRecommendedBooks()

            val mockRecommendedBooks = listOf(
                RecommendedBook(
                    id = 1,
                    title = "시은이의 미래 (경제의 미래)",
                    author = "김지원",
                    price = "22,000원",
                    imageUrl = "https://image.yes24.com/goods/102341779/XL"
                ),
                RecommendedBook(
                    id = 2,
                    title = "승훈이의 비밀 (우주의 비밀)",
                    author = "김지원",
                    price = "19,800원",
                    imageUrl = "https://image.yes24.com/goods/106029656/XL"
                ),
                RecommendedBook(
                    id = 3,
                    title = "퉁근이의 사계절 (제주도의 사계절)",
                    author = "김지원",
                    price = "17,500원",
                    imageUrl = "https://image.yes24.com/goods/90604616/XL"
                ),
                RecommendedBook(
                    id = 4,
                    title = "개발자의 길",
                    author = "김지원",
                    price = "25,000원",
                    imageUrl = "https://image.yes24.com/goods/108947760/XL"
                )
            )

            _uiState.value = _uiState.value.copy(
                recommendedBooks = mockRecommendedBooks
            )

        } catch (e: Exception) {
            throw Exception("추천 도서 로드 실패: ${e.message}")
        }
    }

    // 프로필 수정
    fun editProfile() {
        viewModelScope.launch {
            try {
                // TODO: 프로필 수정 화면으로 이동하는 로직

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "프로필 수정 중 오류가 발생했습니다: ${e.message}"
                )
            }
        }
    }

    // 로그아웃
    fun logout() {
        viewModelScope.launch {
            try {
                // TODO: 실제 로그아웃 API 호출
                // authRepository.logout()

                // 로그아웃 성공 시 로그인 화면으로 이동하는 로직은 UI에서 처리

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "로그아웃 중 오류가 발생했습니다: ${e.message}"
                )
            }
        }
    }

    // 데이터 새로고침
    fun refreshMyPageData() {
        loadMyPageData()
    }

    // 에러 메시지 클리어
    fun clearErrorMessage() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}