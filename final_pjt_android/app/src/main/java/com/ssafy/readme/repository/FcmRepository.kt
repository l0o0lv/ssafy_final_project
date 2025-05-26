package com.ssafy.readme.repository

import android.util.Log
import com.google.firebase.messaging.FirebaseMessaging
import com.ssafy.readme.data.api.ApiService
import com.ssafy.readme.data.api.NetworkModule.apiService
import com.ssafy.readme.data.api.NetworkResult
import com.ssafy.readme.viewmodel.ApiCategory
import kotlinx.coroutines.tasks.await

private const val TAG = "FcmRepository"

class FcmRepository {

    private val firebaseMessaging = FirebaseMessaging.getInstance()

    /**
     * 카테고리 구독 상태 조회
     */
    suspend fun getSubscriptionStatus(userId: Long, category: ApiCategory): NetworkResult<Boolean> {
        return try {
            Log.d(TAG, "구독 상태 조회: userId=$userId, category=${category.apiValue}")

            val response = apiService.getSubscriptionStatus(userId, category.apiValue)

            if (response.isSuccessful) {
                val isSubscribed = response.body() ?: false
                Log.d(TAG, "구독 상태 조회 성공: $isSubscribed")
                NetworkResult.Success(isSubscribed)
            } else {
                val errorMsg = "구독 상태 조회 실패: ${response.code()}"
                Log.e(TAG, errorMsg)
                NetworkResult.Error(errorMsg)
            }
        } catch (e: Exception) {
            val errorMsg = "구독 상태 조회 오류: ${e.message}"
            Log.e(TAG, errorMsg, e)
            NetworkResult.Error(errorMsg)
        }
    }

    /**
     * 카테고리 구독
     */
    suspend fun subscribeToCategory(userId: Long, category: ApiCategory): NetworkResult<Unit> {
        return try {
            Log.d(TAG, "카테고리 구독 시작: userId=$userId, category=${category.apiValue}")

            // 1. FCM 토픽 구독
            val topicName = "${category.apiValue.uppercase()}"
            firebaseMessaging.subscribeToTopic(topicName).await()
            Log.d(TAG, "FCM 토픽 구독 성공: $topicName")

            // 2. 서버에 구독 정보 전송
            val response = apiService.subscribeToCategory(userId, category.apiValue)

            if (response.isSuccessful) {
                Log.d(TAG, "서버 구독 등록 성공")
                NetworkResult.Success(Unit)
            } else {
                // 서버 등록 실패 시 FCM 토픽 구독 해제
                try {
                    firebaseMessaging.unsubscribeFromTopic(topicName).await()
                    Log.d(TAG, "FCM 토픽 구독 롤백 완료")
                } catch (rollbackException: Exception) {
                    Log.e(TAG, "FCM 토픽 구독 롤백 실패", rollbackException)
                }

                val errorMsg = "서버 구독 등록 실패: ${response.code()}"
                Log.e(TAG, errorMsg)
                NetworkResult.Error(errorMsg)
            }
        } catch (e: Exception) {
            val errorMsg = "카테고리 구독 오류: ${e.message}"
            Log.e(TAG, errorMsg, e)
            NetworkResult.Error(errorMsg)
        }
    }

    /**
     * 카테고리 구독 해제
     */
    suspend fun unsubscribeFromCategory(userId: Long, category: ApiCategory): NetworkResult<Unit> {
        return try {
            Log.d(TAG, "카테고리 구독 해제 시작: userId=$userId, category=${category.apiValue}")

            // 1. 서버에서 구독 해제
            val response = apiService.unsubscribeFromCategory(userId, category.apiValue)

            if (response.isSuccessful) {
                Log.d(TAG, "서버 구독 해제 성공")

                // 2. FCM 토픽 구독 해제
                val topicName = "${category.apiValue.uppercase()}"
                firebaseMessaging.unsubscribeFromTopic(topicName).await()
                Log.d(TAG, "FCM 토픽 구독 해제 성공: $topicName")

                NetworkResult.Success(Unit)
            } else {
                val errorMsg = "서버 구독 해제 실패: ${response.code()}"
                Log.e(TAG, errorMsg)
                NetworkResult.Error(errorMsg)
            }
        } catch (e: Exception) {
            val errorMsg = "카테고리 구독 해제 오류: ${e.message}"
            Log.e(TAG, errorMsg, e)
            NetworkResult.Error(errorMsg)
        }
    }

    /**
     * FCM 토큰 가져오기
     */
    suspend fun getFcmToken(): String? {
        return try {
            val token = firebaseMessaging.token.await()
            Log.d(TAG, "FCM 토큰 획득: $token")
            token
        } catch (e: Exception) {
            Log.e(TAG, "FCM 토큰 획득 실패", e)
            null
        }
    }

    /**
     * 모든 토픽에서 구독 해제 (로그아웃 시 사용)
     */
    suspend fun unsubscribeFromAllTopics(userId: Long): NetworkResult<Unit> {
        return try {
            Log.d(TAG, "모든 토픽 구독 해제 시작")

            // 모든 카테고리에 대해 구독 해제
            ApiCategory.values().forEach { category ->
                try {
                    val topicName = "category_${category.apiValue.lowercase()}"
                    firebaseMessaging.unsubscribeFromTopic(topicName).await()
                    Log.d(TAG, "토픽 구독 해제: $topicName")
                } catch (e: Exception) {
                    Log.w(TAG, "토픽 구독 해제 실패: ${category.apiValue}", e)
                }
            }

            NetworkResult.Success(Unit)
        } catch (e: Exception) {
            val errorMsg = "전체 구독 해제 오류: ${e.message}"
            Log.e(TAG, errorMsg, e)
            NetworkResult.Error(errorMsg)
        }
    }
}