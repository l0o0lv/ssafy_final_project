package com.ssafy.readme

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.ssafy.readme.ui.theme.MainColor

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
    // TODO ViewModel 정의
    // TODO ViewState 정의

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
                    // 로그인 성공 시 메인 화면으로 이동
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
            MainScreenWithBottomNav()
        }
    }
}

// 바텀 네비게이션이 포함된 메인 화면
@Composable
fun MainScreenWithBottomNav() {
    val bottomNavItems = listOf(
        BottomNavItem.Home,
        BottomNavItem.Search,
        BottomNavItem.Like,
        BottomNavItem.ShoppingCart,
        BottomNavItem.My
    )

    var selectedItem by remember { mutableStateOf(BottomNavItem.Home.route) }

    Scaffold(
        bottomBar = {
            BottomNavigationBar(
                items = bottomNavItems,
                selectedItem = selectedItem,
                onItemSelected = { selectedItem = it }
            )
        }
    ) { paddingValues ->
        // 선택된 탭에 따라 화면 표시
        Box(
            modifier = Modifier.padding(paddingValues)
        ) {
            when (selectedItem) {
                BottomNavItem.Home.route -> HomeScreen()
                BottomNavItem.Search.route -> SearchScreen()
                BottomNavItem.Like.route -> LikeScreen()
                BottomNavItem.ShoppingCart.route -> ShoppingCartScreen()
                BottomNavItem.My.route -> MyScreen()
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




