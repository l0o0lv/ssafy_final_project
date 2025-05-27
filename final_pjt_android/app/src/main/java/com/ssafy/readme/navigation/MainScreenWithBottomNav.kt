package com.ssafy.readme.navigation

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.ssafy.readme.repository.BookLikeRepository
import com.ssafy.readme.repository.CartRepository
import com.ssafy.readme.repository.OrderRepository
import com.ssafy.readme.ui.screens.home.HomeScreen
import com.ssafy.readme.ui.screens.like.LikeScreen
import com.ssafy.readme.ui.screens.my.MyScreen
import com.ssafy.readme.ui.screens.search.SearchScreen
import com.ssafy.readme.ui.screens.shop.ShoppingCartScreen
import com.ssafy.readme.viewmodel.AuthViewModel
import com.ssafy.readme.viewmodel.CartViewModel
import com.ssafy.readme.viewmodel.HomeViewModel
import com.ssafy.readme.viewmodel.LikeViewModel
import com.ssafy.readme.viewmodel.MyViewModel
import com.ssafy.readme.viewmodel.NavigationViewModel
import com.ssafy.readme.viewmodel.SearchViewModel


// 바텀 네비게이션이 포함된 메인 화면 - ViewModel 사용
@Composable
fun MainScreenWithBottomNav(
    navController: NavHostController,
    navigationViewModel: NavigationViewModel = viewModel(),
    context: Context? = null // Context를 받아서 UserManager 사용
) {
    val bottomNavItems = listOf(
        BottomNavItem.Home,
        BottomNavItem.Search,
        BottomNavItem.Like,
        BottomNavItem.ShoppingCart,
        BottomNavItem.My
    )

    val selectedItem by navigationViewModel.selectedTab

    val homeViewModel: HomeViewModel = remember { HomeViewModel(context = context) }
    val searchViewModel: SearchViewModel = remember {
        SearchViewModel(context = context)
    }
    val likeViewModel: LikeViewModel = remember {
        LikeViewModel(
            context = context,
            bookLikeRepository = BookLikeRepository(),
            cartRepository = CartRepository()
        )
    }
    val cartViewModel: CartViewModel = remember {
        CartViewModel(
            context = context,
            cartRepository = CartRepository(),
            orderRepository = OrderRepository()
        )
    }
    val myViewModel: MyViewModel = remember { MyViewModel(context = context) } // Context 전달
    val authViewModel: AuthViewModel = remember { AuthViewModel(context = context) }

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
                    navigationViewModel = navigationViewModel,
                    homeViewModel = homeViewModel // ViewModel 전달
                )

                BottomNavItem.Search.route -> SearchScreen(
                    navController = navController,
                    navigationViewModel = navigationViewModel,
                    searchViewModel = searchViewModel // ViewModel 전달
                )

                BottomNavItem.Like.route -> LikeScreen(
                    navController = navController,
                    navigationViewModel = navigationViewModel,
                    likeViewModel = likeViewModel // ViewModel 전달
                )

                BottomNavItem.ShoppingCart.route -> ShoppingCartScreen(
                    navController = navController,
                    navigationViewModel = navigationViewModel,
                    cartViewModel = cartViewModel // ViewModel 전달
                )

                BottomNavItem.My.route -> MyScreen(
                    navController = navController,
                    navigationViewModel = navigationViewModel,
                    myViewModel = myViewModel, // ViewModel 전달
                    likeViewModel = likeViewModel,
                    authViewModel = authViewModel// 찜하기 ViewModel 전달
                )
            }
        }
    }
}