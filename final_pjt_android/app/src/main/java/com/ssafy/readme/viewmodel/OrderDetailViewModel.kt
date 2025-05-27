package com.ssafy.readme.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import android.util.Log
import com.ssafy.readme.repository.UserRepository
import com.ssafy.readme.data.api.NetworkResult
import com.ssafy.readme.data.dto.OrderDetailResponse
import com.ssafy.readme.data.dto.OrderBookDto

private const val TAG = "OrderDetailViewModel_Debug"

// 주문 상세 정보 데이터 클래스
data class OrderDetail(
    val orderNumber: String,
    val orderDate: String,
    val items: List<OrderItem>,
    val subtotal: Int,
    val discountAmount: Int,
    val totalAmount: Int,
    val shippingInfo: ShippingInfo
)

// 주문 상품 데이터 클래스
data class OrderItem(
    val title: String,
    val author: String,
    val publisher: String,
    val quantity: Int,
    val unitPrice: Int,
    val salePrice: Int,
    val totalPrice: Int,
    val totalSalePrice: Int,
    val imageUrl: String
)

// 배송지 정보 데이터 클래스
data class ShippingInfo(
    val receiverName: String,
    val phone: String,
    val address: String
)

// 주문 상세 화면 UI 상태
data class OrderDetailUiState(
    val orderDetail: OrderDetail? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class OrderDetailViewModel(
    private val context: Context? = null,
    private val userRepository: UserRepository = UserRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrderDetailUiState())
    val uiState: StateFlow<OrderDetailUiState> = _uiState.asStateFlow()

    // 주문 상세 정보 로드
    fun loadOrderDetail(orderId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            try {
                Log.d(TAG, "주문 상세 API 호출 시작: orderId=$orderId")

                val result = userRepository.getOrderDetail(orderId)

                when (result) {
                    is NetworkResult.Success -> {
                        Log.d(TAG, "주문 상세 API 성공: ${result.data.orderId}")
                        val orderDetail = result.data.toDomainModel()
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            orderDetail = orderDetail
                        )
                    }
                    is NetworkResult.Error -> {
                        Log.e(TAG, "주문 상세 API 실패: ${result.message}")
                        // API 실패 시 Mock 데이터로 폴백
                        loadMockOrderDetail(orderId.toString())
                    }
                    is NetworkResult.Loading -> {
                        Log.d(TAG, "주문 상세 API 로딩 중")
                    }
                }

            } catch (e: Exception) {
                Log.e(TAG, "주문 상세 로드 실패 - 목 데이터로 폴백: ${e.message}")
                loadMockOrderDetail(orderId.toString())
            }
        }
    }

    // String orderId 버전 (호환성 유지)
    fun loadOrderDetail(orderId: String) {
        val orderIdLong = orderId.toLongOrNull() ?: 0L
        loadOrderDetail(orderIdLong)
    }

    // Mock 데이터 로드 (API 실패 시 사용)
    private fun loadMockOrderDetail(orderId: String) {
        val mockOrderDetail = OrderDetail(
            orderNumber = orderId,
            orderDate = "2025.05.18",
            items = listOf(
                OrderItem(
                    title = "네트워크 오류로 인한 임시 데이터",
                    author = "작가 정보 없음",
                    publisher = "출판사 정보 없음",
                    quantity = 1,
                    unitPrice = 0,
                    salePrice = 0,
                    totalPrice = 0,
                    totalSalePrice = 0,
                    imageUrl = ""
                )
            ),
            subtotal = 0,
            discountAmount = 0,
            totalAmount = 0,
            shippingInfo = ShippingInfo(
                receiverName = "정보를 불러올 수 없습니다",
                phone = "000-0000-0000",
                address = "네트워크 오류로 주소를 불러올 수 없습니다"
            )
        )

        _uiState.value = _uiState.value.copy(
            isLoading = false,
            orderDetail = mockOrderDetail,
            errorMessage = "네트워크 오류로 인해 일부 정보를 표시할 수 없습니다"
        )
    }

    // 새로고침
    fun refreshOrderDetail(orderId: String) {
        loadOrderDetail(orderId)
    }

    // 에러 메시지 클리어
    fun clearErrorMessage() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    // DTO를 도메인 모델로 변환하는 확장 함수
    private fun OrderDetailResponse.toDomainModel(): OrderDetail {
        // 날짜 포맷 변환 (2025-05-18 -> 2025.05.18)
        val formattedDate = try {
            this.orderDate.replace("-", ".")
        } catch (e: Exception) {
            this.orderDate
        }

        return OrderDetail(
            orderNumber = this.orderId.toString(),
            orderDate = formattedDate,
            items = this.books.map { it.toDomainModel() },
            subtotal = this.totalPrice,
            discountAmount = this.discountAmount,
            totalAmount = this.totalSalePrice,
            shippingInfo = ShippingInfo(
                receiverName = this.buyerName,
                phone = this.buyerPhoneNum,
                address = this.buyerAddress
            )
        )
    }

    // OrderBookDto를 OrderItem으로 변환
    private fun OrderBookDto.toDomainModel(): OrderItem {
        return OrderItem(
            title = this.title,
            author = this.author,
            publisher = this.publisher,
            quantity = this.quantity,
            unitPrice = this.unitPrice,
            salePrice = this.salePrice,
            totalPrice = this.totalPrice,
            totalSalePrice = this.totalSalePrice,
            imageUrl = this.imgUrl
        )
    }
}