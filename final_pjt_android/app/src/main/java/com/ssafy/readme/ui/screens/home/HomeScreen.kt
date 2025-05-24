package com.ssafy.readme.ui.screens.home

import android.annotation.SuppressLint
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.ssafy.readme.R
import com.ssafy.readme.data.dto.Book
import com.ssafy.readme.data.dto.Category
import com.ssafy.readme.navigation.Screen
import com.ssafy.readme.ui.LoadingProgress
import com.ssafy.readme.ui.theme.Gradient
import com.ssafy.readme.ui.theme.LogoColor
import com.ssafy.readme.ui.theme.MainColor
import com.ssafy.readme.viewmodel.HomeViewModel
import com.ssafy.readme.viewmodel.NavigationViewModel
import com.ssafy.readme.viewmodel.TodayRecommendation

@Composable
fun HomeScreen(
    navController: NavHostController,
    navigationViewModel: NavigationViewModel,
    homeViewModel: HomeViewModel = viewModel()
) {
    val homeUiState by homeViewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    // 에러 메시지 표시
    LaunchedEffect(homeUiState.errorMessage) {
        if (homeUiState.errorMessage != null) {
            // 스낵바나 다이얼로그로 에러 표시 (선택사항)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(scrollState)
    ) {
        // 상단 헤더
        TopHeader()

        Box(modifier = Modifier.padding(horizontal = 20.dp)) {
            ChatButton(
                onClick = {
                    navController.navigate(Screen.CharacterChatScreen.route)
                },
            )
        }

        // 오늘의 추천 배너
        TodayRecommendationBanner(
            navController = navController,
            todayRecommendation = homeUiState.todayRecommendation
        )

        Spacer(modifier = Modifier.height(24.dp))


        if (homeUiState.isLoading) {
            LoadingProgress()
        } else {
            // 카테고리 섹션
            CategorySection(
                navController = navController,
                categories = homeUiState.categories,
            )

            Spacer(modifier = Modifier.height(24.dp))

            // 베스트셀러 섹션
            BestSellerSection(
                navController = navController,
                bestSellers = homeUiState.bestSellers,
                onBookWishlistToggle = homeViewModel::toggleBookWishlist,
                onRefresh = homeViewModel::refreshBestSellers
            )

            Spacer(modifier = Modifier.height(100.dp)) // 바텀 네비게이션 공간
        }

    }


    // 에러 메시지 다이얼로그
    if (homeUiState.errorMessage != null) {
        AlertDialog(
            onDismissRequest = { homeViewModel.clearErrorMessage() },
            title = { Text("오류") },
            text = { Text(homeUiState.errorMessage!!) },
            confirmButton = {
                TextButton(onClick = { homeViewModel.clearErrorMessage() }) {
                    Text("확인")
                }
            }
        )
    }
}

@Composable
fun TopHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 0.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 로고
        Icon(
            painter = painterResource(id = R.drawable.logo_horizontal),
            contentDescription = "ReadMe 로고",
            modifier = Modifier.size(80.dp),
            tint = LogoColor,
        )
    }
}

@Composable
fun ChatButton(
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(16.dp)
            )
            .background(
                brush = Brush.horizontalGradient(
                    colors = Gradient,
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 20.dp)
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .background(
                            color = Color.White.copy(alpha = 0.2f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ChatBubbleOutline,
                        contentDescription = "채팅 아이콘",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "책 속 캐릭터와 대화하기",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "매주 새로운 캐릭터!",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 14.sp
                    )
                }
            }

            Icon(
                imageVector = Icons.Default.ArrowForward,
                contentDescription = "이동",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun TodayRecommendationBanner(
    navController: NavHostController,
    todayRecommendation: TodayRecommendation?
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(top = 20.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clickable {
                    navController.navigate(Screen.TodayRecommendScreen.route)
                }
        ) {
            // 배경 이미지
            if (todayRecommendation?.imageRes != null) {
                Image(
                    painter = painterResource(id = todayRecommendation.imageRes),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                // 기본 배경
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color(0xFF4F46E5), Color(0xFF7C3AED))
                            )
                        )
                )
            }

            // 컬러 오버레이
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF4F46E5).copy(alpha = 0.7f),
                                Color(0xFF000000).copy(alpha = 0f)
                            )
                        )
                    )
            )

            // 컨텐츠
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = todayRecommendation?.title ?: "오늘의 추천",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = todayRecommendation?.subtitle ?: "새로운 세계로의 초대",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { navController.navigate(Screen.TodayRecommendScreen.route) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 32.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "자세히 보기",
                            color = MainColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CategorySection(
    navController: NavHostController,
    categories: List<Category>,

    ) {
    Column(
        modifier = Modifier.padding(horizontal = 20.dp)
    ) {
        Text(
            text = "카테고리",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(16.dp))


        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.height(400.dp)
        ) {
            items(categories) { category ->
                CategoryItem(category = category, navController = navController)
            }
        }

    }
}

@Composable
fun CategoryItem(category: Category, navController: NavHostController) {
    Card(
        modifier = Modifier
            .width(100.dp)
            .clickable {
                navController.navigate(Screen.BookListScreen.createRoute(category.name))
            },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(),

            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Card(
                modifier = Modifier
                    .height(80.dp)
                    .width(100.dp),
                shape = RoundedCornerShape(20.dp, 20.dp, 0.dp, 0.dp),
                colors = CardDefaults.cardColors(containerColor = category.backgroundColor),
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = category.iconRes),
                        contentDescription = category.name,
                        modifier = Modifier.size(60.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = category.name,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun BestSellerSection(
    navController: NavHostController,
    bestSellers: List<Book>,
    onBookWishlistToggle: (Int) -> Unit,
    onRefresh: () -> Unit
) {
    Column(
        modifier = Modifier.padding(horizontal = 20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "베스트셀러",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Text(
                text = "더보기",
                fontSize = 14.sp,
                color = Color(0xFF4C6EF5),
                modifier = Modifier.clickable {
                    navController.navigate(Screen.BestSellerScreen.route)
                }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(end = 20.dp)
        ) {
            items(bestSellers) { book ->
                BookItem(
                    book = book,
                    navController = navController,
                    onWishlistToggle = { onBookWishlistToggle(book.id) }
                )
            }
        }
    }
}

@Composable
fun BookItem(
    book: Book,
    navController: NavHostController,
    onWishlistToggle: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(140.dp)
            .clickable {
                navController.navigate(Screen.BookDetailScreen.createRoute(book.id.toString()))
            },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            // 책 이미지와 찜하기 버튼
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .background(
                        Color.Gray.copy(alpha = 0.1f),
                        RoundedCornerShape(8.dp)
                    )
            ) {
                // 책 이미지
                if (book.imageUrl != "") {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(book.imageUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = book.title,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = "책 이미지",
                        tint = Color.Gray,
                        modifier = Modifier
                            .size(40.dp)
                            .align(Alignment.Center)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 책 제목
            Text(
                text = book.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            // 저자
            Text(
                text = book.author,
                fontSize = 12.sp,
                color = Color.Gray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            // 평점과 리뷰 수
            if (book.rating > 0) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "평점",
                        tint = Color(0xFFFFB300),
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "${book.rating}",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "(${book.reviewCount})",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
            }

            // 가격
            Text(
                text = book.price,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF4C6EF5)
            )
        }
    }
}

@SuppressLint("ViewModelConstructorInComposable")
@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    HomeScreen(
        navController = rememberNavController(),
        navigationViewModel = NavigationViewModel()
    )
}