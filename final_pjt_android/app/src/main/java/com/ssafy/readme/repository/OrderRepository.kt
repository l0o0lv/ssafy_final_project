package com.ssafy.readme.repository

import com.ssafy.readme.data.api.NetworkModule
import com.ssafy.readme.data.api.NetworkResult
import com.ssafy.readme.data.dto.CreateOrderRequest
import com.ssafy.readme.data.dto.OrderDetailRequest

class OrderRepository {

    private val apiService = NetworkModule.apiService

    // 주문 생성 (200 OK 응답만 확인)
    suspend fun createOrder(
        userId: Long,
        cartItems: List<OrderItem>
    ): NetworkResult<String> {
        return try {
            val orderDetails = cartItems.map { item ->
                OrderDetailRequest(
                    id = item.cartId,
                    orderId = 0L, // 서버에서 생성
                    bookId = item.bookId,
                    quantity = item.quantity
                )
            }

            val request = CreateOrderRequest(
                userId = userId,
                details = orderDetails
            )

            val response = apiService.createOrder(request)

            if (response.isSuccessful) {
                // 200 OK 응답이면 성공
                NetworkResult.Success("주문이 성공적으로 완료되었습니다")
            } else {
                NetworkResult.Error(
                    "HTTP ${response.code()}: ${response.message()}",
                    response.code()
                )
            }
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: "주문 처리 중 오류가 발생했습니다")
        }
    }
}

// 주문용 아이템 데이터 클래스
data class OrderItem(
    val cartId: Long,
    val bookId: Long,
    val quantity: Int,
    val title: String, // 로깅용
    val price: Int     // 계산용
)