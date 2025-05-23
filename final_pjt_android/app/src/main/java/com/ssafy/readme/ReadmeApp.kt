package com.ssafy.readme

import androidx.compose.runtime.*
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.ssafy.readme.navigation.MainScreenWithBottomNav
import com.ssafy.readme.navigation.Screen
import com.ssafy.readme.ui.screens.auth.LoginScreen
import com.ssafy.readme.ui.screens.auth.SignupScreen
import com.ssafy.readme.ui.screens.home.BestSellerScreen
import com.ssafy.readme.ui.screens.home.BookDetailScreen
import com.ssafy.readme.ui.screens.home.BookListScreen
import com.ssafy.readme.ui.screens.home.CharacterChatScreen
import com.ssafy.readme.ui.screens.home.TodayRecommendScreen
import com.ssafy.readme.ui.screens.my.OrderDetailScreen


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





