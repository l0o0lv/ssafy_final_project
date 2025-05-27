package com.ssafy.readme

import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.ssafy.readme.data.auth.GoogleAuthManager
import com.ssafy.readme.navigation.BottomNavItem
import com.ssafy.readme.navigation.MainScreenWithBottomNav
import com.ssafy.readme.navigation.Screen
import com.ssafy.readme.repository.BookLikeRepository
import com.ssafy.readme.repository.CartRepository
import com.ssafy.readme.repository.OrderRepository
import com.ssafy.readme.ui.screens.auth.LoginScreen
import com.ssafy.readme.ui.screens.auth.SignupScreen
import com.ssafy.readme.ui.screens.home.BestSellerScreen
import com.ssafy.readme.ui.screens.home.BookDetailScreen
import com.ssafy.readme.ui.screens.home.BookListScreen
import com.ssafy.readme.ui.screens.home.CharacterChatScreen
import com.ssafy.readme.ui.screens.home.CharacterSelectionScreen
import com.ssafy.readme.ui.screens.home.TodayRecommendScreen
import com.ssafy.readme.ui.screens.my.OrderDetailScreen
import com.ssafy.readme.ui.screens.my.ProfileEditScreen
import com.ssafy.readme.ui.screens.shop.OrderSuccessScreen
import com.ssafy.readme.viewmodel.AuthViewModel
import com.ssafy.readme.viewmodel.BookDetailViewModel
import com.ssafy.readme.viewmodel.BookListViewModel
import com.ssafy.readme.viewmodel.CartViewModel
import com.ssafy.readme.viewmodel.ChatViewModel
import com.ssafy.readme.viewmodel.FcmViewModel
import com.ssafy.readme.viewmodel.HomeViewModel
import com.ssafy.readme.viewmodel.LikeViewModel
import com.ssafy.readme.viewmodel.NavigationViewModel
import com.ssafy.readme.viewmodel.OrderDetailViewModel
import com.ssafy.readme.viewmodel.ProfileEditViewModel
import com.ssafy.readme.viewmodel.ReviewViewModel
import kotlinx.coroutines.launch


private const val TAG = "ReadmeApp_싸피"
@Composable
fun ReadmeApp(
    navController: NavHostController,
    nfcData: String? = null,
    onNfcDataConsumed: () -> Unit = {}
) {
    val context = LocalContext.current

    // AuthViewModel을 LaunchedEffect 내에서 초기화하여 확실히 Context 전달
    var authViewModel by remember { mutableStateOf<AuthViewModel?>(null) }

    LaunchedEffect(context) {
        authViewModel = AuthViewModel(context = context.applicationContext)
    }

    // ReadmeApp.kt에서
    val homeViewModel: HomeViewModel = remember { HomeViewModel(context = context) }

    val navigationViewModel: NavigationViewModel = remember { NavigationViewModel() }

    // NFC 데이터가 있으면 BookDetailScreen으로 이동
    LaunchedEffect(nfcData) {
        nfcData?.let { bookId ->
            Log.d("ReadmeApp", "NFC BookId 감지: $bookId")

            // BookDetailScreen으로 이동
            navController.navigate(Screen.BookDetailScreen.createRoute(bookId)) {
                // 백스택 정리 (필요시)
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }

            // NFC 데이터 소비 완료 알림
            onNfcDataConsumed()
        }
    }

    // AuthViewModel이 초기화될 때까지 대기
    authViewModel?.let { authVM ->
        NavHost(
            navController = navController,
            startDestination = Screen.SplashScreen.route
        ) {

            // 인증 관련 화면들 (바텀 네비게이션 없음)
            composable(Screen.SplashScreen.route) {
                SplashScreen(
                    onSplashFinished = { isLoggedIn ->
                        Log.d(TAG, "ReadmeApp:  SplashScreen 완료, 로그인 상태: $isLoggedIn")
                        if (isLoggedIn) {
                            Log.d(TAG, "ReadmeApp:  로그인 상태로 메인 화면으로 이동")
                            // 로그인되어 있으면 메인 화면으로
                            navController.navigate(Screen.MainScreen.route) {
                                popUpTo(Screen.SplashScreen.route) { inclusive = true }
                            }
                        } else {
                            Log.d(TAG, "ReadmeApp:  로그인되지 않은 상태로 로그인 화면으로 이동")
                            // 로그인되어 있지 않으면 로그인 화면으로
                            navController.navigate(Screen.LoginScreen.route) {
                                popUpTo(Screen.SplashScreen.route) { inclusive = true }
                            }
                        }
                    },
                    authViewModel = authVM // 확실히 초기화된 ViewModel 전달
                )
            }

            composable(Screen.LoginScreen.route) {
                val loginUiState by authVM.loginUiState.collectAsState()

                val googleAuthManager = remember {
                    GoogleAuthManager(
                        context = context,
                        webClientId = context.getString(R.string.default_web_client_id) // serverClientId -> webClientId로 변경
                    )
                }

                // Google 로그인 결과를 처리하는 ActivityResultLauncher
                val googleSignInLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.StartActivityForResult()
                ) { result ->
                    Log.d("LoginRoute", "Google 로그인 결과 수신: ${result.resultCode}")

                    val idToken = googleAuthManager.handleSignInResult(result)
                    if (idToken != null) {
                        Log.d("LoginRoute", "ID Token 획득 성공, 길이: ${idToken.length}")
                        authVM.googleLogin(idToken)
                    } else {
                        Log.e("LoginRoute", "ID Token 획득 실패")
                        // 필요하다면 사용자에게 오류 메시지 표시 로직 추가
                    }
                }

                LoginScreen(
                    uiState = loginUiState,
                    onEmailChange = authVM::updateLoginEmail,
                    onPasswordChange = authVM::updateLoginPassword,
                    onPasswordVisibilityToggle = authVM::toggleLoginPasswordVisibility,
                    onLoginClick = authVM::login,
                    onGoogleLoginClick = {
                        Log.d("LoginRoute", "Google 로그인 버튼 클릭")
                        val signInIntent = googleAuthManager.getSignInIntent()
                        googleSignInLauncher.launch(signInIntent)
                    },
                    onSignUpClick = {
                        // 로그인 에러 메시지 클리어
                        authVM.clearLoginError()
                        navController.navigate(Screen.SignUpScreen.route)
                    },
                    onLoginSuccess = {
                        navController.navigate(Screen.MainScreen.route) {
                            popUpTo(Screen.LoginScreen.route) { inclusive = true }
                        }
                    },
                    onErrorDismiss = {
                        authVM.clearLoginError()
                        authVM.resetLoginState()
                    }
                )
            }

            composable(Screen.SignUpScreen.route) {
                val signupUiState by authVM.signupUiState.collectAsState()

                SignupScreen(
                    uiState = signupUiState,
                    onEmailChange = authVM::updateSignupEmail,
                    onPasswordChange = authVM::updateSignupPassword,
                    onConfirmPasswordChange = authVM::updateConfirmPassword,
                    onNameChange = authVM::updateName,
                    onPhoneNumberChange = authVM::updatePhoneNumber,
                    onAddressChange = authVM::updateAddress,
                    onPasswordVisibilityToggle = authVM::toggleSignupPasswordVisibility,
                    onConfirmPasswordVisibilityToggle = authVM::toggleConfirmPasswordVisibility,
                    onSignupClick = authVM::signup,
                    onSignupSuccess = {
                        navController.navigate(Screen.LoginScreen.route) {
                            popUpTo(Screen.SignUpScreen.route) { inclusive = true }
                        }
                    },
                    onBackClick = {
                        // 회원가입 에러 메시지 클리어
                        authVM.clearSignupError()
                        navController.popBackStack()
                    },
                    onErrorDismiss = authVM::clearSignupError
                )
            }

            // 메인 화면 (바텀 네비게이션 포함)
            composable(Screen.MainScreen.route) {
                MainScreenWithBottomNav(
                    navController = navController,
                    context = context.applicationContext
                )
            }

            // 오늘의 추천 화면 (바텀 네비게이션 없음)
            composable(Screen.TodayRecommendScreen.route) {
                val reviewViewModel: ReviewViewModel = remember {
                    ReviewViewModel(context = context.applicationContext)
                }

                val likeViewModel: LikeViewModel = remember {
                    LikeViewModel(
                        context = context.applicationContext,
                        bookLikeRepository = BookLikeRepository(),
                        cartRepository = CartRepository()
                    )
                }

                val cartViewModel: CartViewModel = remember {
                    CartViewModel(
                        context = context.applicationContext,
                        cartRepository = CartRepository(),
                        orderRepository = OrderRepository()
                    )
                }

                TodayRecommendScreen(
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onWishlistClick = {
                        // 찜하기 처리는 ViewModel 내부에서 처리됨
                    },
                    onPurchaseClick = {
                        val todayBook = homeViewModel.uiState.value.todayRecommendedBook
                        todayBook?.let { book ->
                            cartViewModel.addBookToCart(book.id, 1)
                        }
                    },
                    homeViewModel = homeViewModel, // 동일한 HomeViewModel 사용
                    reviewViewModel = reviewViewModel, // ReviewViewModel 추가
                    likeViewModel = likeViewModel, // LikeViewModel 추가
                    cartViewModel = cartViewModel // CartViewModel 추가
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
                    },
                    navController = navController,
                    homeViewModel = homeViewModel // 동일한 HomeViewModel 사용
                )
            }

            // 책 리스트 화면(바텀 네비게이션 없음)
            composable(
                route = Screen.BookListScreen.route,
                arguments = listOf(navArgument("categoryName") { type = NavType.StringType })
            ) { backStackEntry ->
                val categoryName = backStackEntry.arguments?.getString("categoryName") ?: "소설"
                val bookListViewModel: BookListViewModel = viewModel()
                val fcmViewModel: FcmViewModel = remember {
                    FcmViewModel(context = context.applicationContext)
                }

                BookListScreen(
                    onBackClick = {
                        navController.popBackStack()
                    },
                    navController = navController,
                    categoryName = categoryName,
                    bookListViewModel = bookListViewModel,
                    fcmViewModel = fcmViewModel // FcmViewModel 추가
                )
            }

            // 책 상세 화면 (바텀 네비게이션 없음)
            composable(
                route = Screen.BookDetailScreen.route,
                arguments = listOf(navArgument("bookId") { type = NavType.StringType })
            ) { backStackEntry ->
                val bookId = backStackEntry.arguments?.getString("bookId")?.toLongOrNull() ?: 0L

                // Context를 전달하여 모든 ViewModel 생성
                val bookDetailViewModel: BookDetailViewModel = remember {
                    BookDetailViewModel(context = context.applicationContext)
                }

                val likeViewModel: LikeViewModel = remember {
                    LikeViewModel(
                        context = context.applicationContext,
                        bookLikeRepository = BookLikeRepository(),
                        cartRepository = CartRepository()
                    )
                }

                val cartViewModel: CartViewModel = remember {
                    CartViewModel(
                        context = context.applicationContext,
                        cartRepository = CartRepository(),
                        orderRepository = OrderRepository()
                    )
                }

                val reviewViewModel: ReviewViewModel = remember {
                    ReviewViewModel(context = context.applicationContext)
                }

                BookDetailScreen(
                    bookId = bookId, // Long 타입으로 전달
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onWishlistClick = {
                        // 찜하기 처리는 ViewModel 내부에서 처리됨
                    },
                    onPurchaseClick = {
                        // 장바구니 추가 처리는 ViewModel 내부에서 처리됨
                    },
                    bookDetailViewModel = bookDetailViewModel,
                    likeViewModel = likeViewModel,
                    cartViewModel = cartViewModel,
                    reviewViewModel = reviewViewModel
                )
            }

            // 주문 상세 화면 (바텀 네비게이션 없음)
            composable(
                route = Screen.OrderDetailScreen.route,
                arguments = listOf(navArgument("orderId") { type = NavType.StringType })
            ) { backStackEntry ->
                val orderId = backStackEntry.arguments?.getString("orderId")
                val orderDetailViewModel: OrderDetailViewModel = remember {
                    OrderDetailViewModel(context = context.applicationContext)
                }
                OrderDetailScreen(
                    orderId = orderId ?: "",
                    onBackClick = {
                        navController.popBackStack()
                    },
                    orderDetailViewModel = orderDetailViewModel
                )
            }

            // 캐릭터 선택 화면 (바텀 네비게이션 없음)
            composable(Screen.CharacterSelectionScreen.route) {
                CharacterSelectionScreen(
                    onBackClick = {
                        navController.popBackStack()
                    },
                    navController = navController,
                )
            }


            // 캐릭터 채팅 화면 (바텀 네비게이션 없음)
            composable(
                route = Screen.CharacterChatScreen.route,
                arguments = listOf(navArgument("characterName") { type = NavType.StringType })
            ) { backStackEntry ->
                val characterName = backStackEntry.arguments?.getString("characterName") ?: "해리 포터"
                val chatViewModel: ChatViewModel = remember {
                    ChatViewModel(context = context)
                }
                CharacterChatScreen(
                    characterName = characterName,
                    onBackClick = {
                        navController.popBackStack()
                    },
                    chatViewModel = chatViewModel,
                )
            }


            composable(
                route = Screen.OrderSuccessScreen.route,
                arguments = listOf(
                    navArgument("totalAmount") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val totalAmount =
                    backStackEntry.arguments?.getString("totalAmount")?.toIntOrNull() ?: 0

                Log.d(TAG, "ReadmeApp:  주문 성공 화면 진입, 총 금액: $totalAmount")

                OrderSuccessScreen(
                    navController = navController,
                    navigationViewModel = navigationViewModel,
                    totalAmount = totalAmount,
                    onHomeClick = {
                        navController.navigate(Screen.MainScreen.route) {
                            popUpTo(Screen.MainScreen.route) {
                                inclusive = false
                            }
                        }
                    },
                    onOrderHistoryClick = {
                        // My 탭으로 이동 (주문 내역은 My 화면에서 확인)
                        navController.navigate(Screen.MainScreen.route) {
                            popUpTo(Screen.MainScreen.route) {
                                inclusive = false
                            }
                        }
                    }

                )
            }


            // 프로필 수정 화면 (바텀 네비게이션 없음)
            composable(Screen.ProfileEditScreen.route) {
                val profileEditViewModel: ProfileEditViewModel = remember {
                    ProfileEditViewModel(context = context.applicationContext)
                }

                ProfileEditScreen(
                    onBackClick = {
                        try {
                            navController.popBackStack()
                        } catch (e: Exception) {
                            Log.e("Navigation", "뒤로가기 오류: ${e.message}")
                        }
                    },
                    onEditSuccess = {
                        try {
                            navController.popBackStack()
                        } catch (e: Exception) {
                            Log.e("Navigation", "수정 완료 후 네비게이션 오류: ${e.message}")
                        }
                    },
                    profileEditViewModel = profileEditViewModel
                )
            }


        }
    }
}