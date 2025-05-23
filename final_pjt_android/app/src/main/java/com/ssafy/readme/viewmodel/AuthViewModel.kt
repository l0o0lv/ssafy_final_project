package com.ssafy.readme.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isLoginSuccessful: Boolean = false
)

data class SignupUiState(
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val name: String = "",
    val phoneNumber: String = "",
    val address: String = "",
    val passwordVisible: Boolean = false,
    val confirmPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSignupSuccessful: Boolean = false
)

class AuthViewModel : ViewModel() {

    private val _loginUiState = MutableStateFlow(LoginUiState())
    val loginUiState: StateFlow<LoginUiState> = _loginUiState.asStateFlow()

    private val _signupUiState = MutableStateFlow(SignupUiState())
    val signupUiState: StateFlow<SignupUiState> = _signupUiState.asStateFlow()

    // Login functions
    fun updateLoginEmail(email: String) {
        _loginUiState.value = _loginUiState.value.copy(email = email)
    }

    fun updateLoginPassword(password: String) {
        _loginUiState.value = _loginUiState.value.copy(password = password)
    }

    fun toggleLoginPasswordVisibility() {
        _loginUiState.value = _loginUiState.value.copy(
            passwordVisible = !_loginUiState.value.passwordVisible
        )
    }

    fun login() {
        val currentState = _loginUiState.value

        // 입력 검증
        if (!isValidLoginInput(currentState.email, currentState.password)) {
            _loginUiState.value = currentState.copy(
                errorMessage = "이메일과 비밀번호를 모두 입력해주세요."
            )
            return
        }

        viewModelScope.launch {
            _loginUiState.value = currentState.copy(
                isLoading = true,
                errorMessage = null
            )

            try {
                // TODO: 실제 로그인 API 호출
                // val result = authRepository.login(currentState.email, currentState.password)

                // 임시로 지연 시뮬레이션
                delay(2000)

                // 임시 로그인 로직 (실제로는 서버 응답에 따라 처리)
                if (currentState.email.isNotBlank() && currentState.password.length >= 6) {
                    _loginUiState.value = currentState.copy(
                        isLoading = false,
                        isLoginSuccessful = true,
                        errorMessage = null
                    )
                } else {
                    _loginUiState.value = currentState.copy(
                        isLoading = false,
                        errorMessage = "이메일 또는 비밀번호가 올바르지 않습니다."
                    )
                }

            } catch (e: Exception) {
                _loginUiState.value = currentState.copy(
                    isLoading = false,
                    errorMessage = "로그인 중 오류가 발생했습니다: ${e.message}"
                )
            }
        }
    }

    // Signup functions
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
            passwordVisible = !_signupUiState.value.passwordVisible
        )
    }

    fun toggleConfirmPasswordVisibility() {
        _signupUiState.value = _signupUiState.value.copy(
            confirmPasswordVisible = !_signupUiState.value.confirmPasswordVisible
        )
    }

    fun signup() {
        val currentState = _signupUiState.value

        // 입력 검증
        val validationError = validateSignupInput(currentState)
        if (validationError != null) {
            _signupUiState.value = currentState.copy(errorMessage = validationError)
            return
        }

        viewModelScope.launch {
            _signupUiState.value = currentState.copy(
                isLoading = true,
                errorMessage = null
            )

            try {
                // TODO: 실제 회원가입 API 호출
                // val result = authRepository.signup(
                //     email = currentState.email,
                //     password = currentState.password,
                //     name = currentState.name,
                //     phoneNumber = currentState.phoneNumber,
                //     address = currentState.address
                // )

                // 임시로 지연 시뮬레이션
                delay(2000)

                // 임시 회원가입 성공 로직
                _signupUiState.value = currentState.copy(
                    isLoading = false,
                    isSignupSuccessful = true,
                    errorMessage = null
                )

            } catch (e: Exception) {
                _signupUiState.value = currentState.copy(
                    isLoading = false,
                    errorMessage = "회원가입 중 오류가 발생했습니다: ${e.message}"
                )
            }
        }
    }

    // Utility functions
    private fun isValidLoginInput(email: String, password: String): Boolean {
        return email.isNotBlank() && password.isNotBlank()
    }

    private fun validateSignupInput(state: SignupUiState): String? {
        return when {
            state.email.isBlank() -> "이메일을 입력해주세요."
            !isValidEmail(state.email) -> "올바른 이메일 형식을 입력해주세요."
            state.password.isBlank() -> "비밀번호를 입력해주세요."
            state.password.length < 6 -> "비밀번호는 6자 이상이어야 합니다."
            state.confirmPassword.isBlank() -> "비밀번호 확인을 입력해주세요."
            state.password != state.confirmPassword -> "비밀번호가 일치하지 않습니다."
            state.name.isBlank() -> "이름을 입력해주세요."
            state.phoneNumber.isBlank() -> "전화번호를 입력해주세요."
            !isValidPhoneNumber(state.phoneNumber) -> "올바른 전화번호 형식을 입력해주세요."
            state.address.isBlank() -> "주소를 입력해주세요."
            else -> null
        }
    }

    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    private fun isValidPhoneNumber(phoneNumber: String): Boolean {
        // 한국 전화번호 패턴 (010-1234-5678 또는 01012345678)
        val phonePattern = "^01[016789]-?\\d{3,4}-?\\d{4}$"
        return phoneNumber.matches(phonePattern.toRegex())
    }

    // Error message clear functions
    fun clearLoginError() {
        _loginUiState.value = _loginUiState.value.copy(errorMessage = null)
    }

    fun clearSignupError() {
        _signupUiState.value = _signupUiState.value.copy(errorMessage = null)
    }

    // Reset functions
    fun resetLoginState() {
        _loginUiState.value = LoginUiState()
    }

    fun resetSignupState() {
        _signupUiState.value = SignupUiState()
    }
}