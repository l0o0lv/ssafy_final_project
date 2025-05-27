package com.ssafy.readme.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Star
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.ssafy.readme.ui.components.LoadingProgress
import com.ssafy.readme.ui.screens.shop.QuantitySelector
import com.ssafy.readme.ui.theme.MainColor
import com.ssafy.readme.viewmodel.BookDetailViewModel
import com.ssafy.readme.viewmodel.LikeViewModel
import com.ssafy.readme.viewmodel.CartViewModel
import com.ssafy.readme.viewmodel.ReviewViewModel
import com.ssafy.readme.viewmodel.BookDetail
import com.ssafy.readme.viewmodel.ReviewDetail
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetailScreen(
    bookId: Long = 1,
    onBackClick: () -> Unit = {},
    onWishlistClick: () -> Unit = {},
    onPurchaseClick: () -> Unit = {},
    bookDetailViewModel: BookDetailViewModel = viewModel(),
    likeViewModel: LikeViewModel = viewModel(),
    cartViewModel: CartViewModel = viewModel(),
    reviewViewModel: ReviewViewModel = viewModel()
) {
    val bookUiState by bookDetailViewModel.uiState.collectAsState()
    val reviewUiState by reviewViewModel.uiState.collectAsState()
    val likeUiState by likeViewModel.uiState.collectAsState()

    // 현재 찜하기 상태를 결정하는 로직
    val currentLikeState = remember(bookUiState.book?.isLiked, likeUiState.likedBooks) {
        val bookFromDetail = bookUiState.book?.isLiked ?: false
        val bookInLikeList = likeUiState.likedBooks.any { it.id == bookId }

        // LikeViewModel의 찜 목록에 있으면 true, 없으면 BookDetail의 상태 사용
        bookInLikeList || bookFromDetail
    }

    // 화면 진입 시 책 정보 및 리뷰 로드
    LaunchedEffect(bookId) {
        bookDetailViewModel.loadBookDetail(bookId)
        reviewViewModel.loadBookReviews(bookId)
    }

    // 성공/에러 메시지 표시 (BookDetail)
    LaunchedEffect(bookUiState.successMessage) {
        bookUiState.successMessage?.let {
            delay(2000)
            bookDetailViewModel.clearMessage()
        }
    }

    // LikeViewModel의 성공/에러 메시지도 처리
    LaunchedEffect(likeUiState.successMessage) {
        likeUiState.successMessage?.let {
            delay(2000)
            likeViewModel.clearMessage()
        }
    }

    // LikeViewModel의 찜하기 상태 변경을 감지하여 BookDetail 상태 동기화
    LaunchedEffect(likeUiState.likedBooks) {
        val currentBook = bookUiState.book
        if (currentBook != null) {
            val isBookInLikeList = likeUiState.likedBooks.any { it.id == currentBook.id }

            // BookDetail의 상태와 LikeViewModel의 상태가 다르면 동기화
            if (currentBook.isLiked != isBookInLikeList) {
                bookDetailViewModel.updateLikeState(isBookInLikeList)
            }
        }
    }

    LaunchedEffect(reviewUiState.successMessage) {
        if (reviewUiState.successMessage != null) {
            // 리뷰 작성이 성공하면 책 정보를 새로고침하여 평균 평점 업데이트
            bookDetailViewModel.refreshBookDetail()
        }
    }

    if (bookUiState.isLoading && reviewUiState.isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            LoadingProgress()
        }
        return
    }

    bookUiState.book?.let { book ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
        ) {
            // 상단 툴바
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = book.title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Black,
                        maxLines = 1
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
                    IconButton(
                        onClick = {
                            // 현재 상태에 따라 적절한 동작 수행
                            if (currentLikeState) {
                                // 현재 찜한 상태라면 찜 해제
                                likeViewModel.toggleLike(book.id)
                            } else {
                                // 현재 찜하지 않은 상태라면 찜 추가
                                likeViewModel.addBookLike(book.id)
                            }


                            onWishlistClick()
                        }
                    ) {
                        Icon(
                            imageVector = if (currentLikeState) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "찜하기",
                            tint = if (currentLikeState) MainColor else Color.Black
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
                // 성공 메시지 표시 (BookDetail 또는 Like 관련)
                val displayMessage = bookUiState.successMessage ?: likeUiState.successMessage
                if (displayMessage != null) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E8)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "성공",
                                    tint = Color(0xFF2E7D32),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = displayMessage,
                                    fontSize = 14.sp,
                                    color = Color(0xFF2E7D32),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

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
                            quantity = bookUiState.quantity,
                            onQuantityChange = bookDetailViewModel::updateQuantity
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
                            text = book.description.replace("\\n", "\n"),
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
                        reviews = reviewUiState.reviews,
                        isReviewLoading = reviewUiState.isLoading,
                        isReviewSubmitting = reviewUiState.isSubmitting,
                        reviewErrorMessage = reviewUiState.errorMessage,
                        reviewSuccessMessage = reviewUiState.successMessage,
                        onRefreshReviews = { reviewViewModel.refreshReviews(bookId) },
                        onSubmitReview = { rating, reviewText ->
                            reviewViewModel.submitReview(bookId, rating, reviewText)
                        },
                        onClearReviewMessage = { reviewViewModel.clearMessage() }
                    )
                }
            }

            // 하단 구매 버튼
            BottomPurchaseSection(
                // 총 금액 10,000원 형태로 표시
                totalPrice = "${
                    String.format(
                        "%,d",
                        (book.price.replace(",", "").replace("원", "")
                            .toInt() * bookUiState.quantity)
                    )
                }원",
                onPurchaseClick = {
                    bookDetailViewModel.addToCart()
                    cartViewModel.refreshCart()
                    onPurchaseClick()
                }
            )
        }
    }

    // 에러 메시지 다이얼로그 (BookDetail 또는 Like 관련)
    val displayError = bookUiState.errorMessage ?: likeUiState.errorMessage
    if (displayError != null) {
        AlertDialog(
            onDismissRequest = {
                bookDetailViewModel.clearMessage()
                likeViewModel.clearMessage()
            },
            title = { Text("알림") },
            text = { Text(displayError) },
            confirmButton = {
                TextButton(onClick = {
                    bookDetailViewModel.clearMessage()
                    likeViewModel.clearMessage()
                }) {
                    Text("확인")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    bookDetailViewModel.refreshBookDetail()
                    reviewViewModel.refreshReviews(bookId)
                    likeViewModel.refreshLikedBooks()
                }) {
                    Text("다시 시도")
                }
            }
        )
    }
}

@Composable
fun BookInfoSection(book: BookDetail) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 책 이미지 (네트워크 이미지)
        AsyncImage(
            model = book.imageUrl,
            contentDescription = book.title,
            modifier = Modifier
                .width(120.dp)
                .height(160.dp)
                .clip(RoundedCornerShape(8.dp))
                .shadow(4.dp, RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop
        )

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

            // 출판사 정보 (API에서 제공)
            if (book.publisher.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = book.publisher,
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            // 출간일 정보 (API에서 제공)
            if (book.publishDate.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = book.publishDate,
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 별점
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(5) { index ->
                    Icon(
                        imageVector = if (index < book.rating.toInt()) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = null,
                        tint = Color(0xFFFFD700),
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = String.format("%.1f", book.rating),
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 가격 정보
            if (book.originalPrice != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${
                            String.format(
                                "%,d",
                                (book.originalPrice.replace(",", "").replace("원", "")
                                    .toInt())
                            )
                        }원",

                        fontSize = 14.sp,
                        color = Color.Gray,
                        textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
            }

            Text(
                text = "${
                    String.format(
                        "%,d",
                        (book.price.replace(",", "").replace("원", "")
                            .toInt())
                    )
                }원",
//                book.price,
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
    reviews: List<ReviewDetail>,
    isReviewLoading: Boolean,
    isReviewSubmitting: Boolean,
    reviewErrorMessage: String?,
    reviewSuccessMessage: String?,
    onRefreshReviews: () -> Unit,
    onSubmitReview: (Int, String) -> Unit,
    onClearReviewMessage: () -> Unit
) {
    // 성공 메시지 자동 사라짐
    LaunchedEffect(reviewSuccessMessage) {
        if (reviewSuccessMessage != null) {
            kotlinx.coroutines.delay(2000)
            onClearReviewMessage()
        }
    }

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

        // 성공 메시지 표시
        if (reviewSuccessMessage != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E8)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = reviewSuccessMessage,
                    fontSize = 14.sp,
                    color = Color(0xFF2E7D32),
                    modifier = Modifier.padding(12.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // 평점 요약
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = String.format("%.1f", book.totalRating),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(5) { index ->
                        val starNumber = index + 1
                        Icon(
                            imageVector = if (starNumber <= book.totalRating.toInt()) {
                                Icons.Default.Star
                            } else if (starNumber - 1 < book.totalRating && book.totalRating < starNumber) {
                                // 반별은 구현이 복잡하므로 일단 빈 별로 처리
                                Icons.Default.StarBorder
                            } else {
                                Icons.Default.StarBorder
                            },
                            contentDescription = null,
                            tint = if (starNumber <= book.totalRating.toInt()) {
                                Color(0xFFFFD700)
                            } else {
                                Color.Gray
                            },
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))


                // 평점 분포 (리뷰 데이터로 직접 계산)
                if (reviews.isNotEmpty()) {
                    // 1~5점까지 각 평점별 개수 계산
                    val ratingCounts = reviews.groupingBy { it.rating }.eachCount()
                    val totalReviews = reviews.size

                    // 5점부터 1점까지 내림차순으로 표시
                    (5 downTo 1).forEach { rating ->
                        val count = ratingCounts[rating] ?: 0
                        val percentage = if (totalReviews > 0) (count * 100) / totalReviews else 0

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

                            Spacer(modifier = Modifier.width(4.dp))

                            LinearProgressIndicator(
                                progress = percentage / 100f,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(4.dp),
                                color = MainColor,
                                trackColor = Color.Gray.copy(alpha = 0.2f)
                            )

                            Spacer(modifier = Modifier.width(4.dp))

                            Text(
                                text = "${percentage}%",
                                fontSize = 12.sp,
                                color = Color.Gray,
                                modifier = Modifier.width(32.dp)
                            )
                        }
                    }
                } else {
                    // 리뷰가 없을 때 표시할 내용 (선택사항)
                    Text(
                        text = "아직 평점 분포 데이터가 없습니다.",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            ReviewButton(
                book = book,
                onSubmitReview = onSubmitReview,
                isSubmitting = isReviewSubmitting
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 리뷰 로딩 상태
        when {
            isReviewLoading -> {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = MainColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            reviewErrorMessage != null -> {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "리뷰를 불러올 수 없습니다",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(onClick = onRefreshReviews) {
                        Text(
                            text = "다시 시도",
                            color = MainColor
                        )
                    }
                }
            }

            reviews.isEmpty() -> {
                Text(
                    text = "아직 리뷰가 없습니다. 첫 번째 리뷰를 작성해보세요!",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            else -> {
                // 개별 리뷰들 (최대 3개만 표시)
                reviews.take(3).forEach { review ->
                    ReviewItem(review = review)
                    Spacer(modifier = Modifier.height(16.dp))
                }

                if (reviews.size > 3) {
                    Text(
                        text = "리뷰 ${reviews.size - 3}개 더 보기",
                        fontSize = 14.sp,
                        color = MainColor,
                        modifier = Modifier.clickable {
                            // TODO: 전체 리뷰 페이지로 이동
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ReviewButton(
    book: BookDetail,
    onSubmitReview: (Int, String) -> Unit,
    isSubmitting: Boolean = false
) {
    var showDialog by remember { mutableStateOf(false) }

    Button(
        onClick = { showDialog = true },
        enabled = !isSubmitting,
        colors = ButtonDefaults.buttonColors(
            containerColor = MainColor,
            disabledContainerColor = Color.Gray
        ),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.height(40.dp)
    ) {
        if (isSubmitting) {
            CircularProgressIndicator(
                color = Color.White,
                modifier = Modifier.size(16.dp)
            )
        } else {
            Text(
                text = "리뷰 쓰기",
                fontSize = 12.sp,
                color = Color.White
            )
        }
    }

    if (showDialog) {
        ReviewDialog(
            onDismiss = { showDialog = false },
            onSubmit = { rating, reviewText ->
                onSubmitReview(rating, reviewText)
                showDialog = false
            },
            book = book,
            isSubmitting = isSubmitting
        )
    }
}

@Composable
fun ReviewDialog(
    onDismiss: () -> Unit,
    onSubmit: (Int, String) -> Unit,
    book: BookDetail,
    isSubmitting: Boolean = false
) {
    var rating by remember { mutableStateOf(0) }
    var reviewText by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = if (isSubmitting) {
            {}
        } else onDismiss) {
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
                                    .clickable(enabled = !isSubmitting) { rating = starNumber }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 리뷰 텍스트
                Text(
                    text = "리뷰:",
                    fontSize = 14.sp,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = reviewText,
                    onValueChange = { reviewText = it },
                    enabled = !isSubmitting,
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
                        focusedBorderColor = MainColor,
                        unfocusedBorderColor = Color.Gray,
                        disabledBorderColor = Color.Gray.copy(alpha = 0.5f)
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
                        enabled = !isSubmitting,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFE5E7EB),
                            disabledContainerColor = Color.Gray.copy(alpha = 0.5f)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "취소",
                            fontSize = 14.sp,
                            color = if (isSubmitting) Color.Gray else Color.Black
                        )
                    }

                    Button(
                        onClick = {
                            if (rating > 0 && !isSubmitting) {
                                onSubmit(rating, reviewText)
                            }
                        },
                        enabled = rating > 0 && !isSubmitting,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MainColor,
                            disabledContainerColor = Color(0xFFE5E7EB)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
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

@Preview(showBackground = true)
@Composable
fun BookDetailScreenPreview() {
    BookDetailScreen()
}