package com.ssafy.readme.repository

import com.ssafy.readme.data.api.NetworkModule
import com.ssafy.readme.data.api.NetworkResult
import com.ssafy.readme.data.dto.OrderDetailResponse
import com.ssafy.readme.data.dto.UserInfoResponse
import com.ssafy.readme.data.dto.OrderResponse
import com.ssafy.readme.viewmodel.UserInfo
import com.ssafy.readme.viewmodel.RecentOrder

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