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

    // 사용자 정보 조회
    @GET("user/{userId}")
    suspend fun getUserInfo(
        @Path("userId") userId: Long
    ): Response<UserInfoResponse>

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
//
//    // 책 목록 조회 (페이징)
//    @GET("books")
//    suspend fun getBooks(
//        @Query("page") page: Int = 0,
//        @Query("size") size: Int = 20,
//        @Query("category") category: String? = null,
//        @Query("search") search: String? = null,
//        @Query("sort") sort: String? = null
//    ): Response<ApiResponse<PagedResponse<BookDto>>>
//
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

    // ================================
    // 장바구니 관련 API
    // ================================


    //    // 장바구니에 추가
//    @POST("cart/items")
//    suspend fun addToCart(
//        @Body request: AddToCartRequest
//    ): Response<ApiResponse<Unit>>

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


//
//    // ================================
//    // 찜하기 관련 API
//    // ================================
//
//    // 찜한 책 목록 조회
//    @GET("wishlist")
//    suspend fun getWishlistItems(
//        @Query("page") page: Int = 0,
//        @Query("size") size: Int = 20
//    ): Response<ApiResponse<PagedResponse<WishlistItemDto>>>
//
//    // 찜하기 추가
//    @POST("wishlist")
//    suspend fun addToWishlist(
//        @Body request: WishlistRequest
//    ): Response<ApiResponse<Unit>>
//
//    // 찜하기 제거
//    @DELETE("wishlist/{bookId}")
//    suspend fun removeFromWishlist(
//        @Path("bookId") bookId: Int
//    ): Response<ApiResponse<Unit>>
//
//    // 찜 전체 삭제
//    @DELETE("wishlist")
//    suspend fun clearWishlist(): Response<ApiResponse<Unit>>
//
    // ================================
    // 리뷰 관련 API
    // ================================
//
//    // 책의 리뷰 목록 조회
    @GET("review/{bookId}")
    suspend fun getBookReviews(
        @Path("bookId") bookId: Long
    ): Response<List<ReviewDto>>

    // 리뷰 작성 (응답 본문 없음, 200 OK만 반환)
    @POST("review")
    suspend fun createReview(
        @Body request: CreateReviewRequest
    ): Response<ResponseBody>
//
//    // 리뷰 삭제
//    @DELETE("reviews/{reviewId}")
//    suspend fun deleteReview(
//        @Path("reviewId") reviewId: Int
//    ): Response<ApiResponse<Unit>>
//
//    // ================================
//    // 검색 관련 API
//    // ================================
//
//    // 책 검색
//    @GET("search/books")
//    suspend fun searchBooks(
//        @Query("keyword") keyword: String,
//        @Query("page") page: Int = 0,
//        @Query("size") size: Int = 20,
//        @Query("sort") sort: String? = null
//    ): Response<ApiResponse<PagedResponse<BookDto>>>
//
//    // 인기 검색어
//    @GET("search/popular-keywords")
//    suspend fun getPopularKeywords(): Response<ApiResponse<List<String>>>
}