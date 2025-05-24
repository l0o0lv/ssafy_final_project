package com.ssafy.readme.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import android.content.Context
import android.util.Log
import com.ssafy.readme.repository.UserRepository
import com.ssafy.readme.data.local.UserManager
import com.ssafy.readme.data.api.NetworkResult
import com.ssafy.readme.data.dto.OrderResponse
import com.ssafy.readme.data.dto.UserInfoResponse

private const val TAG = "MyViewModel_Debug"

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

class MyViewModel(
    private val context: Context? = null,
    private val userRepository: UserRepository = UserRepository()
) : ViewModel() {

    private val userManager = context?.let {
        Log.d(TAG, "UserManager 생성됨")
        UserManager(it)
    }

    private val _uiState = MutableStateFlow(MyUiState())
    val uiState: StateFlow<MyUiState> = _uiState.asStateFlow()

    init {
        Log.d(TAG, "MyViewModel 초기화됨")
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

                _uiState.value = _uiState.value.copy(
                    isLoading = false
                )

            } catch (e: Exception) {
                Log.e(TAG, "데이터 로드 실패: ${e.message}")
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "데이터를 불러오는 중 오류가 발생했습니다: ${e.message}"
                )
            }
        }
    }

    private suspend fun loadUserInfo() {
        try {
            // SharedPreferences에서 사용자 ID 가져오기
            val userId = userManager?.getUserId()
            Log.d(TAG, "저장된 사용자 ID: $userId")

            if (userId != null) {
                Log.d(TAG, "API로 사용자 정보 조회 시작: userId=$userId")

                // 실제 API 호출
                val result = userRepository.getUserInfo(userId)

                when (result) {
                    is NetworkResult.Success -> {
                        Log.d(TAG, "사용자 정보 API 성공: ${result.data}")
                        val userInfo = result.data.toDomainModel()
                        _uiState.value = _uiState.value.copy(userInfo = userInfo)
                    }
                    is NetworkResult.Error -> {
                        Log.e(TAG, "사용자 정보 API 실패: ${result.message}")
                        throw Exception(result.message)
                    }
                    is NetworkResult.Loading -> {
                        Log.d(TAG, "사용자 정보 API 로딩 중")
                    }
                }
            } else {
                Log.d(TAG, "사용자 ID가 없음 - 게스트 모드")
                // 사용자 ID가 없으면 게스트 데이터 사용
                val guestUserInfo = UserInfo(
                    id = 0,
                    name = "게스트",
                    nickname = "게스트",
                    email = "guest@example.com",
                    profileImageUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150"
                )
                _uiState.value = _uiState.value.copy(userInfo = guestUserInfo)
            }

        } catch (e: Exception) {
            Log.e(TAG, "사용자 정보 로드 실패 - 목 데이터로 폴백: ${e.message}")
            // API 실패 시 목 데이터로 폴백
            val mockUserInfo = UserInfo(
                id = 1,
                name = "사용자",
                nickname = "책 벌레",
                email = "user@example.com",
                profileImageUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150"
            )
            _uiState.value = _uiState.value.copy(userInfo = mockUserInfo)
        }
    }

    private suspend fun loadRecentOrders() {
        try {
            // SharedPreferences에서 사용자 ID 가져오기
            val userId = userManager?.getUserId()

            if (userId != null) {
                Log.d(TAG, "API로 주문 내역 조회 시작: userId=$userId")

                // 실제 API 호출
                val result = userRepository.getUserOrders(userId)

                when (result) {
                    is NetworkResult.Success -> {
                        Log.d(TAG, "주문 내역 API 성공: ${result.data.size}개")
                        val recentOrders = result.data.map { it.toDomainModel() }
                        _uiState.value = _uiState.value.copy(recentOrders = recentOrders)
                    }
                    is NetworkResult.Error -> {
                        Log.e(TAG, "주문 내역 API 실패: ${result.message}")
                        // API 실패 시 목 데이터로 폴백
                        loadMockRecentOrders()
                    }
                    is NetworkResult.Loading -> {
                        Log.d(TAG, "주문 내역 API 로딩 중")
                    }
                }
            } else {
                Log.d(TAG, "사용자 ID가 없음 - 빈 주문 내역")
                _uiState.value = _uiState.value.copy(recentOrders = emptyList())
            }

        } catch (e: Exception) {
            Log.e(TAG, "주문 내역 로드 실패 - 목 데이터로 폴백: ${e.message}")
            loadMockRecentOrders()
        }
    }

    // 목 데이터 로드 (API 실패 시 사용)
    private fun loadMockRecentOrders() {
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

        _uiState.value = _uiState.value.copy(recentOrders = mockRecentOrders)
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
                Log.d(TAG, "프로필 수정 요청")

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
                Log.d(TAG, "로그아웃 처리 시작")

                // UserManager를 통해 로그아웃 처리 (SharedPreferences 클리어)
                userManager?.logout()

                Log.d(TAG, "SharedPreferences 클리어 완료")

                // UI 상태 초기화
                _uiState.value = MyUiState()

                Log.d(TAG, "로그아웃 완료")

            } catch (e: Exception) {
                Log.e(TAG, "로그아웃 실패: ${e.message}")
                _uiState.value = _uiState.value.copy(
                    errorMessage = "로그아웃 중 오류가 발생했습니다: ${e.message}"
                )
            }
        }
    }

    // 데이터 새로고침
    fun refreshMyPageData() {
        Log.d(TAG, "데이터 새로고침 요청")
        loadMyPageData()
    }

    // 에러 메시지 클리어
    fun clearErrorMessage() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    // DTO를 도메인 모델로 변환하는 확장 함수들
    private fun UserInfoResponse.toDomainModel(): UserInfo {
        return UserInfo(
            id = this.id,
            name = this.name,
            nickname = this.name, // nickname이 별도로 없으면 name 사용
            email = this.email,
            profileImageUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150" // 기본 프로필 이미지
        )
    }

    private fun OrderResponse.toDomainModel(): RecentOrder {
        // 날짜 포맷 변환 (필요시)
        val formattedDate = try {
            // 서버에서 "2025-05-18" 형태로 오면 "2025.05.18"로 변환
            this.orderDate.replace("-", ".")
        } catch (e: Exception) {
            this.orderDate // 변환 실패 시 원본 사용
        }

        return RecentOrder(
            id = this.orderId,
            date = formattedDate,
            title = this.title,
            price = "${this.totalSalePrice}원",
            status = if (this.summary.contains("배송")) this.summary else "배송완료", // summary에서 상태 추정
            imageUrl = "https://image.yes24.com/goods/105773395/XL" // 기본 이미지 (실제로는 책 정보 API에서 가져와야 함)
        )
    }
}