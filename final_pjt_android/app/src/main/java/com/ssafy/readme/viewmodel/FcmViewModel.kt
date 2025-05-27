package com.ssafy.readme.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ssafy.readme.data.api.NetworkResult
import com.ssafy.readme.data.local.UserManager
import com.ssafy.readme.repository.FcmRepository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val TAG = "FcmViewModel"

// FCM 관련 UI 상태
data class FcmUiState(
    val isSubscribed: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class FcmViewModel(private val context: Context) : ViewModel() {

    private val fcmRepository = FcmRepository()
    private val userManager = context?.let { UserManager(it) }

    private val _uiState = MutableStateFlow(FcmUiState())
    val uiState: StateFlow<FcmUiState> = _uiState.asStateFlow()

    /**
     * 특정 카테고리의 구독 상태 확인
     */
    fun checkSubscriptionStatus(category: ApiCategory) {
        viewModelScope.launch {
            val userId = userManager?.getUserId()
            if (userId == null) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "로그인이 필요합니다"
                )
                return@launch
            }

            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            try {
                when (val result = fcmRepository.getSubscriptionStatus(userId, category)) {
                    is NetworkResult.Success -> {
                        Log.d(TAG, "구독 상태 확인 성공: ${result.data}")
                        _uiState.value = _uiState.value.copy(
                            isSubscribed = result.data,
                            isLoading = false
                        )
                    }
                    is NetworkResult.Error -> {
                        Log.e(TAG, "구독 상태 확인 실패: ${result.message}")
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = result.message
                        )
                    }
                    is NetworkResult.Loading -> {
                        // 이미 로딩 상태 설정됨
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "구독 상태 확인 오류", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "구독 상태 확인 중 오류가 발생했습니다"
                )
            }
        }
    }

    /**
     * 카테고리 구독
     */
    fun subscribeToCategory(category: ApiCategory) {
        viewModelScope.launch {
            val userId = userManager?.getUserId()
            if (userId == null) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "로그인이 필요합니다"
                )
                return@launch
            }

            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                successMessage = null
            )

            try {
                when (val result = fcmRepository.subscribeToCategory(userId, category)) {
                    is NetworkResult.Success -> {
                        Log.d(TAG, "카테고리 구독 성공: ${category.displayName}")
                        _uiState.value = _uiState.value.copy(
                            isSubscribed = true,
                            isLoading = false,
                            successMessage = "${category.displayName} 카테고리 알림을 구독했습니다"
                        )
                    }
                    is NetworkResult.Error -> {
                        Log.e(TAG, "카테고리 구독 실패: ${result.message}")
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = "구독에 실패했습니다: ${result.message}"
                        )
                    }
                    is NetworkResult.Loading -> {
                        // 이미 로딩 상태 설정됨
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "카테고리 구독 오류", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "구독 중 오류가 발생했습니다"
                )
            }
        }
    }

    /**
     * 카테고리 구독 해제
     */
    fun unsubscribeFromCategory(category: ApiCategory) {
        viewModelScope.launch {
            val userId = userManager?.getUserId()
            if (userId == null) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "로그인이 필요합니다"
                )
                return@launch
            }

            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                successMessage = null
            )

            try {
                when (val result = fcmRepository.unsubscribeFromCategory(userId, category)) {
                    is NetworkResult.Success -> {
                        Log.d(TAG, "카테고리 구독 해제 성공: ${category.displayName}")
                        _uiState.value = _uiState.value.copy(
                            isSubscribed = false,
                            isLoading = false,
                            successMessage = "${category.displayName} 카테고리 알림 구독을 해제했습니다"
                        )
                    }
                    is NetworkResult.Error -> {
                        Log.e(TAG, "카테고리 구독 해제 실패: ${result.message}")
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = "구독 해제에 실패했습니다: ${result.message}"
                        )
                    }
                    is NetworkResult.Loading -> {
                        // 이미 로딩 상태 설정됨
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "카테고리 구독 해제 오류", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "구독 해제 중 오류가 발생했습니다"
                )
            }
        }
    }

    /**
     * FCM 토큰 초기화 (앱 시작 시 호출)
     */
    fun initializeFcmToken() {
        viewModelScope.launch {
            try {
                val token = fcmRepository.getFcmToken()
                Log.d(TAG, "FCM 토큰 초기화: $token")
                // 필요시 서버에 토큰 업로드 로직 추가
            } catch (e: Exception) {
                Log.e(TAG, "FCM 토큰 초기화 실패", e)
            }
        }
    }

    /**
     * 에러 메시지 클리어
     */
    fun clearErrorMessage() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    /**
     * 성공 메시지 클리어
     */
    fun clearSuccessMessage() {
        _uiState.value = _uiState.value.copy(successMessage = null)
    }

    /**
     * 전체 상태 초기화
     */
    fun clearMessages() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            successMessage = null
        )
    }
}