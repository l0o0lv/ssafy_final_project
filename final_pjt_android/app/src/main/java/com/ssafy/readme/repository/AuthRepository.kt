package com.ssafy.readme.repository

import android.util.Log
import com.ssafy.readme.data.api.NetworkModule
import com.ssafy.readme.data.api.NetworkResult
import com.ssafy.readme.data.dto.GoogleLoginRequest
import com.ssafy.readme.data.dto.GoogleLoginResponse
import com.ssafy.readme.data.dto.LoginRequest
import com.ssafy.readme.data.dto.LoginResponse
import com.ssafy.readme.data.dto.RegisterRequest

private const val TAG = "AuthRepository_tmdgnsle"

class AuthRepository {
    private val apiService = NetworkModule.apiService

    suspend fun register(
        email: String,
        password: String,
        name: String,
        phoneNumber: String,
        address: String
    ): NetworkResult<String> {
        return try {
            val request = RegisterRequest(
                email = email,
                password = password,
                name = name,
                phoneNum = phoneNumber,
                address = address
            )

            Log.d(TAG, "register: 요청 시작 - $request")

            val response = apiService.register(request)

            Log.d(TAG, "register: 응답 상태 코드 = ${response.code()}")
            Log.d(TAG, "register: 응답 메시지 = ${response.message()}")
            Log.d(TAG, "register: isSuccessful = ${response.isSuccessful}")

            if (response.isSuccessful) {
                Log.d(TAG, "register: HTTP 성공")

                val body = response.body()
                if (body != null) {
                    try {
                        val responseString = body.string()
                        Log.d(TAG, "register: 응답 내용 = '$responseString'")

                        // 응답이 "OK"이거나 빈 문자열이어도 성공으로 처리
                        val resultMessage = if (responseString.isNotEmpty()) {
                            responseString
                        } else {
                            "회원가입 성공"
                        }

                        NetworkResult.Success(resultMessage)
                    } catch (e: Exception) {
                        Log.d(TAG, "register: ResponseBody 읽기 에러 = ${e.message}")
                        // ResponseBody 읽기 실패해도 HTTP가 성공이면 성공으로 처리
                        NetworkResult.Success("회원가입 성공")
                    }
                } else {
                    Log.d(TAG, "register: body==null but HTTP success")
                    // HTTP 상태가 성공이면 body가 null이어도 성공으로 처리
                    NetworkResult.Success("회원가입 성공")
                }
            } else {
                Log.d(TAG, "register: HTTP 실패, code=${response.code()}")
                // 에러 응답 바디도 읽어보기
                val errorBody = response.errorBody()?.string()
                Log.d(TAG, "register: 에러 응답 = $errorBody")

                NetworkResult.Error(
                    "HTTP ${response.code()}: ${response.message()}",
                    response.code()
                )
            }
        } catch (e: Exception) {
            Log.d(TAG, "register: 전체 에러, message=${e.message}")
            Log.d(TAG, "register: 전체 에러 타입 = ${e.javaClass.simpleName}")
            NetworkResult.Error(e.message ?: "회원가입 중 오류가 발생했습니다")
        }
    }

    suspend fun login(
        email: String,
        password: String
    ): NetworkResult<LoginResponse> { // 다시 LoginResponse로 변경
        return try {
            val request = LoginRequest(
                email = email,
                password = password
            )

            Log.d(TAG, "login: 요청 시작 - $request")
            val response = apiService.login(request)

            Log.d(TAG, "login: 응답 상태 코드 = ${response.code()}")
            Log.d(TAG, "login: 응답 메시지 = ${response.message()}")
            Log.d(TAG, "login: isSuccessful = ${response.isSuccessful}")

            if (response.isSuccessful) {
                Log.d(TAG, "login: HTTP 성공")

                val body = response.body()
                if (body != null) {
                    Log.d(TAG, "login: 로그인 성공 - 사용자 정보: $body")
                    NetworkResult.Success(body)
                } else {
                    Log.d(TAG, "login: body==null")
                    NetworkResult.Error("로그인 응답이 비어있습니다")
                }
            } else {
                Log.d(TAG, "login: HTTP 실패, code=${response.code()}")
                val errorBody = response.errorBody()?.string()
                Log.d(TAG, "login: 에러 응답 = $errorBody")

                NetworkResult.Error(
                    "HTTP ${response.code()}: ${response.message()}",
                    response.code()
                )
            }
        } catch (e: Exception) {
            Log.d(TAG, "login: 에러, message=${e.message}")
            Log.d(TAG, "login: 에러 타입 = ${e.javaClass.simpleName}")
            NetworkResult.Error(e.message ?: "로그인 중 오류가 발생했습니다")
        }
    }
    // AuthRepository.kt에 추가할 메서드

    suspend fun googleLogin(idToken: String): NetworkResult<GoogleLoginResponse> {
        return try {
            val request = GoogleLoginRequest(idToken = idToken)

            Log.d(TAG, "googleLogin: 요청 시작 - Google ID Token 길이: ${idToken.length}")

            val response = apiService.googleLogin(request)

            Log.d(TAG, "googleLogin: 응답 상태 코드 = ${response.code()}")
            Log.d(TAG, "googleLogin: 응답 메시지 = ${response.message()}")
            Log.d(TAG, "googleLogin: isSuccessful = ${response.isSuccessful}")

            if (response.isSuccessful) {
                Log.d(TAG, "googleLogin: HTTP 성공")

                val body = response.body()
                if (body != null) {
                    Log.d(TAG, "googleLogin: Google 로그인 성공 - 사용자 정보: $body")
                    NetworkResult.Success(body)
                } else {
                    Log.d(TAG, "googleLogin: body==null")
                    NetworkResult.Error("Google 로그인 응답이 비어있습니다")
                }
            } else {
                Log.d(TAG, "googleLogin: HTTP 실패, code=${response.code()}")
                val errorBody = response.errorBody()?.string()
                Log.d(TAG, "googleLogin: 에러 응답 = $errorBody")

                NetworkResult.Error(
                    "HTTP ${response.code()}: ${response.message()}",
                    response.code()
                )
            }
        } catch (e: Exception) {
            Log.d(TAG, "googleLogin: 에러, message=${e.message}")
            Log.d(TAG, "googleLogin: 에러 타입 = ${e.javaClass.simpleName}")
            NetworkResult.Error(e.message ?: "Google 로그인 중 오류가 발생했습니다")
        }
    }


}