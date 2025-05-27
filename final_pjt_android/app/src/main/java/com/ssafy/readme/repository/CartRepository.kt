package com.ssafy.readme.repository

import com.ssafy.readme.data.api.NetworkModule
import com.ssafy.readme.data.api.NetworkResult
import com.ssafy.readme.data.dto.CartResponseDto
import com.ssafy.readme.data.dto.UpdateCartQuantityRequest
import com.ssafy.readme.data.dto.AddToCartRequest

class CartRepository {

    private val apiService = NetworkModule.apiService

    // 장바구니에 아이템 추가
    suspend fun addToCart(userId: Long, bookId: Long, quantity: Int): NetworkResult<String> {
        return try {
            val request = AddToCartRequest(
                userId = userId,
                bookId = bookId,
                quantity = quantity
            )
            val response = apiService.addToCart(request)

            if (response.isSuccessful) {
                NetworkResult.Success("장바구니에 추가되었습니다")
            } else {
                NetworkResult.Error(
                    "HTTP ${response.code()}: ${response.message()}",
                    response.code()
                )
            }
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: "장바구니 추가 중 오류가 발생했습니다")
        }
    }

    // 장바구니 조회
    suspend fun getCartItems(userId: Long): NetworkResult<List<CartResponseDto>> {
        return try {
            val response = apiService.getCartItems(userId)

            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    NetworkResult.Success(body)
                } else {
                    NetworkResult.Error("장바구니 데이터가 비어있습니다")
                }
            } else {
                NetworkResult.Error(
                    "HTTP ${response.code()}: ${response.message()}",
                    response.code()
                )
            }
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: "장바구니 조회 중 오류가 발생했습니다")
        }
    }

    // 장바구니 수량 변경
    suspend fun updateCartQuantity(cartId: Long, quantity: Int): NetworkResult<String> {
        return try {
            val request = UpdateCartQuantityRequest(quantity = quantity)
            val response = apiService.updateCartQuantity(cartId, request)

            if (response.isSuccessful) {
                NetworkResult.Success("수량이 변경되었습니다")
            } else {
                NetworkResult.Error(
                    "HTTP ${response.code()}: ${response.message()}",
                    response.code()
                )
            }
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: "수량 변경 중 오류가 발생했습니다")
        }
    }

    // 장바구니 아이템 삭제
    suspend fun deleteCartItem(cartId: Long): NetworkResult<String> {
        return try {
            val response = apiService.deleteCartItem(cartId)

            if (response.isSuccessful) {
                NetworkResult.Success("장바구니에서 삭제되었습니다")
            } else {
                NetworkResult.Error(
                    "HTTP ${response.code()}: ${response.message()}",
                    response.code()
                )
            }
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: "장바구니 삭제 중 오류가 발생했습니다")
        }
    }
}