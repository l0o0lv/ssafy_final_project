package com.ssafy.readme.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.ssafy.readme.navigation.BottomNavItem

// MainNavigationViewModel - 바텀 네비게이션 상태 관리
class NavigationViewModel : ViewModel() {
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