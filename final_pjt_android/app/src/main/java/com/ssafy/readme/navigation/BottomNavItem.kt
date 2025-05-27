package com.ssafy.readme.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.ui.graphics.vector.ImageVector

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