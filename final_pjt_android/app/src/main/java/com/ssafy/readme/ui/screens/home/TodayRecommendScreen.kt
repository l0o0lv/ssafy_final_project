package com.ssafy.readme.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.ssafy.readme.ui.components.LoadingProgress
import com.ssafy.readme.ui.theme.MainColor
import com.ssafy.readme.viewmodel.CartViewModel
import com.ssafy.readme.viewmodel.HomeViewModel
import com.ssafy.readme.viewmodel.LikeViewModel
import com.ssafy.readme.viewmodel.ReviewViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayRecommendScreen(
    onBackClick: () -> Unit = {},
    onWishlistClick: () -> Unit = {},
    onPurchaseClick: () -> Unit = {},
    homeViewModel: HomeViewModel,
    reviewViewModel: ReviewViewModel = viewModel(),
    likeViewModel: LikeViewModel = viewModel(),
    cartViewModel: CartViewModel = viewModel() // CartViewModel 추가
) {
    val uiState by homeViewModel.uiState.collectAsState()
    val reviewUiState by reviewViewModel.uiState.collectAsState()
    val likeUiState by likeViewModel.uiState.collectAsState()
    val cartUiState by cartViewModel.uiState.collectAsState() // CartViewModel 상태 추가

    // 오늘의 추천 책 정보 (API에서 가져온 실제 데이터)
    val todayBook = uiState.todayRecommendedBook

    // 현재 찜하기 상태를 결정하는 로직
    val currentLikeState =
        remember(todayBook?.isWishlisted, likeUiState.likedBooks, todayBook?.id) {
            val bookFromHome = todayBook?.isWishlisted ?: false
            val bookInLikeList = todayBook?.let { book ->
                likeUiState.likedBooks.any { it.id == book.id }
            } ?: false

            // LikeViewModel의 찜 목록에 있으면 true, 없으면 HomeViewModel의 상태 사용
            bookInLikeList || bookFromHome
        }

    // 화면 진입 시 데이터가 없으면 새로고침
    LaunchedEffect(Unit) {
        if (todayBook == null && !uiState.isLoading) {
            homeViewModel.refreshHomeData()
        }
    }

    // 책 정보가 로드되면 리뷰도 로드
    LaunchedEffect(todayBook?.id) {
        todayBook?.let { book ->
            reviewViewModel.loadBookReviews(book.id)
        }
    }

    // LikeViewModel의 성공/에러 메시지 처리
    LaunchedEffect(likeUiState.successMessage) {
        likeUiState.successMessage?.let {
            delay(2000)
            likeViewModel.clearMessage()
        }
    }

    // CartViewModel의 성공/에러 메시지 처리
    LaunchedEffect(cartUiState.successMessage) {
        cartUiState.successMessage?.let {
            delay(2000)
            cartViewModel.clearMessage()
        }
    }

    // LikeViewModel의 찜하기 상태 변경을 감지하여 HomeViewModel 상태 동기화
    LaunchedEffect(likeUiState.likedBooks) {
        val currentBook = todayBook
        if (currentBook != null) {
            val isBookInLikeList = likeUiState.likedBooks.any { it.id == currentBook.id }

            // HomeViewModel의 상태와 LikeViewModel의 상태가 다르면 동기화
            if (currentBook.isWishlisted != isBookInLikeList) {
                homeViewModel.updateTodayBookLikeState(isBookInLikeList)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // 상단 툴바
        TopAppBar(
            title = {
                Text(
                    text = "오늘의 추천",
                    fontSize = 18.sp,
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
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.White
            )
        )

        when {
            uiState.isLoading -> {
                // 로딩 상태
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    LoadingProgress()
                }
            }

            todayBook != null -> {
                // 스크롤 가능한 콘텐츠
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 성공 메시지 표시 (Like 또는 Cart 관련)
                    val displayMessage = likeUiState.successMessage ?: cartUiState.successMessage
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
                        // 책 이미지 (네트워크 이미지)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(280.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (todayBook.imageUrl.isNotBlank()) {
                                AsyncImage(
                                    model = ImageRequest.Builder(LocalContext.current)
                                        .data(todayBook.imageUrl)
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = todayBook.title,
                                    modifier = Modifier
                                        .width(180.dp)
                                        .height(260.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .shadow(8.dp, RoundedCornerShape(8.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                // 기본 이미지 (API 이미지가 없는 경우)
                                Box(
                                    modifier = Modifier
                                        .width(180.dp)
                                        .height(260.dp)
                                        .background(
                                            Color(0xFF1E3A5F),
                                            RoundedCornerShape(8.dp)
                                        )
                                        .shadow(8.dp, RoundedCornerShape(8.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "책",
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    item {
                        // 책 제목과 작가 (API 데이터 사용)
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = todayBook.title,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${todayBook.author} 지음",
                                fontSize = 14.sp,
                                color = Color.Gray
                            )
                        }
                    }

                    item {
                        // 별점 (API 데이터 사용)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            repeat(5) { index ->
                                Icon(
                                    imageVector = if (index < todayBook.rating.toInt()) Icons.Default.Star else Icons.Default.StarBorder,
                                    contentDescription = null,
                                    tint = Color(0xFFFFD700),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${
                                    String.format(
                                        "%.1f",
                                        todayBook.rating
                                    )
                                }${if (todayBook.reviewCount > 0) " (${todayBook.reviewCount}명)" else ""}",
                                fontSize = 14.sp,
                                color = Color.Gray
                            )
                        }
                    }

                    item {
                        // 책 정보 (API 데이터 사용)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "출판사",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                                Text(
                                    text = todayBook.publisher.ifBlank { "정보 없음" },
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.Black
                                )
                            }
                            Column {
                                Text(
                                    text = "출판일",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                                Text(
                                    text = todayBook.publishDate.ifBlank { "정보 없음" },
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.Black
                                )
                            }
                        }
                    }

                    item {
                        // 가격 정보 (API 데이터 사용)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "판매가",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                                Text(
                                    text = "${
                                        String.format(
                                            "%,d",
                                            (todayBook.price.replace(",", "").replace("원", "")
                                                .toInt())
                                        )
                                    }원",
//                                    todayBook.price,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF6B46C1)
                                )
                            }
                            if (todayBook.pageCount > 0) {
                                Column {
                                    Text(
                                        text = "페이지",
                                        fontSize = 12.sp,
                                        color = Color.Gray
                                    )
                                    Text(
                                        text = "${todayBook.pageCount}쪽",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color.Black
                                    )
                                }
                            }
                        }
                    }

                    item {
                        // 액션 버튼들
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    // 현재 상태에 따라 적절한 동작 수행
                                    if (currentLikeState) {
                                        // 현재 찜한 상태라면 찜 해제
                                        likeViewModel.toggleLike(todayBook.id)
                                    } else {
                                        // 현재 찜하지 않은 상태라면 찜 추가
                                        likeViewModel.addBookLike(todayBook.id)
                                    }

                                    onWishlistClick()
                                },
                                modifier = Modifier.weight(1f),
                                border = BorderStroke(
                                    1.dp,
                                    if (currentLikeState) MainColor else Color.Gray.copy(alpha = 0.3f)
                                ),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = if (currentLikeState) MainColor else Color.Black
                                )
                            ) {
                                Icon(
                                    imageVector = if (currentLikeState) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = if (currentLikeState) MainColor else Color.Black
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (currentLikeState) "찜 완료" else "찜하기",
                                    fontSize = 14.sp
                                )
                            }

                            Button(
                                onClick = {
                                    // 장바구니 담기 실행
                                    cartViewModel.addBookToCart(todayBook.id, 1)
                                    onPurchaseClick()
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MainColor
                                ),
                            ) {
                                Text(
                                    text = "장바구니 넣기",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    item {
                        // 책 소개 (API 데이터 사용)
                        Column {
                            Text(
                                text = "책 소개",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = todayBook.description.ifBlank {
                                    "이 책에 대한 상세한 소개가 준비 중입니다. 곧 업데이트될 예정이니 조금만 기다려주세요."
                                },
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                color = Color.Black.copy(alpha = 0.8f)
                            )

                            // 카테고리 정보가 있으면 표시
                            if (todayBook.category.isNotBlank()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "카테고리: ${todayBook.category}",
                                    fontSize = 14.sp,
                                    color = Color(0xFF6B46C1),
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    item {
                        HorizontalDivider(
                            color = Color.Gray.copy(alpha = 0.2f),
                            thickness = 1.dp
                        )
                    }

                    item {
                        // 독자 리뷰 섹션
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "독자 리뷰 (${reviewUiState.reviews.size})",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                            if (reviewUiState.reviews.isNotEmpty()) {
                                Text(
                                    text = "더보기",
                                    fontSize = 12.sp,
                                    color = Color(0xFF6B46C1)
                                )
                            }
                        }
                    }

                    // 리뷰 로딩 상태
                    if (reviewUiState.isLoading) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    color = MainColor,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }

                    // 실제 리뷰 아이템들 (API 데이터 사용)
                    if (reviewUiState.reviews.isNotEmpty()) {
                        items(reviewUiState.reviews.take(3)) { review ->
                            ReviewItem(
                                reviewer = review.reviewer,
                                date = review.date,
                                rating = review.rating,
                                content = review.content
                            )
                        }
                    } else if (!reviewUiState.isLoading) {
                        // 리뷰가 없는 경우
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "아직 리뷰가 없습니다. 첫 번째 리뷰를 작성해보세요!",
                                    fontSize = 14.sp,
                                    color = Color.Gray,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    // 바텀 여백
                    item {
                        Spacer(modifier = Modifier.height(32.dp))
                    }
                }
            }

            uiState.errorMessage != null -> {
                // 에러 상태
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "오늘의 추천 도서를 불러올 수 없습니다",
                            fontSize = 16.sp,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { homeViewModel.refreshHomeData() },
                            colors = ButtonDefaults.buttonColors(containerColor = MainColor)
                        ) {
                            Text("다시 시도", color = Color.White)
                        }
                    }
                }
            }

            else -> {
                // 데이터 없음 상태
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "오늘의 추천 도서 정보가 없습니다",
                            fontSize = 16.sp,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { homeViewModel.refreshHomeData() },
                            colors = ButtonDefaults.buttonColors(containerColor = MainColor)
                        ) {
                            Text("새로고침", color = Color.White)
                        }
                    }
                }
            }
        }
    }

    // 에러 메시지 다이얼로그 (Like 또는 Cart 관련)
    val displayError = likeUiState.errorMessage ?: cartUiState.errorMessage
    if (displayError != null) {
        AlertDialog(
            onDismissRequest = {
                likeViewModel.clearMessage()
                cartViewModel.clearMessage()
            },
            title = { Text("알림") },
            text = { Text(displayError) },
            confirmButton = {
                TextButton(onClick = {
                    likeViewModel.clearMessage()
                    cartViewModel.clearMessage()
                }) {
                    Text("확인")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    homeViewModel.refreshHomeData()
                    likeViewModel.refreshLikedBooks()
                    cartViewModel.refreshCart()
                }) {
                    Text("다시 시도")
                }
            }
        )
    }
}

@Composable
fun ReviewItem(
    reviewer: String,
    date: String,
    rating: Int,
    content: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(5) { index ->
                    Icon(
                        imageVector = if (index < rating) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = null,
                        tint = Color(0xFFFFD700),
                        modifier = Modifier.size(12.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = reviewer,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black
                )
            }
            Text(
                text = date,
                fontSize = 10.sp,
                color = Color.Gray
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = content,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            color = Color.Black.copy(alpha = 0.8f)
        )
    }
}

@Preview
@Composable
fun TodayRecommendScreenPreview() {
    // Preview는 단순하게 유지
}