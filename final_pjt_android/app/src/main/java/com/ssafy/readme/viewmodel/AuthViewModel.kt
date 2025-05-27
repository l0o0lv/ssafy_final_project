package com.ssafy.readme.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.ssafy.readme.repository.AuthRepository
import com.ssafy.readme.data.api.NetworkResult

import android.util.Log
import com.ssafy.readme.data.local.UserManager
import android.content.Context

private const val TAG = "AuthViewModel_Debug"

// 로그인 UI 상태
data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val isLoginSuccess: Boolean = false,
    val errorMessage: String? = null
)

// 회원가입 UI 상태
data class SignupUiState(
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val name: String = "",
    val phoneNumber: String = "",
    val address: String = "",
    val isPasswordVisible: Boolean = false,
    val isConfirmPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val isSignupSuccess: Boolean = false,
    val errorMessage: String? = null
)

class AuthViewModel(
    private val authRepository: AuthRepository = AuthRepository(),
    private val context: Context? = null // Context를 받아서 UserManager 사용
) : ViewModel() {

    private val userManager = context?.let {
        Log.d(TAG, "UserManager 생성됨 with context: $it")
        UserManager(it)
    }

    init {
        Log.d(TAG, "AuthViewModel 초기화됨")
        Log.d(TAG, "context: $context")
        Log.d(TAG, "userManager: $userManager")
    }

    private val _loginUiState = MutableStateFlow(LoginUiState())
    val loginUiState: StateFlow<LoginUiState> = _loginUiState.asStateFlow()

    private val _signupUiState = MutableStateFlow(SignupUiState())
    val signupUiState: StateFlow<SignupUiState> = _signupUiState.asStateFlow()

    // ================================
    // 로그인 관련 함수들
    // ================================

    fun updateLoginEmail(email: String) {
        _loginUiState.value = _loginUiState.value.copy(email = email)
    }

    fun updateLoginPassword(password: String) {
        _loginUiState.value = _loginUiState.value.copy(password = password)
    }

    fun toggleLoginPasswordVisibility() {
        _loginUiState.value = _loginUiState.value.copy(
            isPasswordVisible = !_loginUiState.value.isPasswordVisible
        )
    }

    fun login() {
        viewModelScope.launch {
            val currentState = _loginUiState.value

            // 입력 검증
            if (currentState.email.isBlank() || currentState.password.isBlank()) {
                _loginUiState.value = currentState.copy(
                    errorMessage = "이메일과 비밀번호를 입력해주세요"
                )
                return@launch
            }

            _loginUiState.value = currentState.copy(
                isLoading = true,
                errorMessage = null
            )

            val result = authRepository.login(
                email = currentState.email,
                password = currentState.password
            )

            when (result) {
                is NetworkResult.Success -> {
                    // result.data는 이제 LoginResponse (사용자 정보)
                    val userInfo = result.data
                    Log.d(TAG, "login success: 사용자 ID=${userInfo.id}, 이름=${userInfo.name}")

                    // 사용자 ID만 SharedPreferences에 저장
                    if (userManager != null) {
                        Log.d(TAG, "UserManager로 사용자 ID 저장 시도: ${userInfo.id}")
                        userManager.saveUserId(userInfo.id)
                    } else {
                        Log.e(TAG, "UserManager가 null입니다!")
                    }

                    _loginUiState.value = currentState.copy(
                        isLoading = false,
                        isLoginSuccess = true
                    )
                }

                is NetworkResult.Error -> {
                    _loginUiState.value = currentState.copy(
                        isLoading = false,
                        errorMessage = result.message
                    )
                }

                is NetworkResult.Loading -> {
                    // 이미 로딩 상태 설정됨
                }
            }
        }
    }

    // AuthViewModel.kt에 추가할 메서드들

    // Google 로그인
    fun googleLogin(idToken: String) {
        viewModelScope.launch {
            val currentState = _loginUiState.value

            Log.d(TAG, "googleLogin 시작: idToken 길이 = ${idToken.length}")

            _loginUiState.value = currentState.copy(
                isLoading = true,
                errorMessage = null
            )

            val result = authRepository.googleLogin(idToken)

            when (result) {
                is NetworkResult.Success -> {
                    // result.data는 GoogleLoginResponse
                    val userInfo = result.data
                    Log.d(TAG, "Google login success: 사용자 ID=${userInfo.id}, 이름=${userInfo.name}")

                    // 사용자 ID를 SharedPreferences에 저장
                    if (userManager != null) {
                        Log.d(TAG, "UserManager로 사용자 ID 저장 시도: ${userInfo.id}")
                        userManager.saveUserId(userInfo.id)
                    } else {
                        Log.e(TAG, "UserManager가 null입니다!")
                    }

                    _loginUiState.value = currentState.copy(
                        isLoading = false,
                        isLoginSuccess = true
                    )
                }

                is NetworkResult.Error -> {
                    Log.e(TAG, "Google login failed: ${result.message}")
                    _loginUiState.value = currentState.copy(
                        isLoading = false,
                        errorMessage = result.message
                    )
                }

                is NetworkResult.Loading -> {
                    // 이미 로딩 상태 설정됨
                }
            }
        }
    }

    fun clearLoginError() {
        _loginUiState.value = _loginUiState.value.copy(errorMessage = null)
    }

    // ================================
    // 회원가입 관련 함수들
    // ================================

    fun updateSignupEmail(email: String) {
        _signupUiState.value = _signupUiState.value.copy(email = email)
    }

    fun updateSignupPassword(password: String) {
        _signupUiState.value = _signupUiState.value.copy(password = password)
    }

    fun updateConfirmPassword(confirmPassword: String) {
        _signupUiState.value = _signupUiState.value.copy(confirmPassword = confirmPassword)
    }

    fun updateName(name: String) {
        _signupUiState.value = _signupUiState.value.copy(name = name)
    }

    fun updatePhoneNumber(phoneNumber: String) {
        _signupUiState.value = _signupUiState.value.copy(phoneNumber = phoneNumber)
    }

    fun updateAddress(address: String) {
        _signupUiState.value = _signupUiState.value.copy(address = address)
    }

    fun toggleSignupPasswordVisibility() {
        _signupUiState.value = _signupUiState.value.copy(
            isPasswordVisible = !_signupUiState.value.isPasswordVisible
        )
    }

    fun toggleConfirmPasswordVisibility() {
        _signupUiState.value = _signupUiState.value.copy(
            isConfirmPasswordVisible = !_signupUiState.value.isConfirmPasswordVisible
        )
    }

    fun signup() {
        viewModelScope.launch {
            val currentState = _signupUiState.value

            // 입력 검증
            val validationError = validateSignupInput(currentState)
            if (validationError != null) {
                _signupUiState.value = currentState.copy(errorMessage = validationError)
                return@launch
            }

            _signupUiState.value = currentState.copy(
                isLoading = true,
                errorMessage = null
            )

            val result = authRepository.register(
                email = currentState.email,
                password = currentState.password,
                name = currentState.name,
                phoneNumber = currentState.phoneNumber,
                address = currentState.address
            )

            when (result) {
                is NetworkResult.Success -> {
                    // result.data는 이제 String("OK")
                    _signupUiState.value = currentState.copy(
                        isLoading = false,
                        isSignupSuccess = true
                    )
                }

                is NetworkResult.Error -> {
                    _signupUiState.value = currentState.copy(
                        isLoading = false,
                        errorMessage = result.message
                    )
                }

                is NetworkResult.Loading -> {
                    // 이미 로딩 상태 설정됨
                }
            }
        }
    }

    fun clearSignupError() {
        _signupUiState.value = _signupUiState.value.copy(errorMessage = null)
    }

    // 회원가입 입력 검증
    private fun validateSignupInput(state: SignupUiState): String? {
        return when {
            state.email.isBlank() -> "이메일을 입력해주세요"
            !isValidEmail(state.email) -> "올바른 이메일 형식이 아닙니다"
            state.password.isBlank() -> "비밀번호를 입력해주세요"
            state.password.length < 6 -> "비밀번호는 6자 이상이어야 합니다"
            state.confirmPassword != state.password -> "비밀번호가 일치하지 않습니다"
            state.name.isBlank() -> "이름을 입력해주세요"
            state.phoneNumber.isBlank() -> "전화번호를 입력해주세요"
            state.address.isBlank() -> "주소를 입력해주세요"
            else -> null
        }
    }

    // 이메일 유효성 검사
    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    // 로그아웃
    fun logout() {
        userManager?.logout()
        _loginUiState.value = LoginUiState(

        ) // 로그인 상태 초기화
    }

    fun resetLoginState() {
        _loginUiState.value = LoginUiState() // 아예 통째로 초기화
    }

    // 현재 로그인된 사용자 ID 가져오기
    fun getCurrentUserId(): Long? {
        Log.d(TAG, "getCurrentUserId 호출됨")
        val userId = userManager?.getUserId()
        Log.d(TAG, "getCurrentUserId 결과: $userId")
        return userId
    }

    // 로그인 상태 확인
    fun isLoggedIn(): Boolean {
        Log.d(TAG, "isLoggedIn 호출됨")
        val isLoggedIn = userManager?.isLoggedIn() ?: false
        Log.d(TAG, "isLoggedIn 결과: $isLoggedIn")
        return isLoggedIn
    }
}