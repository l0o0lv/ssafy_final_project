package com.ssafy.readme.ui.screens.home

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.ssafy.readme.navigation.Screen
import com.ssafy.readme.ui.components.FcmSubscriptionDialog
import com.ssafy.readme.ui.components.LoadingProgress
import com.ssafy.readme.ui.theme.MainColor
import com.ssafy.readme.viewmodel.ApiCategory
import com.ssafy.readme.viewmodel.BookCategory
import com.ssafy.readme.viewmodel.BookItem
import com.ssafy.readme.viewmodel.BookListViewModel
import com.ssafy.readme.viewmodel.FcmViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookListScreen(
    onBackClick: () -> Unit = {},
    navController: NavHostController,
    categoryName: String = "소설", // 카테고리 이름 파라미터 추가
    bookListViewModel: BookListViewModel = viewModel(),
    fcmViewModel: FcmViewModel
) {
    val uiState by bookListViewModel.uiState.collectAsState()
    val fcmUiState by fcmViewModel.uiState.collectAsState()

    // categoryName을 Int로 변환 (categoryId)
    val categoryId = categoryName.toIntOrNull() ?: 1
    val currentCategory = ApiCategory.fromId(categoryId)

    // 구독/해제 다이얼로그 상태
    var showSubscriptionDialog by remember { mutableStateOf(false) }

    // 카테고리 변경 시 데이터 로드
    LaunchedEffect(categoryName) {
        bookListViewModel.loadBooksByCategoryId(categoryId)
        // FCM 구독 상태도 확인
        currentCategory?.let { category ->
            fcmViewModel.checkSubscriptionStatus(category)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // 상단 툴바
        CenterAlignedTopAppBar(
            title = {
                Text(
                    text = uiState.categoryName.ifBlank { categoryName },
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black
                )
            },
            navigationIcon = {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "뒤로가기",
                        tint = Color.Black
                    )
                }
            },
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                containerColor = Color.White
            ),
            actions = {
                // FCM 구독 상태에 따른 알림 아이콘
                IconButton(
                    onClick = { showSubscriptionDialog = true }
                ) {
                    when {
                        fcmUiState.isLoading -> {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = Color.Gray
                            )
                        }

                        fcmUiState.isSubscribed -> {
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = "알림 구독 중",
                                tint = MainColor
                            )
                        }

                        else -> {
                            Icon(
                                imageVector = Icons.Default.NotificationsNone,
                                contentDescription = "알림 구독 안함",
                                tint = Color.Gray
                            )
                        }
                    }
                }
            }
        )

        when {
            uiState.isLoading -> {
                // 로딩 상태
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    LoadingProgress()
                }
            }

            else -> {
                // 카테고리 탭 (정렬 옵션)
                LazyRow(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.categories) { category ->
                        CategoryTab(
                            category = category,
                            onClick = { bookListViewModel.changeSortType(category.name) }
                        )
                    }
                }

                // 책 목록
                if (uiState.books.isEmpty() && !uiState.isLoading) {
                    // 빈 상태
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "해당 카테고리에 책이 없습니다",
                                fontSize = 16.sp,
                                color = Color.Gray
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            TextButton(
                                onClick = { bookListViewModel.refreshBooks() }
                            ) {
                                Text(
                                    text = "새로고침",
                                    color = MainColor
                                )
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(uiState.books.chunked(2)) { bookPair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                BookCard(
                                    book = bookPair[0],
                                    modifier = Modifier.weight(1f),
                                    navController = navController,
                                )
                                if (bookPair.size > 1) {
                                    BookCard(
                                        book = bookPair[1],
                                        modifier = Modifier.weight(1f),
                                        navController = navController,
                                    )
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // FCM 구독/해제 다이얼로그
    if (showSubscriptionDialog && currentCategory != null) {
        FcmSubscriptionDialog(
            category = currentCategory,
            isSubscribed = fcmUiState.isSubscribed,
            isLoading = fcmUiState.isLoading,
            onSubscribe = {
                fcmViewModel.subscribeToCategory(currentCategory)
                showSubscriptionDialog = false
            },
            onUnsubscribe = {
                fcmViewModel.unsubscribeFromCategory(currentCategory)
                showSubscriptionDialog = false
            },
            onDismiss = { showSubscriptionDialog = false }
        )
    }

    // 에러 메시지 다이얼로그
    if (uiState.errorMessage != null) {
        AlertDialog(
            onDismissRequest = { bookListViewModel.clearErrorMessage() },
            title = { Text("오류") },
            text = { Text(uiState.errorMessage!!) },
            confirmButton = {
                TextButton(onClick = { bookListViewModel.clearErrorMessage() }) {
                    Text("확인")
                }
            }
        )
    }

    // FCM 에러 메시지 다이얼로그
    if (fcmUiState.errorMessage != null) {
        AlertDialog(
            onDismissRequest = { fcmViewModel.clearErrorMessage() },
            title = { Text("알림 설정 오류") },
            text = { Text(fcmUiState.errorMessage!!) },
            confirmButton = {
                TextButton(onClick = { fcmViewModel.clearErrorMessage() }) {
                    Text("확인")
                }
            }
        )
    }
    // FCM 성공 메시지 스낵바 (선택사항)
    if (fcmUiState.successMessage != null) {
        LaunchedEffect(fcmUiState.successMessage) {
            // 토스트 메시지나 스낵바 표시 (선택사항)
            fcmViewModel.clearSuccessMessage()
        }
    }

}

@Composable
fun CategoryTab(
    category: BookCategory,
    onClick: () -> Unit
) {
    val backgroundColor = if (category.isSelected) MainColor else Color.Transparent
    val textColor = if (category.isSelected) Color.White else Color.Gray

    Box(
        modifier = Modifier
            .background(
                color = backgroundColor,
                shape = RoundedCornerShape(20.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = category.name,
            fontSize = 14.sp,
            color = textColor,
            fontWeight = if (category.isSelected) FontWeight.Medium else FontWeight.Normal
        )
    }
}

@Composable
fun BookCard(
    book: BookItem,
    modifier: Modifier = Modifier,
    navController: NavHostController
) {
    Card(
        modifier = modifier
            .clickable {
                // Long ID를 String으로 변환
                navController.navigate(Screen.BookDetailScreen.createRoute(book.id.toString()))
            },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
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
                    .height(180.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 책 제목
            Text(
                text = book.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            // 작가
            Text(
                text = book.author,
                fontSize = 12.sp,
                color = Color.Gray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // 출판사 (빈 값이면 표시 안 함)
            if (book.publisher.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = book.publisher,
                    fontSize = 12.sp,
                    color = Color.Gray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 별점
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(5) { index ->
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = if (index < book.rating.toInt()) Color(0xFFFFD700) else Color.Gray.copy(
                            alpha = 0.3f
                        ),
                        modifier = Modifier.size(12.dp)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = String.format("%.1f", book.rating),
                    fontSize = 12.sp,
                    color = Color.Gray
                )
                if (book.reviewCount > 0) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "(${book.reviewCount})",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 가격
            Text(
                text = "${
                    String.format(
                        "%,d",
                        (book.price.replace(",", "").replace("원", "")
                            .toInt())
                    )
                }원",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MainColor
            )
        }
    }
}

@SuppressLint("ViewModelConstructorInComposable")
@Preview(showBackground = true)
@Composable
fun BookListScreenPreview() {
    BookListScreen(
        navController = rememberNavController(),
        fcmViewModel = FcmViewModel(LocalContext.current)
    )
}