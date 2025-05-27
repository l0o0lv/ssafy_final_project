package com.ssafy.readme.ui.screens.my

import android.annotation.SuppressLint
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
import androidx.compose.ui.platform.LocalContext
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

import com.ssafy.readme.navigation.BottomNavItem
import com.ssafy.readme.navigation.Screen
import com.ssafy.readme.ui.components.LoadingProgress
import com.ssafy.readme.ui.theme.GrayColor
import com.ssafy.readme.ui.theme.MainColor
import com.ssafy.readme.viewmodel.AuthViewModel
import com.ssafy.readme.viewmodel.LikeViewModel
import com.ssafy.readme.viewmodel.LikedBook
import com.ssafy.readme.viewmodel.MyViewModel
import com.ssafy.readme.viewmodel.NavigationViewModel
import com.ssafy.readme.viewmodel.RecentOrder
import com.ssafy.readme.viewmodel.UserInfo

@Composable
fun MyScreen(
    navController: NavHostController,
    navigationViewModel: NavigationViewModel,
    myViewModel: MyViewModel = viewModel(),
    likeViewModel: LikeViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel()// LikeViewModel 추가
) {
    val uiState by myViewModel.uiState.collectAsState()
    val likeUiState by likeViewModel.uiState.collectAsState()

    val isLogoutDone by myViewModel.isLogoutDone

    LaunchedEffect(isLogoutDone) {
        if (isLogoutDone) {
            navController.navigate(Screen.LoginScreen.route) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
            myViewModel.resetLogoutState()
        }
    }


    // 에러 메시지 표시
    LaunchedEffect(uiState.errorMessage) {
        if (uiState.errorMessage != null) {
            // 스낵바나 다이얼로그로 에러 표시 (선택사항)
        }
    }

    when {
        uiState.isLoading -> {
            // 로딩 상태
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                LoadingProgress() // 로딩 애니메이션 컴포저블
            }
        }

        else -> {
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
                    ProfileSection(
                        userInfo = uiState.userInfo,
                        onEditProfile = {
                            navController.navigate(Screen.ProfileEditScreen.route)
                        },
                        onLogout = {
                            authViewModel.logout()
//                            myViewModel.logout()
                            // 로그아웃 후 로그인 화면으로 이동
                            navController.navigate(Screen.SplashScreen.route) {
                                // 백스택을 모두 지우고 로그인 화면을 새로운 루트로 설정
                                popUpTo(0) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(32.dp))
                }

                item {
                    // 최근 주문 내역
                    RecentOrderSection(
                        navController = navController,
                        recentOrders = uiState.recentOrders
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(32.dp))
                }

                item {
                    // 찜한 상품 섹션 (실제 찜 데이터 사용)
                    WishlistSection(
                        navController = navController,
                        navigationViewModel = navigationViewModel,
                        likedBooks = likeUiState.likedBooks, // 실제 찜한 책 목록
                        isLoading = likeUiState.isLoading
                    )
                }
            }
        }
    }

    // 에러 메시지 다이얼로그
    if (uiState.errorMessage != null) {
        AlertDialog(
            onDismissRequest = { myViewModel.clearErrorMessage() },
            title = { Text("오류") },
            text = { Text(uiState.errorMessage!!) },
            confirmButton = {
                TextButton(onClick = { myViewModel.clearErrorMessage() }) {
                    Text("확인")
                }
            }
        )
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
fun ProfileSection(
    userInfo: UserInfo?,
    onEditProfile: () -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier.padding(horizontal = 20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 프로필 이미지 (네트워크 이미지)
            if (userInfo?.profileImageUrl?.isNotBlank() == true) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(userInfo.profileImageUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = "프로필",
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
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
            }

            Spacer(modifier = Modifier.width(16.dp))

            // 사용자 정보
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = userInfo?.name ?: "사용자",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = when {
                        userInfo == null -> "로그인 필요"
                        userInfo.stampQuantity > 10 -> "VIP회원"
                        else -> "일반회원"
                    },
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }

            // 프로필 수정 버튼
            TextButton(
                onClick = onEditProfile,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MainColor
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
                .clickable { onLogout() }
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
    navController: NavHostController,
    recentOrders: List<RecentOrder>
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

        // 최근 주문 목록 또는 빈 상태
        if (recentOrders.isEmpty()) {
            EmptyOrderState()
        } else {
            recentOrders.take(3).forEach { order -> // 최대 3개만 표시
                RecentOrderItem(order = order, navController = navController)
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun EmptyOrderState() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.ShoppingBag,
                contentDescription = null,
                tint = Color.Gray.copy(alpha = 0.5f),
                modifier = Modifier.size(48.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "주문 내역이 없습니다",
                fontSize = 14.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )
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
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
                // 네트워크 이미지
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(order.imageUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = order.title,
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )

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
                    Text(
                        text = order.summary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = GrayColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "${
                            String.format(
                                "%,d",
                                (order.price.replace(",", "").replace("원", "")
                                    .toInt())
                            )
                        }원",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MainColor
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
    }
}

@Composable
fun WishlistSection(
    navController: NavHostController,
    navigationViewModel: NavigationViewModel,
    likedBooks: List<LikedBook>, // 실제 찜한 책 목록
    isLoading: Boolean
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
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "찜한 상품",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "${likedBooks.size}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = MainColor
                )
            }

            TextButton(
                onClick = {
                    // 찜 탭으로 이동
                    navigationViewModel.selectTab(BottomNavItem.Like.route)
                },
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MainColor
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

        // 찜한 상품 가로 스크롤 또는 빈 상태
        when {
            isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = MainColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            likedBooks.isEmpty() -> {
                EmptyWishlistState(
                    onExploreClick = {
                        navigationViewModel.selectTab(BottomNavItem.Home.route)
                    }
                )
            }

            else -> {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(end = 20.dp)
                ) {
                    items(likedBooks.take(10)) { book -> // 최대 10개만 표시
                        WishlistBookItem(book = book, navController = navController)
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyWishlistState(onExploreClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.FavoriteBorder,
                contentDescription = null,
                tint = Color.Gray.copy(alpha = 0.5f),
                modifier = Modifier.size(48.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "찜한 상품이 없습니다",
                fontSize = 14.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "마음에 드는 책을 찜해보세요",
                fontSize = 12.sp,
                color = Color.Gray.copy(alpha = 0.7f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(
                onClick = onExploreClick,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MainColor
                )
            ) {
                Text(
                    text = "책 둘러보기",
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
fun WishlistBookItem(book: LikedBook, navController: NavHostController) {
    Card(
        modifier = Modifier
            .width(120.dp)
            .clickable {
                navController.navigate(Screen.BookDetailScreen.createRoute(book.id.toString()))
            },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.Start
        ) {
            // 네트워크 이미지
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(book.imageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = book.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 책 제목
            Text(
                text = book.title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black,
                textAlign = TextAlign.Start,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            // 책 저자
            Text(
                text = book.author,
                fontSize = 11.sp,
                color = Color.Gray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            // 평점 (있는 경우만 표시)
            if (book.rating > 0) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = Color(0xFFFFD700),
                        modifier = Modifier.size(12.dp)
                    )

                    Spacer(modifier = Modifier.width(2.dp))

                    Text(
                        text = String.format("%.1f", book.rating),
                        fontSize = 10.sp,
                        color = Color.Gray
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
            }

            // 가격
            Text(
                text = "${
                    String.format(
                        "%,d",
                        (book.price.replace(",", "").replace("원", "")
                            .toInt())
                    )
                }원",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MainColor
            )
        }
    }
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