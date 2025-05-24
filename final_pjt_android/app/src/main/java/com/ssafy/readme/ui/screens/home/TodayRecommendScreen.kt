package com.ssafy.readme.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.ssafy.readme.ui.theme.GrayColor
import com.ssafy.readme.ui.theme.MainColor
import com.ssafy.readme.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayRecommendScreen(
    onBackClick: () -> Unit = {},
    onWishlistClick: () -> Unit = {},
    onPurchaseClick: () -> Unit = {},
    homeViewModel: HomeViewModel
) {
    val uiState by homeViewModel.uiState.collectAsState()

    // 오늘의 추천 책 정보 (별도로 관리되는 todayRecommendedBook 사용)
    val todayBook = uiState.todayRecommendedBook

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
                                // 기본 이미지 (기존 디자인)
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
                        // 책 제목과 작가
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
                        // 별점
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
                                text = "${todayBook.rating} (${todayBook.reviewCount}명)",
                                fontSize = 14.sp,
                                color = Color.Gray
                            )
                        }
                    }

                    item {
                        // 책 정보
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
                                    text = todayBook.publisher.ifBlank { "민디북하우스" },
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
                                    text = todayBook.publishDate.ifBlank { "2023년 3월 15일" },
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.Black
                                )
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "정가",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                                Text(
                                    text = "22,000원",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = GrayColor,
                                    textDecoration = TextDecoration.LineThrough
                                )
                            }
                            Column {
                                Text(
                                    text = "판매가",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                                Text(
                                    text = todayBook.price,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF6B46C1)
                                )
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
                                border = BorderStroke(1.dp, Color.Gray.copy(alpha = 0.3f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = Color.Black
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FavoriteBorder,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "찜하기",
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
                        // 책 소개
                        Column {
                            Text(
                                text = todayBook.description.ifBlank {
                                    "이 책은 현대인들이 내적 성찰과 사유에 관한 중요성에 대해 다루고 있습니다. 우리는 매일 수많은 생각들을 하지만, 그것들이 얼마나 깊이 있는 사유인지는 잘 모르는 경우가 많습니다. AI와 디지털 혁명 속에서도 변하지 않는 사람의 본질인 생각하는 능력에 대해 집중적으로 조명합니다."
                                },
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                color = Color.Black.copy(alpha = 0.8f)
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "이 책은 철학적 사유부터 일상적인 성찰까지, 우리의 생각 속에 숨어있는 무한한 영역에 대해 이야기합니다. 생각의 그림자라는 개념을 통해 우리가 생각한다는 것의 진정한 의미를 탐색하며, 현대인이 놓치기 쉬운 내면의 세계에 대한 경험들을 들려줍니다.",
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                color = Color.Black.copy(alpha = 0.8f)
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "저자 ${todayBook.author}은 여러 대학에서 강의하고 있으며, 철학적 사유와 일상을 잇는 작업을 통해 현대인들이 더 깊이 있는 삶을 살 수 있도록 도움을 주고자 노력하고 있습니다.",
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
                        // 독자 리뷰 섹션
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "독자 리뷰",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                            Text(
                                text = "더보기",
                                fontSize = 12.sp,
                                color = Color(0xFF6B46C1)
                            )
                        }
                    }

                    // 리뷰 아이템들
                    items(3) { index ->
                        ReviewItem(
                            reviewer = when (index) {
                                0 -> "행복한"
                                1 -> "민준"
                                else -> "뜻 찾는 나"
                            },
                            date = when (index) {
                                0 -> "2024.03.19"
                                1 -> "2024.03.18"
                                else -> "2024.03.17"
                            },
                            rating = when (index) {
                                0 -> 5
                                1 -> 4
                                else -> 5
                            },
                            content = when (index) {
                                0 -> "정말로 내가가 있던 것은 책 가지인지 정말하고, 이질감 없이 자연스럽게 들어올 수 있는 책이었습니다. 특히 생각에 대한 생각이라는 메타 사고에 대해 쉽게 설명해줘서 좋았습니다."
                                1 -> "한번읽 고치의 시대에 자신만의 독창적 사고를 가지는 일이 얼마나 중요한지를 다시 한번 느끼게 해주는 책입니다. 실천방안까지 구체적으로 나왔다면 더 좋았을텐데 아쉽습니다."
                                else -> "사고의 깊이와 또 다른 접근 철학적 분석이 인상깊은 작품입니다. 철학이나 경영의 영역에 관심이 있는 분들에게는 얕게가는 통찰을 줄 수 있을 것 같습니다."
                            }
                        )
                    }
                }
            }

            else -> {
                // 데이터 없음 상태
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "오늘의 추천 도서 정보를 불러올 수 없습니다",
                        fontSize = 16.sp,
                        color = Color.Gray
                    )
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