package com.ssafy.readme

sealed class Screen(val route: String) {
    object SplashScreen : Screen("splashscreen")
    object LoginScreen : Screen("loginscreen")
    object SignUpScreen : Screen("signupscreen")
    object MainScreen : Screen("mainscreen")

}