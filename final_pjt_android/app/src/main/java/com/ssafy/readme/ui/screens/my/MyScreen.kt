package com.ssafy.readme.ui.screens.my

import android.annotation.SuppressLint
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController

import com.ssafy.readme.navigation.Screen
import com.ssafy.readme.ui.theme.GrayColor
import com.ssafy.readme.ui.theme.MainColor
import com.ssafy.readme.viewmodel.NavigationViewModel

// 최근 주문 내역 데이터 클래스
data class RecentOrder(
    val id: Int,
    val date: String,
    val title: String,
    val price: String,
    val status: String,
    val imageRes: Int? = null
)

// 추천 상품 데이터 클래스
data class RecommendedBook(
    val id: Int,
    val title: String,
    val price: String,
    val imageRes: Int? = null
)

@Composable
fun MyScreen(
    navController: NavHostController, navigationViewModel: NavigationViewModel
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {
        item {
            // 마이페이지 헤더
            MyPageHeader()
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }

        item {
            // 프로필 섹션
            ProfileSection()
        }

        item {
            Spacer(modifier = Modifier.height(32.dp))
        }

        item {
            // 최근 주문 내역
            RecentOrderSection(navController = navController)
        }

        item {
            Spacer(modifier = Modifier.height(32.dp))
        }

        item {
            // 찜한 상품 섹션
            WishlistSection(
                navController = navController,
                navigationViewModel = navigationViewModel
            )
        }
    }
}

@Composable
fun MyPageHeader() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "마이페이지",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
    }
}

@Composable
fun ProfileSection() {
    Column(
        modifier = Modifier.padding(horizontal = 20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 프로필 이미지
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(Color.Gray.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "프로필",
                    tint = Color.Gray,
                    modifier = Modifier.size(30.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // 사용자 정보
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "이승훈 바보",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "승훈이 책 벌레",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }

            // 프로필 수정 버튼
            TextButton(
                onClick = { /* 프로필 수정 */ },
                colors = ButtonDefaults.textButtonColors(
                    contentColor = Color(0xFF4C6EF5)
                )
            ) {
                Text(
                    text = "프로필 수정",
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.width(4.dp))

                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 로그아웃 버튼
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { /* 로그아웃 */ }
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Logout,
                contentDescription = "로그아웃",
                tint = Color.Gray,
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = "로그아웃",
                fontSize = 14.sp,
                color = Color.Gray
            )
        }
    }
}

@Composable
fun RecentOrderSection(
    navController: NavHostController
) {
    Column(
        modifier = Modifier.padding(horizontal = 20.dp)
    ) {
        // 섹션 헤더
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "최근 주문 내역",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )


        }

        Spacer(modifier = Modifier.height(16.dp))

        // 최근 주문 목록
        val recentOrders = getSampleRecentOrders()

        recentOrders.forEach { order ->
            RecentOrderItem(order = order, navController = navController)
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
fun RecentOrderItem(order: RecentOrder, navController: NavHostController) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                navController.navigate(Screen.OrderDetailScreen.createRoute(order.id.toString()))
            },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // 주문 상태와 날짜
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 상태 배지
                Surface(
                    shape = RoundedCornerShape(40.dp),
                    color = when (order.status) {
                        "배송완료" -> GrayColor
                        "배송중" -> MainColor
                        else -> Color.Gray
                    }
                ) {
                    Text(
                        text = order.status,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = order.date,
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 책 정보
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 책 이미지
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Gray.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    if (order.imageRes != null) {
                        Image(
                            painter = painterResource(id = order.imageRes),
                            contentDescription = order.title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = "책 이미지",
                            tint = Color.Gray,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = order.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = order.price,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4C6EF5)
                    )
                }

                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "상세보기",
                    tint = Color.Gray,
                    modifier = Modifier.size(20.dp)
                )
            }


        }
        Divider(
            color = Color(0xFFE0E0E0),
            thickness = 1.dp,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun WishlistSection(
    navController: NavHostController,
    navigationViewModel: NavigationViewModel
) {
    Column(
        modifier = Modifier.padding(horizontal = 20.dp)
    ) {
        // 섹션 헤더
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "찜한 상품",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            TextButton(
                onClick = {

                    navigationViewModel.navigateToLikeTab()
                },
                colors = ButtonDefaults.textButtonColors(
                    contentColor = Color(0xFF4C6EF5)
                )
            ) {
                Text(
                    text = "전체보기",
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.width(4.dp))

                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 찜한 상품 가로 스크롤
        val recommendedBooks = getSampleRecommendedBooks()

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(end = 20.dp)
        ) {
            items(recommendedBooks) { book ->
                WishlistBookItem(book = book, navController = navController)
            }
        }
    }
}

@Composable
fun WishlistBookItem(book: RecommendedBook, navController: NavHostController) {
    Card(
        modifier = Modifier
            .width(120.dp)
            .clickable { navController.navigate(Screen.BookDetailScreen.createRoute(book.id.toString())) },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.Start
        ) {
            // 책 이미지
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Gray.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                if (book.imageRes != null) {
                    Image(
                        painter = painterResource(id = book.imageRes),
                        contentDescription = book.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = "책 이미지",
                        tint = Color.Gray,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            // 책 저자

            Spacer(modifier = Modifier.height(4.dp))

            // 책 제목
            Text(
                text = book.title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "김지원",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(2.dp))

            // 가격
            Text(
                text = book.price,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF4C6EF5)
            )
        }
    }
}

// 샘플 데이터
fun getSampleRecentOrders(): List<RecentOrder> {
    return listOf(
        RecentOrder(
            id = 1,
            date = "2025.05.18",
            title = "법칙의 힘에 사로잡히다",
            price = "52,000원",
            status = "배송중"
        ),
        RecentOrder(
            id = 2,
            date = "2025.05.10",
            title = "마음의 정원",
            price = "16,500원",
            status = "배송완료"
        )
    )
}

fun getSampleRecommendedBooks(): List<RecommendedBook> {
    return listOf(
        RecommendedBook(
            id = 1,
            title = "시은이의 미래 (경제의 미래)",
            price = "22,000원"
        ),
        RecommendedBook(
            id = 2,
            title = "승훈이의 비밀 (우주의 비밀)",
            price = "19,800원"
        ),
        RecommendedBook(
            id = 3,
            title = "퉁근이의 사계절 (제주도의 사계절)",
            price = "17,500원"
        )
    )
}

@SuppressLint("ViewModelConstructorInComposable")
@Preview(showBackground = true)
@Composable
fun MyScreenPreview() {
    MyScreen(
        navController = rememberNavController(),
        navigationViewModel = NavigationViewModel()
    )
}