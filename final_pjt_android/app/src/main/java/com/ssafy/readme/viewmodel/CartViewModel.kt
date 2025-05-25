package com.ssafy.readme.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import android.util.Log
import com.ssafy.readme.repository.CartRepository
import com.ssafy.readme.data.api.NetworkResult
import com.ssafy.readme.data.local.UserManager
import com.ssafy.readme.data.dto.CartResponseDto
import com.ssafy.readme.repository.OrderItem
import com.ssafy.readme.repository.OrderRepository

private const val TAG = "CartViewModel_Debug"

// 장바구니 아이템 데이터 클래스 (cartId 추가)
data class CartItem(
    val cartId: Long, // API에서 필요한 cartId 추가
    val bookId: Long, // bookId도 추가
    val title: String,
    val author: String,
    val price: Int,
    val quantity: Int,
    val imageUrl: String
)

// 장바구니 화면 UI 상태
data class CartUiState(
    val cartItems: List<CartItem> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val subtotal: Int = 0,
    val shippingFee: Int = 0,
    val totalAmount: Int = 0
)

class CartViewModel(
    private val context: Context? = null,
    private val cartRepository: CartRepository = CartRepository(),
    private val orderRepository: OrderRepository = OrderRepository() // 추가
) : ViewModel() {

    private val userManager = context?.let { UserManager(it) }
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
                // UserManager에서 userId 가져오기
                val userId = userManager?.getUserId()
                if (userId == null) {
                    Log.e(TAG, "사용자 ID를 찾을 수 없습니다")
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        cartItems = emptyList()
                    )
                    updateCartState(emptyList())
                    return@launch
                }

                Log.d(TAG, "장바구니 API 호출 시작: userId=$userId")

                val result = cartRepository.getCartItems(userId)

                when (result) {
                    is NetworkResult.Success -> {
                        Log.d(TAG, "장바구니 API 성공: ${result.data.size}개 아이템")
                        val cartItems = result.data.map { it.toDomainModel() }
                        updateCartState(cartItems)
                    }

                    is NetworkResult.Error -> {
                        Log.e(TAG, "장바구니 API 실패: ${result.message}")
                        // API 실패 시 빈 장바구니로 설정 (또는 Mock 데이터)
                        updateCartState(emptyList())
                        _uiState.value = _uiState.value.copy(
                            errorMessage = result.message
                        )
                    }

                    is NetworkResult.Loading -> {
                        Log.d(TAG, "장바구니 API 로딩 중")
                    }
                }

            } catch (e: Exception) {
                Log.e(TAG, "장바구니 로드 실패: ${e.message}")
                updateCartState(emptyList())
                _uiState.value = _uiState.value.copy(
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
    fun updateQuantity(cartId: Long, newQuantity: Int) {
        viewModelScope.launch {
            try {
                Log.d(TAG, "수량 변경 API 호출: cartId=$cartId, quantity=$newQuantity")

                val result = cartRepository.updateCartQuantity(cartId, newQuantity)

                when (result) {
                    is NetworkResult.Success -> {
                        Log.d(TAG, "수량 변경 성공: ${result.data}")

                        // 성공 시 로컬 상태 업데이트
                        val updatedItems = _uiState.value.cartItems.map { item ->
                            if (item.cartId == cartId) {
                                item.copy(quantity = newQuantity)
                            } else {
                                item
                            }
                        }

                        updateCartState(updatedItems)
                        _uiState.value = _uiState.value.copy(
                            successMessage = result.data
                        )
                    }

                    is NetworkResult.Error -> {
                        Log.e(TAG, "수량 변경 실패: ${result.message}")
                        _uiState.value = _uiState.value.copy(
                            errorMessage = result.message
                        )
                    }

                    is NetworkResult.Loading -> {
                        Log.d(TAG, "수량 변경 중...")
                    }
                }

            } catch (e: Exception) {
                Log.e(TAG, "수량 변경 중 오류: ${e.message}")
                _uiState.value = _uiState.value.copy(
                    errorMessage = "수량 변경 중 오류가 발생했습니다: ${e.message}"
                )
            }
        }
    }

    // 아이템 삭제
    fun removeItem(cartId: Long) {
        viewModelScope.launch {
            try {
                Log.d(TAG, "아이템 삭제 API 호출: cartId=$cartId")

                val result = cartRepository.deleteCartItem(cartId)

                when (result) {
                    is NetworkResult.Success -> {
                        Log.d(TAG, "아이템 삭제 성공: ${result.data}")

                        // 성공 시 로컬 상태에서 아이템 제거
                        val updatedItems = _uiState.value.cartItems.filter { it.cartId != cartId }
                        updateCartState(updatedItems)
                        _uiState.value = _uiState.value.copy(
                            successMessage = result.data
                        )
                    }

                    is NetworkResult.Error -> {
                        Log.e(TAG, "아이템 삭제 실패: ${result.message}")
                        _uiState.value = _uiState.value.copy(
                            errorMessage = result.message
                        )
                    }

                    is NetworkResult.Loading -> {
                        Log.d(TAG, "아이템 삭제 중...")
                    }
                }

            } catch (e: Exception) {
                Log.e(TAG, "아이템 삭제 중 오류: ${e.message}")
                _uiState.value = _uiState.value.copy(
                    errorMessage = "아이템 삭제 중 오류가 발생했습니다: ${e.message}"
                )
            }
        }
    }

    // 장바구니에 책 추가 (다른 ViewModel에서 호출)
    fun addBookToCart(bookId: Long, quantity: Int = 1) {
        viewModelScope.launch {
            try {
                // UserManager에서 userId 가져오기
                val userId = userManager?.getUserId()
                if (userId == null) {
                    Log.e(TAG, "사용자 ID를 찾을 수 없습니다")
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "로그인이 필요합니다"
                    )
                    return@launch
                }

                Log.d(TAG, "장바구니 추가 API 호출: bookId=$bookId, quantity=$quantity, userId=$userId")

                val result = cartRepository.addToCart(userId, bookId, quantity)

                when (result) {
                    is NetworkResult.Success -> {
                        Log.d(TAG, "장바구니 추가 성공: ${result.data}")

                        _uiState.value = _uiState.value.copy(
                            successMessage = result.data
                        )

                        // 장바구니 목록 새로고침
                        loadCartItems()
                    }

                    is NetworkResult.Error -> {
                        Log.e(TAG, "장바구니 추가 실패: ${result.message}")
                        _uiState.value = _uiState.value.copy(
                            errorMessage = result.message
                        )
                    }

                    is NetworkResult.Loading -> {
                        Log.d(TAG, "장바구니 추가 중...")
                    }
                }

            } catch (e: Exception) {
                Log.e(TAG, "장바구니 추가 중 오류: ${e.message}")
                _uiState.value = _uiState.value.copy(
                    errorMessage = "장바구니 추가 중 오류가 발생했습니다: ${e.message}"
                )
            }
        }
    }

    // 장바구니 비우기 (모든 아이템 삭제)
    fun clearCart() {
        viewModelScope.launch {
            try {
                // 모든 아이템을 개별적으로 삭제
                val cartItems = _uiState.value.cartItems
                var successCount = 0
                var errorCount = 0

                for (item in cartItems) {
                    val result = cartRepository.deleteCartItem(item.cartId)
                    when (result) {
                        is NetworkResult.Success -> successCount++
                        is NetworkResult.Error -> errorCount++
                        is NetworkResult.Loading -> {}
                    }
                }

                if (errorCount == 0) {
                    // 모든 삭제 성공
                    updateCartState(emptyList())
                    _uiState.value = _uiState.value.copy(
                        successMessage = "장바구니가 비워졌습니다"
                    )
                } else {
                    // 일부 실패
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "일부 아이템 삭제에 실패했습니다"
                    )
                    // 최신 상태로 새로고침
                    loadCartItems()
                }

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "장바구니 비우기 중 오류가 발생했습니다: ${e.message}"
                )
            }
        }
    }

    // 주문하기 (실제 API 연동)
    fun placeOrder() {
        viewModelScope.launch {
            try {
                // 장바구니가 비어있으면 주문 불가
                val cartItems = _uiState.value.cartItems
                if (cartItems.isEmpty()) {
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "장바구니가 비어있습니다"
                    )
                    return@launch
                }

                // UserManager에서 userId 가져오기
                val userId = userManager?.getUserId()
                if (userId == null) {
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "로그인이 필요합니다"
                    )
                    return@launch
                }

                Log.d(TAG, "주문 API 호출 시작: userId=$userId, 아이템=${cartItems.size}개")

                // 로딩 상태 설정
                _uiState.value = _uiState.value.copy(
                    isLoading = true,
                    errorMessage = null
                )

                // CartItem을 OrderItem으로 변환
                val orderItems = cartItems.map { cartItem ->
                    OrderItem(
                        cartId = cartItem.cartId,
                        bookId = cartItem.bookId,
                        quantity = cartItem.quantity,
                        title = cartItem.title,
                        price = cartItem.price
                    )
                }

                // 주문 API 호출
                val result = orderRepository.createOrder(userId, orderItems)

                when (result) {
                    is NetworkResult.Success -> {
                        Log.d(TAG, "주문 성공: ${result.data}")

                        // 주문 성공 시 장바구니 비우기 (로컬 상태만)
                        updateCartState(emptyList())

                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            successMessage = result.data // 성공 메시지
                        )

                        // 실제 장바구니도 서버에서 비우기 (선택사항)
                        // clearCartAfterOrder(cartItems)
                    }

                    is NetworkResult.Error -> {
                        Log.e(TAG, "주문 실패: ${result.message}")
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = result.message
                        )
                    }

                    is NetworkResult.Loading -> {
                        Log.d(TAG, "주문 처리 중...")
                    }
                }

            } catch (e: Exception) {
                Log.e(TAG, "주문 처리 중 오류: ${e.message}")
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "주문 처리 중 오류가 발생했습니다: ${e.message}"
                )
            }
        }
    }

    // 장바구니 새로고침
    fun refreshCart() {
        loadCartItems()
    }

    // 메시지 클리어
    fun clearMessage() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            successMessage = null
        )
    }

    // 에러 메시지만 클리어 (기존 메서드 유지)
    fun clearErrorMessage() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    // DTO를 도메인 모델로 변환하는 확장 함수
    private fun CartResponseDto.toDomainModel(): CartItem {
        return CartItem(
            cartId = this.cartId,
            bookId = this.bookId,
            title = this.title,
            author = this.author,
            price = this.unitPrice, // unitPrice를 price로 사용
            quantity = this.quantity,
            imageUrl = this.imgUrl
        )
    }
}