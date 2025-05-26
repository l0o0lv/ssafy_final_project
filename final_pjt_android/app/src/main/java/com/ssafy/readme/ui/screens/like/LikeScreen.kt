package com.ssafy.readme.ui.screens.like

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.ssafy.readme.navigation.BottomNavItem
import com.ssafy.readme.navigation.Screen
import com.ssafy.readme.ui.components.LoadingProgress
import com.ssafy.readme.ui.theme.GrayColor
import com.ssafy.readme.ui.theme.MainColor
import com.ssafy.readme.viewmodel.LikeSortType
import com.ssafy.readme.viewmodel.LikeViewModel
import com.ssafy.readme.viewmodel.LikedBook
import com.ssafy.readme.viewmodel.NavigationViewModel
import com.ssafy.readme.viewmodel.ViewMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LikeScreen(
    onBackClick: () -> Unit = {},
    navController: NavHostController,
    navigationViewModel: NavigationViewModel,
    likeViewModel: LikeViewModel = viewModel()
) {
    val uiState by likeViewModel.uiState.collectAsState()

    // 성공 메시지 자동 사라짐
    LaunchedEffect(uiState.successMessage) {
        if (uiState.successMessage != null) {
            kotlinx.coroutines.delay(2000) // 2초 후 사라짐
            likeViewModel.clearMessage()
        }
    }

    // 에러 메시지 표시
    LaunchedEffect(uiState.errorMessage) {
        if (uiState.errorMessage != null) {
            // 스낵바나 다이얼로그로 에러 표시 (선택사항)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // 상단 헤더
        TopAppBar(
            title = {
                Text(
                    text = "찜",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            },
            actions = {
                // 보기 모드 변경 버튼
                IconButton(
                    onClick = { likeViewModel.toggleViewMode() }
                ) {
                    Icon(
                        imageVector = if (uiState.viewMode == ViewMode.GRID) Icons.Default.ViewList else Icons.Default.GridView,
                        contentDescription = "보기 모드 변경",
                        tint = Color.Black
                    )
                }

                // 더보기 메뉴 (정렬, 필터 등)
                var showMenu by remember { mutableStateOf(false) }

                IconButton(onClick = { showMenu = true }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "더보기",
                        tint = Color.Black
                    )
                }

                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("새로고침") },
                        onClick = {
                            showMenu = false
                            likeViewModel.refreshLikedBooks()
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Refresh, contentDescription = null)
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("최근 찜한 순") },
                        onClick = {
                            showMenu = false
                            likeViewModel.sortBooks(LikeSortType.RECENTLY_ADDED)
                        },
                        leadingIcon = {
                            Icon(Icons.Default.AccessTime, contentDescription = null)
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("제목순") },
                        onClick = {
                            showMenu = false
                            likeViewModel.sortBooks(LikeSortType.TITLE)
                        },
                        leadingIcon = {
                            Icon(Icons.Default.SortByAlpha, contentDescription = null)
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("저자순") },
                        onClick = {
                            showMenu = false
                            likeViewModel.sortBooks(LikeSortType.AUTHOR)
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Person, contentDescription = null)
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("평점순") },
                        onClick = {
                            showMenu = false
                            likeViewModel.sortBooks(LikeSortType.RATING)
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Star, contentDescription = null)
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("가격 낮은 순") },
                        onClick = {
                            showMenu = false
                            likeViewModel.sortBooks(LikeSortType.PRICE_LOW_TO_HIGH)
                        },
                        leadingIcon = {
                            Icon(Icons.Default.TrendingDown, contentDescription = null)
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("가격 높은 순") },
                        onClick = {
                            showMenu = false
                            likeViewModel.sortBooks(LikeSortType.PRICE_HIGH_TO_LOW)
                        },
                        leadingIcon = {
                            Icon(Icons.Default.TrendingUp, contentDescription = null)
                        }
                    )
                    if (uiState.likedBooks.isNotEmpty()) {
                        Divider()
                        DropdownMenuItem(
                            text = { Text("전체 삭제", color = Color.Red) },
                            onClick = {
                                showMenu = false
                                likeViewModel.clearAllLikedBooks()
                            },
                            leadingIcon = {
                                Icon(Icons.Default.DeleteSweep, contentDescription = null, tint = Color.Red)
                            }
                        )
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.White
            )
        )

        // 메인 컨텐츠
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

            uiState.isEmpty -> {
                // 찜한 책이 없을 때
                EmptyLikeState(onExploreClick = {
                    // 홈 탭으로 이동
                    navigationViewModel.selectTab(BottomNavItem.Home.route)
                })
            }

            else -> {
                // 찜한 책 목록
                when (uiState.viewMode) {
                    ViewMode.GRID -> {
                        LikedBooksGrid(
                            books = uiState.likedBooks,
                            onLikeToggle = likeViewModel::toggleLike,
                            onAddToCart = likeViewModel::addToCart,
                            navController = navController
                        )
                    }

                    ViewMode.LIST -> {
                        LikedBooksList(
                            books = uiState.likedBooks,
                            onLikeToggle = likeViewModel::toggleLike,
                            onAddToCart = likeViewModel::addToCart,
                            navController = navController
                        )
                    }
                }
            }
        }
    }

    // 성공 메시지 스낵바
    if (uiState.successMessage != null) {
        LaunchedEffect(uiState.successMessage) {
            // 스낵바 표시 로직 (필요시 구현)
        }
    }

    // 에러 메시지 다이얼로그
    if (uiState.errorMessage != null) {
        AlertDialog(
            onDismissRequest = { likeViewModel.clearMessage() },
            title = { Text("알림") },
            text = { Text(uiState.errorMessage!!) },
            confirmButton = {
                TextButton(onClick = { likeViewModel.clearMessage() }) {
                    Text("확인")
                }
            }
        )
    }
}

@Composable
fun LikedBooksGrid(
    books: List<LikedBook>,
    onLikeToggle: (Long) -> Unit,
    onAddToCart: (Long) -> Unit,
    navController: NavHostController
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(books) { book ->
            LikedBookGridItem(
                book = book,
                onLikeToggle = { onLikeToggle(book.id) },
                onAddToCart = { onAddToCart(book.id) },
                navController = navController
            )
        }

        // 바텀 네비게이션 공간
        item {
            Spacer(modifier = Modifier.height(100.dp))
        }
        item {
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

@Composable
fun LikedBooksList(
    books: List<LikedBook>,
    onLikeToggle: (Long) -> Unit,
    onAddToCart: (Long) -> Unit,
    navController: NavHostController
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(books) { book ->
            LikedBookListItem(
                book = book,
                onLikeToggle = { onLikeToggle(book.id) },
                onAddToCart = { onAddToCart(book.id) },
                navController = navController
            )
        }

        // 바텀 네비게이션 공간
        item {
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

@Composable
fun LikedBookGridItem(
    book: LikedBook,
    onLikeToggle: () -> Unit,
    onAddToCart: () -> Unit,
    navController: NavHostController
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                navController.navigate(Screen.BookDetailScreen.createRoute(book.id.toString()))
            },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Box {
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

                // 하트 아이콘
                IconButton(
                    onClick = onLikeToggle,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .background(
                            Color.White.copy(alpha = 0.8f),
                            RoundedCornerShape(50)
                        )
                ) {
                    Icon(
                        imageVector = if (book.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "찜하기",
                        tint = if (book.isLiked) MainColor else GrayColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 책 제목
            Text(
                text = book.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            // 저자
            Text(
                text = book.author,
                fontSize = 12.sp,
                color = Color.Gray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            // 평점
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = Color(0xFFFFD700),
                    modifier = Modifier.size(14.dp)
                )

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
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text ="${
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

                    if (book.originalPrice != null) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text ="${
                                String.format(
                                    "%,d",
                                    (book.originalPrice.replace(",", "").replace("원", "")
                                        .toInt())
                                )
                            }원",

                            fontSize = 12.sp,
                            color = GrayColor,
                            textDecoration = TextDecoration.LineThrough
                        )
                    } else {
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // 장바구니 아이콘 버튼
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MainColor.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(
                        onClick = onAddToCart,
                        modifier = Modifier.size(20.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = "장바구니",
                            tint = MainColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LikedBookListItem(
    book: LikedBook,
    onLikeToggle: () -> Unit,
    onAddToCart: () -> Unit,
    navController: NavHostController
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                navController.navigate(Screen.BookDetailScreen.createRoute(book.id.toString()))
            },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 네트워크 이미지
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(book.imageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = book.title,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(16.dp))

            // 책 정보
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = book.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = book.author,
                    fontSize = 14.sp,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = Color(0xFFFFD700),
                        modifier = Modifier.size(16.dp)
                    )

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
                Column(
                    horizontalAlignment = Alignment.Start,
                ) {
                    Text(
                        text = "${
                            String.format(
                                "%,d",
                                (book.price.replace(",", "").replace("원", "")
                                    .toInt())
                            )
                        }원",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MainColor
                    )

                    if (book.originalPrice != null) {
                        Text(
                            text = "${
                                String.format(
                                    "%,d",
                                    (book.originalPrice.replace(",", "").replace("원", "")
                                        .toInt())
                                )
                            }원",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            textDecoration = TextDecoration.LineThrough
                        )
                    }
                }
            }

            // 하트 아이콘과 장바구니 버튼
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(start = 8.dp)
            ) {
                IconButton(onClick = onLikeToggle) {
                    Icon(
                        imageVector = if (book.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "찜하기",
                        tint = if (book.isLiked) MainColor else GrayColor,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MainColor.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(
                        onClick = onAddToCart,
                        modifier = Modifier.size(20.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = "장바구니",
                            tint = MainColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyLikeState(onExploreClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.FavoriteBorder,
            contentDescription = null,
            tint = Color.Gray.copy(alpha = 0.5f),
            modifier = Modifier.size(80.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "찜한 책이 없습니다",
            fontSize = 18.sp,
            color = Color.Gray,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "마음에 드는 책을 찜해보세요",
            fontSize = 14.sp,
            color = Color.Gray.copy(alpha = 0.7f)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onExploreClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = MainColor
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = "책 둘러보기",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@SuppressLint("ViewModelConstructorInComposable")
@Preview(showBackground = true)
@Composable
fun LikeScreenPreview() {
    LikeScreen(
        navController = rememberNavController(),
        navigationViewModel = NavigationViewModel()
    )
}