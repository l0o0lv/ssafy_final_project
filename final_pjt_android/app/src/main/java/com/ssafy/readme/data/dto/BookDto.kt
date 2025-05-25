package com.ssafy.readme.data.dto
import com.google.gson.annotations.SerializedName
import com.ssafy.readme.viewmodel.BookDetail

// 카테고리별 책 조회 응답 DTO (베스트셀러와 동일한 구조)
data class CategoryBookDto(
    @SerializedName("bookId")
    val bookId: Long,

    @SerializedName("title")
    val title: String,

    @SerializedName("author")
    val author: String,

    @SerializedName("averageRating")
    val averageRating: Float,

    @SerializedName("salePrice")
    val salePrice: Int,

    @SerializedName("imgUrl")
    val imgUrl: String
)




// 책 목록 응답 DTO
data class BookDto(
    @SerializedName("id")
    val id: Long, // Int -> Long

    @SerializedName("title")
    val title: String,

    @SerializedName("author")
    val author: String,

    @SerializedName("price")
    val price: Int,

    @SerializedName("originalPrice")
    val originalPrice: Int?,

    @SerializedName("imageUrl")
    val imageUrl: String,

    @SerializedName("rating")
    val rating: Float,

    @SerializedName("reviewCount")
    val reviewCount: Int,

    @SerializedName("category")
    val category: String,

    @SerializedName("description")
    val description: String,

    @SerializedName("isAvailable")
    val isAvailable: Boolean
)

// 베스트셀러 응답 DTO
data class BestSellerDto(
    @SerializedName("bookId")
    val bookId: Long,

    @SerializedName("title")
    val title: String,

    @SerializedName("author")
    val author: String,

    @SerializedName("averageRating")
    val averageRating: Float,

    @SerializedName("salePrice")
    val salePrice: Int,

    @SerializedName("imgUrl")
    val imgUrl: String
)

// 오늘의 추천 응답 DTO
data class RecommendBookDto(
    @SerializedName("id")
    val id: Long,

    @SerializedName("title")
    val title: String,

    @SerializedName("author")
    val author: String,

    @SerializedName("publisher")
    val publisher: String,

    @SerializedName("publishedDate")
    val publishedDate: String,

    @SerializedName("price")
    val price: Int,

    @SerializedName("salePrice")
    val salePrice: Int,

    @SerializedName("description")
    val description: String,

    @SerializedName("avgRating")
    val avgRating: Float,

    @SerializedName("imgUrl")
    val imgUrl: String,

    @SerializedName("like")
    val like: Boolean
)

// 책 상세 응답 DTO (API 응답 구조에 맞춤)
data class BookDetailResponseDto(
    @SerializedName("id")
    val id: Long,

    @SerializedName("title")
    val title: String,

    @SerializedName("author")
    val author: String,

    @SerializedName("publisher")
    val publisher: String,

    @SerializedName("publishedDate")
    val publishedDate: String,

    @SerializedName("price")
    val price: Int,

    @SerializedName("salePrice")
    val salePrice: Int,

    @SerializedName("description")
    val description: String,

    @SerializedName("avgRating")
    val avgRating: Float,

    @SerializedName("imgUrl")
    val imgUrl: String,

    @SerializedName("like")
    val like: Boolean
) {
    fun toDomainModel(): BookDetail? {
        // 날짜 포맷 변환 (2025-05-24 -> 2025년 05월 24일)
        val formattedDate = try {
            val parts = this.publishedDate.split("-")
            if (parts.size == 3) {
                "${parts[0]}년 ${parts[1]}월 ${parts[2]}일"
            } else {
                this.publishedDate
            }
        } catch (e: Exception) {
            this.publishedDate
        }

        return BookDetail(
            id = this.id,
            title = this.title,
            author = this.author,
            rating = this.avgRating,
            price = "${this.salePrice}원", // 할인가를 메인 가격으로
            originalPrice = if (this.price != this.salePrice) "${this.price}원" else null, // 원가가 다르면 표시
            description = this.description,
            imageUrl = this.imgUrl,
            totalRating = this.avgRating,
            ratingBreakdown = mapOf(), // API에서 제공하지 않으므로 빈 맵
            isLiked = this.like, // 🔥 여기가 중요! API의 like 필드가 올바르게 매핑되는지 확인
            category = "", // API에서 제공하지 않으므로 빈 문자열
            isAvailable = true, // 기본값
            publisher = this.publisher, // 추가 필드
            publishDate = formattedDate // 추가 필드
        )
    }
}

// 책 상세 응답 DTO
data class BookDetailDto(
    @SerializedName("id")
    val id: Long, // Int -> Long

    @SerializedName("title")
    val title: String,

    @SerializedName("author")
    val author: String,

    @SerializedName("price")
    val price: Int,

    @SerializedName("originalPrice")
    val originalPrice: Int?,

    @SerializedName("imageUrl")
    val imageUrl: String,

    @SerializedName("rating")
    val rating: Float,

    @SerializedName("description")
    val description: String,

    @SerializedName("category")
    val category: String,

    @SerializedName("totalRating")
    val totalRating: Float,

    @SerializedName("ratingBreakdown")
    val ratingBreakdown: Map<String, Int>,

    @SerializedName("isLiked")
    val isLiked: Boolean,

    @SerializedName("isAvailable")
    val isAvailable: Boolean
)

// 리뷰 DTO
data class ReviewDto(
    @SerializedName("reviewId")
    val reviewId: Long,

    @SerializedName("userId")
    val userId: Long,

    @SerializedName("writer")
    val writer: String,

    @SerializedName("rating")
    val rating: Int,

    @SerializedName("content")
    val content: String,

    @SerializedName("createdAt")
    val createdAt: String
)

// 리뷰 작성 요청 DTO
data class CreateReviewRequest(
    @SerializedName("bookId")
    val bookId: Long,

    @SerializedName("userId")
    val userId: Long,

    @SerializedName("content")
    val content: String,

    @SerializedName("rating")
    val rating: Int
)

// 장바구니 조회 응답 DTO
data class CartResponseDto(
    @SerializedName("cartId")
    val cartId: Long,

    @SerializedName("bookId")
    val bookId: Long,

    @SerializedName("title")
    val title: String,

    @SerializedName("author")
    val author: String,

    @SerializedName("imgUrl")
    val imgUrl: String,

    @SerializedName("quantity")
    val quantity: Int,

    @SerializedName("unitPrice")
    val unitPrice: Int,

    @SerializedName("totalPrice")
    val totalPrice: Int
)

// 장바구니 수량 변경 요청 DTO
data class UpdateCartQuantityRequest(
    @SerializedName("quantity")
    val quantity: Int
)

// 주문 요청 DTO
data class CreateOrderRequest(
    @SerializedName("userId")
    val userId: Long,

    @SerializedName("details")
    val details: List<OrderDetailRequest>
)

// 주문 상세 요청 DTO
data class OrderDetailRequest(
    @SerializedName("id")
    val id: Long, // cartId를 사용

    @SerializedName("orderId")
    val orderId: Long, // 0으로 설정 (서버에서 생성)

    @SerializedName("bookId")
    val bookId: Long,

    @SerializedName("quantity")
    val quantity: Int
)

// 찜한 책 조회 응답 DTO
data class BookLikeResponseDto(
    @SerializedName("bookLikeId")
    val bookLikeId: Long,

    @SerializedName("bookId")
    val bookId: Long,

    @SerializedName("title")
    val title: String,

    @SerializedName("author")
    val author: String,

    @SerializedName("price")
    val price: Int,

    @SerializedName("salePrice")
    val salePrice: Int,

    @SerializedName("averageRating")
    val averageRating: Float,

    @SerializedName("imgUrl")
    val imgUrl: String
)

// 찜하기 추가 요청 DTO
data class AddBookLikeRequest(
    @SerializedName("userId")
    val userId: Long,

    @SerializedName("bookId")
    val bookId: Long
)

// 장바구니 추가 요청 DTO
data class AddToCartRequest(
    @SerializedName("userId")
    val userId: Long,

    @SerializedName("bookId")
    val bookId: Long,

    @SerializedName("quantity")
    val quantity: Int
)