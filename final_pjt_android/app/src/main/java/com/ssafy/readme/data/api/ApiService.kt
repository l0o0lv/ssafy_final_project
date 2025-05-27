package com.ssafy.readme.data.api


import com.ssafy.readme.data.dto.*
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @POST("auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<ResponseBody>

    // 로그인
    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    @POST("auth/google")
    suspend fun googleLogin(
        @Body request: GoogleLoginRequest
    ): Response<GoogleLoginResponse>

    // 사용자 정보 조회
    @GET("user/{userId}")
    suspend fun getUserInfo(
        @Path("userId") userId: Long
    ): Response<UserInfoResponse>

    // 사용자 정보 수정
    @PUT("user/{userId}")
    suspend fun updateUserProfile(
        @Path("userId") userId: Long,
        @Body updateData: Map<String, String>
    ): Response<Unit>

    // 사용자 주문 내역 조회
    @GET("order/{userId}")
    suspend fun getUserOrders(
        @Path("userId") userId: Long
    ): Response<List<OrderResponse>>

    // 주문 상세 조회
    @GET("order/detail/{orderId}")
    suspend fun getOrderDetail(
        @Path("orderId") orderId: Long
    ): Response<OrderDetailResponse>

    // 주문 생성 (응답 본문 없음, 200 OK만 반환)
    @POST("order")
    suspend fun createOrder(
        @Body request: CreateOrderRequest
    ): Response<ResponseBody>

    // ================================
    // 책 관련 API
    // ================================

    // 책 상세 조회
    @GET("book/detail/{bookId}/{userId}")
    suspend fun getBookDetail(
        @Path("bookId") bookId: Long,
        @Path("userId") userId: Long
    ): Response<BookDetailResponseDto>

    // 베스트셀러 조회
    @GET("book/bestseller")
    suspend fun getBestSellers(): Response<List<BestSellerDto>> // 수정된 응답 타입

    //
    // 오늘의 추천 도서
    @GET("book/recommend/{userId}")
    suspend fun getTodayRecommendBook(
        @Path("userId") userId: Long
    ): Response<RecommendBookDto>


    // 카테고리별 책 조회
    @GET("book/{category}/{sort}")
    suspend fun getBooksByCategory(
        @Path("category") category: String,
        @Path("sort") sort: String
    ): Response<List<CategoryBookDto>>

    // 책 검색
    @GET("book/search/{keyword}")
    suspend fun searchBooks(
        @Path("keyword") keyword: String
    ): Response<List<CategoryBookDto>>

    // ================================
    // 장바구니 관련 API
    // ================================


    // 장바구니에 추가
    @POST("cart")
    suspend fun addToCart(
        @Body request: AddToCartRequest
    ): Response<ResponseBody>

    // 장바구니 조회
    @GET("cart/{userId}")
    suspend fun getCartItems(
        @Path("userId") userId: Long
    ): Response<List<CartResponseDto>>

    // 장바구니 수량 변경
    @PUT("cart/{cartId}")
    suspend fun updateCartQuantity(
        @Path("cartId") cartId: Long,
        @Body request: UpdateCartQuantityRequest
    ): Response<ResponseBody>

    // 장바구니 아이템 삭제
    @DELETE("cart/{cartId}")
    suspend fun deleteCartItem(
        @Path("cartId") cartId: Long
    ): Response<ResponseBody>



//    // ================================
//    // 찜하기 관련 API
//    // ================================

    // 찜한 책 목록 조회
    @GET("booklike/{userId}")
    suspend fun getLikedBooks(
        @Path("userId") userId: Long
    ): Response<List<BookLikeResponseDto>>

    // 찜하기 추가
    @POST("booklike")
    suspend fun addBookLike(
        @Body request: AddBookLikeRequest
    ): Response<ResponseBody>

    // 찜하기 삭제
    @DELETE("booklike/{bookId}/{userId}")
    suspend fun removeBookLike(
        @Path("bookId") bookId: Long,
        @Path("userId") userId: Long
    ): Response<ResponseBody>

    // ================================
    // 리뷰 관련 API
    // ================================

    // 책의 리뷰 목록 조회
    @GET("review/{bookId}")
    suspend fun getBookReviews(
        @Path("bookId") bookId: Long
    ): Response<List<ReviewDto>>

    // 리뷰 작성 (응답 본문 없음, 200 OK만 반환)
    @POST("review")
    suspend fun createReview(
        @Body request: CreateReviewRequest
    ): Response<ResponseBody>


    // ================================
    // 채팅 관련 API
    // ================================

    // 채팅 세션 시작
    @POST("chat/start")
    suspend fun startChatSession(
        @Body request: ChatStartRequest
    ): Response<ChatStartResponse>

    // 채팅 메시지 전송
    @POST("chat/ask")
    suspend fun sendChatMessage(
        @Body request: ChatMessageRequest
    ): Response<ChatMessageResponse>

    // ================================
    // 채팅 관련 API
    // ================================

    // 카테고리 구독
    @POST("fcm/subscribe/{userId}/{category}")
    suspend fun subscribeToCategory(
        @Path("userId") userId: Long,
        @Path("category") category: String
    ): Response<Unit>

    // 카테고리 구독 해제
    @DELETE("fcm/subscribe/{userId}/{category}")
    suspend fun unsubscribeFromCategory(
        @Path("userId") userId: Long,
        @Path("category") category: String
    ): Response<Unit>

    // 카테고리 구독 상태 조회
    @GET("fcm/{userId}/{category}")
    suspend fun getSubscriptionStatus(
        @Path("userId") userId: Long,
        @Path("category") category: String
    ): Response<Boolean>
}