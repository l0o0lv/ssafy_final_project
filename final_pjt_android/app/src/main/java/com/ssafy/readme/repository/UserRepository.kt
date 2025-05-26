package com.ssafy.readme.repository

import android.util.Log
import com.ssafy.readme.data.api.NetworkModule
import com.ssafy.readme.data.api.NetworkResult
import com.ssafy.readme.data.dto.OrderDetailResponse
import com.ssafy.readme.data.dto.UserInfoResponse
import com.ssafy.readme.data.dto.OrderResponse
import com.ssafy.readme.viewmodel.UserInfo
import com.ssafy.readme.viewmodel.RecentOrder

private const val TAG = "UserRepository_싸피"
class UserRepository {

    private val apiService = NetworkModule.apiService

    // 사용자 정보 조회
    suspend fun getUserInfo(userId: Long): NetworkResult<UserInfoResponse> {
        return try {
            val response = apiService.getUserInfo(userId)

            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    NetworkResult.Success(body)
                } else {
                    NetworkResult.Error("사용자 정보가 비어있습니다")
                }
            } else {
                NetworkResult.Error(
                    "HTTP ${response.code()}: ${response.message()}",
                    response.code()
                )
            }
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: "사용자 정보 조회 중 오류가 발생했습니다")
        }
    }

    suspend fun updateUserProfile(
        userId: Long,
        updateData: Map<String, String>
    ): NetworkResult<String> {
        return try {
            Log.d(TAG, "프로필 수정 API 호출: PUT /user/$userId")
            Log.d(TAG, "수정 데이터: $updateData")

            val response = apiService.updateUserProfile(userId, updateData)

            if (response.isSuccessful) {
                Log.d(TAG, "프로필 수정 성공")
                NetworkResult.Success("프로필이 성공적으로 수정되었습니다.")
            } else {
                val errorMessage = when (response.code()) {
                    400 -> "잘못된 요청입니다. 입력 정보를 확인해주세요."
                    401 -> "인증이 필요합니다. 다시 로그인해주세요."
                    403 -> "권한이 없습니다."
                    404 -> "사용자를 찾을 수 없습니다."
                    500 -> "서버 오류가 발생했습니다. 잠시 후 다시 시도해주세요."
                    else -> "프로필 수정에 실패했습니다. (${response.code()})"
                }
                Log.e(TAG, "프로필 수정 실패: ${response.code()} - ${response.message()}")
                NetworkResult.Error(errorMessage)
            }
        } catch (e: Exception) {
            Log.e(TAG, "프로필 수정 중 예외 발생: ${e.message}")
            NetworkResult.Error("네트워크 오류가 발생했습니다. 인터넷 연결을 확인해주세요.")
        }
    }

    // 사용자 주문 내역 조회
    suspend fun getUserOrders(userId: Long): NetworkResult<List<OrderResponse>> {
        return try {
            val response = apiService.getUserOrders(userId)

            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    NetworkResult.Success(body)
                } else {
                    NetworkResult.Error("주문 내역이 비어있습니다")
                }
            } else {
                NetworkResult.Error(
                    "HTTP ${response.code()}: ${response.message()}",
                    response.code()
                )
            }
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: "주문 내역 조회 중 오류가 발생했습니다")
        }
    }

    // 주문 상세 조회
    suspend fun getOrderDetail(orderId: Long): NetworkResult<OrderDetailResponse> {
        return try {
            val response = apiService.getOrderDetail(orderId)

            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    NetworkResult.Success(body)
                } else {
                    NetworkResult.Error("주문 상세 데이터가 비어있습니다")
                }
            } else {
                NetworkResult.Error(
                    "HTTP ${response.code()}: ${response.message()}",
                    response.code()
                )
            }
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: "주문 상세 조회 중 오류가 발생했습니다")
        }
    }

    // DTO를 도메인 모델로 변환
    fun UserInfoResponse.toDomainModel(): UserInfo {
        return UserInfo(
            id = this.id,
            name = this.name,
            nickname = this.name, // nickname이 별도로 없으면 name 사용
            email = this.email,
            profileImageUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150" // 기본 이미지
        )
    }

    // 주문 내역 DTO를 도메인 모델로 변환
    fun OrderResponse.toDomainModel(): RecentOrder {
        return RecentOrder(
            id = this.orderId,
            date = this.orderDate,
            title = this.title,
            summary = this.summary,
            price = "${this.totalSalePrice}원",
            status = "배송완료", // API에 상태가 없으므로 기본값
            imageUrl = "https://image.yes24.com/goods/105773395/XL" // 기본 이미지 (실제로는 책 정보에서 가져와야 함)
        )
    }
}