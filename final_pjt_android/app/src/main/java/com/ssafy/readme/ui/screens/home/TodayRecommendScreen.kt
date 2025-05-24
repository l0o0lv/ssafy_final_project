package com.ssafy.readme.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.ssafy.readme.ui.theme.GrayColor
import com.ssafy.readme.ui.theme.MainColor
import com.ssafy.readme.viewmodel.HomeViewModel
import com.ssafy.readme.viewmodel.ReviewViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayRecommendScreen(
    onBackClick: () -> Unit = {},
    onWishlistClick: () -> Unit = {},
    onPurchaseClick: () -> Unit = {},
    homeViewModel: HomeViewModel,
    reviewViewModel: ReviewViewModel = viewModel()
) {
    val uiState by homeViewModel.uiState.collectAsState()
    val reviewUiState by reviewViewModel.uiState.collectAsState()

    // 오늘의 추천 책 정보 (API에서 가져온 실제 데이터)
    val todayBook = uiState.todayRecommendedBook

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
                    CircularProgressIndicator(color = MainColor)
                }
            }

            todayBook != null -> {
                // 스크롤 가능한 콘텐츠
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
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
                                text = "${todayBook.rating}${if (todayBook.reviewCount > 0) " (${todayBook.reviewCount}명)" else ""}",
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
                                    text = todayBook.price,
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
                                    homeViewModel.toggleTodayBookWishlist()
                                    onWishlistClick()
                                },
                                modifier = Modifier.weight(1f),
                                border = BorderStroke(
                                    1.dp,
                                    if (todayBook.isWishlisted) Color.Red else Color.Gray.copy(alpha = 0.3f)
                                ),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = if (todayBook.isWishlisted) Color.Red else Color.Black
                                )
                            ) {
                                Icon(
                                    imageVector = if (todayBook.isWishlisted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = if (todayBook.isWishlisted) Color.Red else Color.Black
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (todayBook.isWishlisted) "찜 완료" else "찜하기",
                                    fontSize = 14.sp
                                )
                            }

                            Button(
                                onClick = onPurchaseClick,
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
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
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