package com.ssafy.readme.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.outlined.Star
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.ssafy.readme.ui.screens.shop.QuantitySelector
import com.ssafy.readme.ui.theme.MainColor

data class BookDetail(
    val id: Int,
    val title: String,
    val author: String,
    val rating: Float,
    val price: String,
    val originalPrice: String? = null,
    val description: String,
    val backgroundColor: Color = Color.Gray,
    val totalRating: Float = 4.5f,
    val ratingBreakdown: Map<Int, Int> = mapOf()
)

data class ReviewDetail(
    val id: Int,
    val reviewer: String,
    val date: String,
    val rating: Int,
    val content: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetailScreen(
    bookId: Int = 1,
    onBackClick: () -> Unit = {},
    onWishlistClick: () -> Unit = {},
    onPurchaseClick: () -> Unit = {}
) {
    val book = getSampleBookDetail(bookId)
    val reviews = getSampleReviews()
    val quantitySelector = remember { mutableStateOf(1) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // 상단 툴바
        CenterAlignedTopAppBar(
            title = {
                Text(
                    text = "그림자의 축: 장편단 기억들",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black
                )
            },
            navigationIcon = {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "뒤로가기",
                        tint = Color.Black
                    )
                }
            },
            actions = {
                IconButton(onClick = onWishlistClick) {
                    Icon(
                        imageVector = Icons.Default.FavoriteBorder,
                        contentDescription = "찜하기",
                        tint = Color.Black
                    )
                }
            },
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                containerColor = Color.White
            )
        )

        // 스크롤 가능한 콘텐츠
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                // 책 이미지와 기본 정보
                BookInfoSection(book = book)
            }

            item {
                // 수량 선택기
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "수량",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Black
                    )
                    QuantitySelector(
                        quantity = quantitySelector.value,
                        onQuantityChange = { quantitySelector.value = it }
                    )
                }
            }

            item {
                HorizontalDivider(
                    color = Color.Gray.copy(alpha = 0.2f),
                    thickness = 1.dp
                )
            }

            item {
                // 줄거리
                Column {
                    Text(
                        text = "줄거리",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = book.description,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = Color.Black.copy(alpha = 0.8f)
                    )
                }
            }

            item {
                HorizontalDivider(
                    color = Color.Gray.copy(alpha = 0.2f),
                    thickness = 1.dp
                )
            }

            item {
                // 리뷰 섹션
                ReviewSection(
                    book = book,
                    reviews = reviews
                )
            }
        }

        // 하단 구매 버튼
        BottomPurchaseSection(
            totalPrice = "${
                (book.price.replace(",", "").replace("원", "").toInt() * quantitySelector.value)
            }원",
            onPurchaseClick = onPurchaseClick
        )
    }
}

@Composable
fun BookInfoSection(book: BookDetail) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 책 이미지
        Box(
            modifier = Modifier
                .width(120.dp)
                .height(160.dp)
                .background(
                    book.backgroundColor,
                    RoundedCornerShape(8.dp)
                )
                .shadow(4.dp, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = book.title.take(6),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
        }

        // 책 정보
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = book.title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = book.author,
                fontSize = 14.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 별점
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(5) { index ->
                    Icon(
                        imageVector = if (index < book.rating) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = null,
                        tint = Color(0xFFFFD700),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 가격 정보
            if (book.originalPrice != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = book.originalPrice,
                        fontSize = 14.sp,
                        color = Color.Gray,
                        textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
            }

            Text(
                text = book.price,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }
    }
}


@Composable
fun ReviewSection(
    book: BookDetail,
    reviews: List<ReviewDetail>
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "리뷰",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Text(
                text = "모든 리뷰보기",
                fontSize = 14.sp,
                color = MainColor
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 평점 요약
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = book.totalRating.toString(),
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(5) { index ->
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = Color(0xFFFFD700),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // 평점 분포
                val ratingData = listOf(
                    5 to 72,
                    4 to 18,
                    3 to 7,
                    2 to 2,
                    1 to 1
                )

                ratingData.forEach { (rating, percentage) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = rating.toString(),
                            fontSize = 12.sp,
                            color = Color.Gray,
                            modifier = Modifier.width(12.dp)
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        LinearProgressIndicator(
                            progress = percentage / 100f,
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp),
                            color = MainColor,
                            trackColor = Color.Gray.copy(alpha = 0.2f)
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = "${percentage}%",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            modifier = Modifier.width(30.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            ReviewButton(book = book)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 개별 리뷰들
        reviews.take(3).forEach { review ->
            ReviewItem(review = review)
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun ReviewButton(book: BookDetail) {
    var showDialog by remember { mutableStateOf(false) }

    Button(
        onClick = { showDialog = true },
        colors = ButtonDefaults.buttonColors(
            containerColor = MainColor
        ),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.height(40.dp)
    ) {
        Text(
            text = "리뷰 쓰기",
            fontSize = 12.sp,
            color = Color.White
        )
    }

    if (showDialog) {
        ReviewDialog(
            onDismiss = { showDialog = false },
            onSubmit = { rating, reviewText ->
                // 여기에 리뷰 제출 로직 추가
                println("별점: $rating, 리뷰: $reviewText")
                showDialog = false
            },
            book = book
        )
    }
}

@Composable
fun ReviewDialog(
    onDismiss: () -> Unit,
    onSubmit: (Int, String) -> Unit,
    book: BookDetail
) {
    var rating by remember { mutableStateOf(0) }
    var reviewText by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                // 제목
                Text(
                    text = "리뷰 작성",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 20.dp)
                )

                // 책 제목
                Text(
                    text = book.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // 별점 선택
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "별점:",
                        fontSize = 14.sp,
                        color = Color.Black,
                        modifier = Modifier.weight(1f)
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        repeat(5) { index ->
                            val starNumber = index + 1
                            Icon(
                                imageVector = if (starNumber <= rating) Icons.Filled.Star else Icons.Outlined.Star,
                                contentDescription = "${starNumber}점",
                                tint = if (starNumber <= rating) Color(0xFFFFD700) else Color.Gray,
                                modifier = Modifier
                                    .size(24.dp)
                                    .clickable { rating = starNumber }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 리뷰 텍스트
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "리뷰:",
                        fontSize = 14.sp,
                        color = Color.Black,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = reviewText,
                    onValueChange = { reviewText = it },
                    placeholder = {
                        Text(
                            "리뷰를 작성해주세요",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    maxLines = 4,
                    textStyle = TextStyle(fontSize = 14.sp),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF6366F1),
                        unfocusedBorderColor = Color.Gray
                    )
                )

                Spacer(modifier = Modifier.height(20.dp))

                // 버튼들
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFE5E7EB)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "취소",
                            fontSize = 14.sp,
                            color = Color.Black
                        )
                    }

                    Button(
                        onClick = {
                            if (rating > 0) {
                                onSubmit(rating, reviewText)
                            }
                        },
                        enabled = rating > 0,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF6366F1),
                            disabledContainerColor = Color(0xFFE5E7EB)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "등록하기",
                            fontSize = 14.sp,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ReviewItem(review: ReviewDetail) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = review.reviewer,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black
            )
            Text(
                text = review.date,
                fontSize = 12.sp,
                color = Color.Gray
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(5) { index ->
                Icon(
                    imageVector = if (index < review.rating) Icons.Default.Star else Icons.Default.StarBorder,
                    contentDescription = null,
                    tint = Color(0xFFFFD700),
                    modifier = Modifier.size(12.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = review.content,
            fontSize = 14.sp,
            lineHeight = 18.sp,
            color = Color.Black.copy(alpha = 0.8f)
        )
    }
}

@Composable
fun BottomPurchaseSection(
    totalPrice: String,
    onPurchaseClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "총 금액",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
                Text(
                    text = totalPrice,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }

            Button(
                onClick = onPurchaseClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MainColor
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .height(48.dp)
                    .width(150.dp)
            ) {
                Text(
                    text = "장바구니 넣기",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White
                )
            }
        }
    }
}

// 샘플 데이터
private fun getSampleBookDetail(id: Int): BookDetail {
    return BookDetail(
        id = id,
        title = "그림자의 축: 장편단 기억들",
        author = "김민수",
        rating = 4.5f,
        price = "18,000원",
        originalPrice = "20,000원",
        description = "이번에 새롭게 출간되는 소설로 현대인의 심리를 깊이 있게 다룬 작품입니다. 작가는 우리가 일상에서 느끼는 복잡한 감정들과 인간관계의 미묘한 변화를 섬세하게 그려냅니다. 특히 도시에서 살아가는 현대인들이 겪는 소외감과 연결에 대한 갈망을 통해 독자들에게 깊은 공감을 불러일으킵니다.",
        backgroundColor = Color(0xFF8B5CF6)
    )
}

private fun getSampleReviews(): List<ReviewDetail> {
    return listOf(
        ReviewDetail(
            id = 1,
            reviewer = "독서매니아",
            date = "2024.03.15",
            rating = 5,
            content = "정말 감동적인 소설이었습니다. 작가의 섬세한 심리 묘사가 인상적이고, 현대인의 고독감을 너무나 잘 표현했다고 생각합니다."
        ),
        ReviewDetail(
            id = 2,
            reviewer = "책사랑",
            date = "2024.03.12",
            rating = 4,
            content = "스토리 전개가 흥미롭고 몰입도가 높았습니다. 다만 중간 부분이 조금 늘어진다는 느낌이 있어서 별 하나 뺐습니다."
        ),
        ReviewDetail(
            id = 3,
            reviewer = "문학소녀",
            date = "2024.03.10",
            rating = 5,
            content = "올해 읽은 책 중에서 가장 좋았습니다. 캐릭터들이 너무 생생하고 현실적이어서 마치 실제 인물들을 보는 것 같았어요."
        )
    )
}

@Preview(showBackground = true)
@Composable
fun BookDetailScreenPreview() {
    BookDetailScreen()
}