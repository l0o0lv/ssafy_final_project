package com.ssafy.readme.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ssafy.readme.data.api.NetworkResult
import com.ssafy.readme.data.local.UserManager
import com.ssafy.readme.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val TAG = "ProfileEditViewModel"

// 프로필 수정 화면 UI 상태
data class ProfileEditUiState(
    val name: String = "",
    val password: String = "",
    val address: String = "",
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class ProfileEditViewModel(
    private val context: Context? = null,
    private val userRepository: UserRepository = UserRepository()
) : ViewModel() {

    private val userManager = context?.let { UserManager(it) }
    private val _uiState = MutableStateFlow(ProfileEditUiState())
    val uiState: StateFlow<ProfileEditUiState> = _uiState.asStateFlow()

    init {
        loadCurrentUserInfo()
    }

    // 현재 사용자 정보 로드 (이름과 주소 미리 채우기)
    private fun loadCurrentUserInfo() {
        viewModelScope.launch {
            try {
                val userId = userManager?.getUserId()
                if (userId != null) {
                    Log.d(TAG, "현재 사용자 정보 로드: userId=$userId")

                    val result = userRepository.getUserInfo(userId)
                    when (result) {
                        is NetworkResult.Success -> {
                            Log.d(TAG, "사용자 정보 로드 성공: ${result.data}")
                            _uiState.value = _uiState.value.copy(
                                name = result.data.name,
                                address = result.data.address ?: ""
                            )
                        }
                        is NetworkResult.Error -> {
                            Log.e(TAG, "사용자 정보 로드 실패: ${result.message}")
                        }
                        is NetworkResult.Loading -> {
                            Log.d(TAG, "사용자 정보 로딩 중")
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "사용자 정보 로드 중 오류: ${e.message}")
            }
        }
    }

    // 이름 업데이트
    fun updateName(name: String) {
        _uiState.value = _uiState.value.copy(name = name)
    }

    // 비밀번호 업데이트
    fun updatePassword(password: String) {
        _uiState.value = _uiState.value.copy(password = password)
    }

    // 주소 업데이트
    fun updateAddress(address: String) {
        _uiState.value = _uiState.value.copy(address = address)
    }

    // 비밀번호 표시/숨김 토글
    fun togglePasswordVisibility() {
        _uiState.value = _uiState.value.copy(
            isPasswordVisible = !_uiState.value.isPasswordVisible
        )
    }

    // 프로필 업데이트
    fun updateProfile() {
        viewModelScope.launch {
            val currentState = _uiState.value

            // 입력 검증
            if (currentState.name.isBlank()) {
                _uiState.value = currentState.copy(
                    errorMessage = "이름을 입력해주세요."
                )
                return@launch
            }

            _uiState.value = currentState.copy(
                isLoading = true,
                errorMessage = null,
                successMessage = null
            )

            try {
                val userId = userManager?.getUserId()
                if (userId == null) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "로그인이 필요합니다."
                    )
                    return@launch
                }

                Log.d(TAG, "프로필 수정 API 호출: userId=$userId")

                // API 호출 데이터 준비
                val updateData = mapOf(
                    "name" to currentState.name,
                    "address" to currentState.address
                ).let { data ->
                    // 비밀번호가 입력된 경우에만 추가
                    if (currentState.password.isNotBlank()) {
                        data + ("password" to currentState.password)
                    } else {
                        data
                    }
                }

                Log.d(TAG, "수정할 데이터: $updateData")

                val result = userRepository.updateUserProfile(userId, updateData)

                when (result) {
                    is NetworkResult.Success -> {
                        Log.d(TAG, "프로필 수정 성공: ${result.data}")
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            successMessage = "프로필이 성공적으로 수정되었습니다.",
                            password = "" // 비밀번호 필드 클리어
                        )
                        // 성공 메시지는 UI에서 LaunchedEffect로 처리하므로
                        // 여기서는 상태만 업데이트
                    }
                    is NetworkResult.Error -> {
                        Log.e(TAG, "프로필 수정 실패: ${result.message}")
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = result.message
                        )
                    }
                    is NetworkResult.Loading -> {
                        Log.d(TAG, "프로필 수정 중...")
                    }
                }

            } catch (e: Exception) {
                Log.e(TAG, "프로필 수정 중 오류: ${e.message}")
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "프로필 수정 중 오류가 발생했습니다: ${e.message}"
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
}