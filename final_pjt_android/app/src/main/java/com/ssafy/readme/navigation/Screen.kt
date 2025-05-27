package com.ssafy.readme.navigation


sealed class Screen(val route: String) {
    object SplashScreen : Screen("splashscreen")
    object LoginScreen : Screen("loginscreen")
    object SignUpScreen : Screen("signupscreen")
    object MainScreen : Screen("mainscreen")

    object ProfileEditScreen : Screen("profileeditscreen")

    object TodayRecommendScreen : Screen("todayrecommendscreen")

    object BestSellerScreen : Screen("bestsellerscreen")

    object BookListScreen {
        const val route = "book_list/{categoryName}"

        fun createRoute(categoryName: String): String {
            return "book_list/$categoryName"
        }
    }

    object BookDetailScreen : Screen("bookdetailscreen/{bookId}") {
        fun createRoute(bookId: String) = "bookdetailscreen/$bookId"
    }

    object OrderDetailScreen : Screen("orderdetailscreen/{orderId}") {
        fun createRoute(orderId: String) = "orderdetailscreen/$orderId"
    }

    object OrderSuccessScreen : Screen("order_success/{totalAmount}") {
        fun createRoute(totalAmount: String): String {
            return "order_success/$totalAmount"
        }
    }


    object CharacterSelectionScreen : Screen("characterselection")
    object CharacterChatScreen {
        const val route = "characterchat/{characterName}"

        fun createRoute(characterName: String): String {
            return "characterchat/$characterName"
        }
    }

}