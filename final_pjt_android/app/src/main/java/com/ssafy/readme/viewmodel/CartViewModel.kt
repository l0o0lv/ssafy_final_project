package com.ssafy.readme.viewmodel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

// 장바구니 아이템 데이터 클래스 (네트워크 이미지 포함)
data class CartItem(
    val id: Int,
    val title: String,
    val author: String,
    val price: Int,
    val quantity: Int,
    val imageUrl: String // 네트워크 이미지 URL (무조건 있음)
)

// 장바구니 화면 UI 상태
data class CartUiState(
    val cartItems: List<CartItem> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val subtotal: Int = 0,
    val shippingFee: Int = 0,
    val totalAmount: Int = 0
)

class CartViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CartUiState())
    val uiState: StateFlow<CartUiState> = _uiState.asStateFlow()

    init {
        loadCartItems()
    }

    private fun loadCartItems() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            try {
                // TODO: 실제 API 호출
                // val cartItems = cartRepository.getCartItems()

                // 로딩 시뮬레이션
                delay(1000)

                // 임시 데이터
                val mockCartItems = listOf(
                    CartItem(
                        id = 1,
                        title = "그린지의 숲",
                        author = "김미영",
                        price = 18000,
                        quantity = 1,
                        imageUrl = "https://image.yes24.com/goods/105773395/XL"
                    ),
                    CartItem(
                        id = 2,
                        title = "당신의 가능성",
                        author = "박지은",
                        price = 16500,
                        quantity = 2,
                        imageUrl = "https://image.yes24.com/goods/119304370/XL"
                    ),
                    CartItem(
                        id = 3,
                        title = "경제의 미래",
                        author = "이성호",
                        price = 22000,
                        quantity = 1,
                        imageUrl = "https://image.yes24.com/goods/108947759/XL"
                    )
                )

                updateCartState(mockCartItems)

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "장바구니를 불러오는 중 오류가 발생했습니다: ${e.message}"
                )
            }
        }
    }

    // 장바구니 상태 업데이트 (가격 계산 포함)
    private fun updateCartState(items: List<CartItem>) {
        val subtotal = items.sumOf { it.price * it.quantity }
        val shippingFee = if (subtotal > 0) 3000 else 0
        val totalAmount = subtotal + shippingFee

        _uiState.value = _uiState.value.copy(
            isLoading = false,
            cartItems = items,
            subtotal = subtotal,
            shippingFee = shippingFee,
            totalAmount = totalAmount
        )
    }

    // 수량 변경
    fun updateQuantity(itemId: Int, newQuantity: Int) {
        viewModelScope.launch {
            try {
                // TODO: 실제 API 호출
                // cartRepository.updateQuantity(itemId, newQuantity)

                val updatedItems = if (newQuantity <= 0) {
                    // 수량이 0 이하면 아이템 삭제
                    _uiState.value.cartItems.filter { it.id != itemId }
                } else {
                    // 수량 업데이트
                    _uiState.value.cartItems.map { item ->
                        if (item.id == itemId) {
                            item.copy(quantity = newQuantity)
                        } else {
                            item
                        }
                    }
                }

                updateCartState(updatedItems)

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "수량 변경 중 오류가 발생했습니다: ${e.message}"
                )
            }
        }
    }

    // 아이템 삭제
    fun removeItem(itemId: Int) {
        viewModelScope.launch {
            try {
                // TODO: 실제 API 호출
                // cartRepository.removeItem(itemId)

                val updatedItems = _uiState.value.cartItems.filter { it.id != itemId }
                updateCartState(updatedItems)

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "아이템 삭제 중 오류가 발생했습니다: ${e.message}"
                )
            }
        }
    }

    // 장바구니 비우기
    fun clearCart() {
        viewModelScope.launch {
            try {
                // TODO: 실제 API 호출
                // cartRepository.clearCart()

                updateCartState(emptyList())

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "장바구니 비우기 중 오류가 발생했습니다: ${e.message}"
                )
            }
        }
    }

    // 주문하기
    fun placeOrder() {
        viewModelScope.launch {
            try {
                // TODO: 실제 주문 API 호출
                // val orderId = orderRepository.createOrder(_uiState.value.cartItems)

                // 주문 성공 시 장바구니 비우기
                updateCartState(emptyList())

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "주문 처리 중 오류가 발생했습니다: ${e.message}"
                )
            }
        }
    }

    // 장바구니 새로고침
    fun refreshCart() {
        loadCartItems()
    }

    // 에러 메시지 클리어
    fun clearErrorMessage() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}