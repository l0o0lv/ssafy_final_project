package com.ssafy.readme

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.ssafy.readme.ui.theme.MainColor

// MainNavigationViewModel - 바텀 네비게이션 상태 관리
class MainNavigationViewModel : ViewModel() {
    private val _selectedTab = mutableStateOf(BottomNavItem.Home.route)
    val selectedTab: State<String> = _selectedTab

    fun selectTab(tabRoute: String) {
        _selectedTab.value = tabRoute
    }

    fun navigateToLikeTab() {
        selectTab(BottomNavItem.Like.route)
    }

    fun navigateToShoppingCartTab() {
        selectTab(BottomNavItem.ShoppingCart.route)
    }

    fun navigateToHomeTab() {
        selectTab(BottomNavItem.Home.route)
    }
}

// 바텀 네비게이션 아이템 정의
sealed class BottomNavItem(
    val route: String,
    val icon: ImageVector,
    val label: String
) {
    object Home : BottomNavItem("main_home", Icons.Default.Home, "홈")
    object Search : BottomNavItem("main_search", Icons.Default.Search, "검색")
    object Like : BottomNavItem("main_like", Icons.Default.Favorite, "찜")
    object ShoppingCart : BottomNavItem("main_shoppingcart", Icons.Outlined.ShoppingCart, "장바구니")
    object My : BottomNavItem("main_my", Icons.Outlined.Person, "마이")
}

@Composable
fun ReadmeApp(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.SplashScreen.route
    ) {
        // 인증 관련 화면들 (바텀 네비게이션 없음)
        composable(Screen.SplashScreen.route) {
            SplashScreen(
                onSplashFinished = {
                    navController.navigate(Screen.LoginScreen.route) {
                        popUpTo(Screen.SplashScreen.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.LoginScreen.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.MainScreen.route) {
                        popUpTo(Screen.LoginScreen.route) { inclusive = true }
                    }
                },
                onSignUpClick = {
                    navController.navigate(Screen.SignUpScreen.route)
                },
            )
        }
        composable(Screen.SignUpScreen.route) {
            SignupScreen(
                onSignupClick = {
                    navController.navigate(Screen.LoginScreen.route) {
                        popUpTo(Screen.SignUpScreen.route) { inclusive = true }
                    }
                },
                onBackClick = {
                    navController.popBackStack()
                },
            )
        }

        // 메인 화면 (바텀 네비게이션 포함)
        composable(Screen.MainScreen.route) {
            MainScreenWithBottomNav(navController = navController)
        }

        // 오늘의 추천 화면 (바텀 네비게이션 없음)
        composable(Screen.TodayRecommendScreen.route) {
            TodayRecommendScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onWishlistClick = {
                    // 찜하기 로직
                },
                onPurchaseClick = {
                    // 구매하기 로직
                }
            )
        }

        // 베스트셀러 화면 (바텀 네비게이션 없음)
        composable(Screen.BestSellerScreen.route) {
            BestSellerScreen(
                onBookClick = { bookId ->
                    navController.navigate("book_detail/$bookId")
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // 책 리스트 화면(바텀 네비게이션 없음)
        composable(Screen.BookListScreen.route) {
            BookListScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                navController = navController,
//                onBookClick = { book ->
//                    navController.navigate("book_detail/${book.id}")
//                }
            )
        }

        // 책 상세 화면 (바텀 네비게이션 없음)
        composable(
            route = Screen.BookDetailScreen.route,
            arguments = listOf(navArgument("bookId") { type = NavType.StringType })
        ) { backStackEntry ->
            val bookId = backStackEntry.arguments?.getString("bookId")?.toInt() ?: 0
            BookDetailScreen(
                bookId = bookId,
                onBackClick = {
                    navController.popBackStack()
                },
                onWishlistClick = {
                    // 찜하기 로직
                },
                onPurchaseClick = {
                    // 구매하기 로직
                }
            )
        }

        // 주문 상세 화면 (바텀 네비게이션 없음)
        composable(
            route = Screen.OrderDetailScreen.route,
            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
        ) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getString("orderId")
            OrderDetailScreen(
                orderId = orderId ?: "",
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // 캐릭터 채팅 화면 (바텀 네비게이션 없음)
        composable(Screen.CharacterChatScreen.route) {
            CharacterChatScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

    }
}

// 바텀 네비게이션이 포함된 메인 화면 - ViewModel 사용
@Composable
fun MainScreenWithBottomNav(
    navController: NavHostController,
    navigationViewModel: MainNavigationViewModel = viewModel()
) {
    val bottomNavItems = listOf(
        BottomNavItem.Home,
        BottomNavItem.Search,
        BottomNavItem.Like,
        BottomNavItem.ShoppingCart,
        BottomNavItem.My
    )

    val selectedItem by navigationViewModel.selectedTab

    Scaffold(
        bottomBar = {
            BottomNavigationBar(
                items = bottomNavItems,
                selectedItem = selectedItem,
                onItemSelected = { navigationViewModel.selectTab(it) }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier.padding(paddingValues)
        ) {
            when (selectedItem) {
                BottomNavItem.Home.route -> HomeScreen(
                    navController = navController,
                    navigationViewModel = navigationViewModel
                )
                BottomNavItem.Search.route -> SearchScreen(
                    navController = navController,
                    navigationViewModel = navigationViewModel
                )
                BottomNavItem.Like.route -> LikeScreen(
                    navController = navController,
                    navigationViewModel = navigationViewModel
                )
                BottomNavItem.ShoppingCart.route -> ShoppingCartScreen(
                    navController = navController,
                    navigationViewModel = navigationViewModel
                )
                BottomNavItem.My.route -> MyScreen(
                    navController = navController,
                    navigationViewModel = navigationViewModel
                )
            }
        }
    }
}

// 바텀 네비게이션 바 컴포넌트
@Composable
fun BottomNavigationBar(
    items: List<BottomNavItem>,
    selectedItem: String,
    onItemSelected: (String) -> Unit
) {
    NavigationBar(
        containerColor = Color.White,
        contentColor = MainColor,
        tonalElevation = 8.dp,
    ) {
        items.forEach { item ->
            val isSelected = selectedItem == item.route

            NavigationBarItem(
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        modifier = Modifier.size(24.dp)
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                },
                selected = isSelected,
                onClick = { onItemSelected(item.route) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MainColor,
                    selectedTextColor = MainColor,
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray,
                    indicatorColor = Color(0xFF4C6EF5).copy(alpha = 0f)
                )
            )
        }
    }
}

// 사용 예시: HomeScreen에서 ViewModel 사용
//@Composable
//fun HomeScreen(
//    navController: NavHostController,
//    navigationViewModel: MainNavigationViewModel
//) {
//    // 기존 HomeScreen 코드...
//
//    // 베스트셀러 섹션에서 전체보기 버튼
//    BestSellerSection(
//        onViewAllClick = {
//            // ViewModel을 통해 찜 탭으로 이동
//            navigationViewModel.navigateToLikeTab()
//        }
//    )
//}
//
//@Composable
//fun BestSellerSection(
//    onViewAllClick: () -> Unit = {}
//) {
//    Column(
//        modifier = Modifier.padding(horizontal = 20.dp)
//    ) {
//        Row(
//            modifier = Modifier.fillMaxWidth(),
//            horizontalArrangement = Arrangement.SpaceBetween,
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//            Text(
//                text = "베스트셀러",
//                fontSize = 18.sp,
//                fontWeight = FontWeight.Bold,
//                color = Color.Black
//            )
//
//            // ViewModel을 통한 네비게이션
//            TextButton(
//                onClick = onViewAllClick,
//                colors = ButtonDefaults.textButtonColors(
//                    contentColor = Color(0xFF4C6EF5)
//                )
//            ) {
//                Text(
//                    text = "전체보기",
//                    fontSize = 12.sp
//                )
//
//                Spacer(modifier = Modifier.width(4.dp))
//
//                Icon(
//                    imageVector = Icons.Default.ChevronRight,
//                    contentDescription = null,
//                    modifier = Modifier.size(14.dp)
//                )
//            }
//        }
//
//        // ... 나머지 베스트셀러 콘텐츠
//    }
//}
//
//// 다른 화면에서도 ViewModel 사용 가능
//@Composable
//fun SearchScreen(
//    navController: NavHostController,
//    navigationViewModel: MainNavigationViewModel
//) {
//    // 검색 결과에서 장바구니로 이동하는 버튼이 있다면
//    Button(
//        onClick = {
//            navigationViewModel.navigateToShoppingCartTab()
//        }
//    ) {
//        Text("장바구니로 이동")
//    }
//}
//
//@Composable
//fun LikeScreen(
//    navController: NavHostController,
//    navigationViewModel: MainNavigationViewModel
//) {
//    // 찜 목록 화면
//    // 필요시 다른 탭으로 이동 가능
//}
//
//@Composable
//fun ShoppingCartScreen(
//    navController: NavHostController,
//    navigationViewModel: MainNavigationViewModel
//) {
//    // 장바구니 화면
//}
//
//@Composable
//fun MyScreen(
//    navController: NavHostController,
//    navigationViewModel: MainNavigationViewModel
//) {
//    // 마이페이지 화면
//}