package com.ssafy.readme.ui.screens.like

import android.annotation.SuppressLint
import androidx.compose.foundation.Image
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController

import com.ssafy.readme.navigation.Screen
import com.ssafy.readme.ui.theme.GrayColor
import com.ssafy.readme.ui.theme.MainColor
import com.ssafy.readme.viewmodel.NavigationViewModel

// 찜한 책 데이터 클래스
data class LikedBook(
    val id: Int,
    val title: String,
    val author: String,
    val price: String,
    val originalPrice: String? = null,
    val rating: Float,
    val reviewCount: Int,
    val imageRes: Int? = null,
    val isLiked: Boolean = true
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LikeScreen(
    onBackClick: () -> Unit = {},
    navController: NavHostController, navigationViewModel: NavigationViewModel
) {
    var viewMode by remember { mutableStateOf(ViewMode.GRID) } // GRID or LIST
    var likedBooks by remember { mutableStateOf(getSampleLikedBooks()) }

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
            navigationIcon = {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "뒤로가기",
                        tint = Color.Black
                    )
                }
            },
            actions = {
                IconButton(
                    onClick = {
                        viewMode = if (viewMode == ViewMode.GRID) ViewMode.LIST else ViewMode.GRID
                    }
                ) {
                    Icon(
                        imageVector = if (viewMode == ViewMode.GRID) Icons.Default.ViewList else Icons.Default.GridView,
                        contentDescription = "보기 모드 변경",
                        tint = Color.Black
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.White
            )
        )

        if (likedBooks.isEmpty()) {
            // 찜한 책이 없을 때
            EmptyLikeState()
        } else {
            // 찜한 책 목록
            when (viewMode) {
                ViewMode.GRID -> {
                    LikedBooksGrid(
                        books = likedBooks,
                        onLikeToggle = { book ->
                            likedBooks = likedBooks.map {
                                if (it.id == book.id) it.copy(isLiked = !it.isLiked) else it
                            }.filter { it.isLiked }
                        },
                        navController = navController
                    )
                }

                ViewMode.LIST -> {
                    LikedBooksList(
                        books = likedBooks,
                        onLikeToggle = { book ->
                            likedBooks = likedBooks.map {
                                if (it.id == book.id) it.copy(isLiked = !it.isLiked) else it
                            }.filter { it.isLiked }
                        },
                        navController = navController
                    )
                }
            }
        }
    }
}

enum class ViewMode {
    GRID, LIST
}

@Composable
fun LikedBooksGrid(
    books: List<LikedBook>,
    onLikeToggle: (LikedBook) -> Unit,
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
                onLikeToggle = { onLikeToggle(book) },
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
    onLikeToggle: (LikedBook) -> Unit,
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
                onLikeToggle = { onLikeToggle(book) },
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
                // 책 이미지
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Gray.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    if (book.imageRes != null) {
                        Image(
                            painter = painterResource(id = book.imageRes),
                            contentDescription = book.title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = "책 이미지",
                            tint = Color.Gray,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }

                // 하트 아이콘
                IconButton(
                    onClick = onLikeToggle,
                    modifier = Modifier.align(Alignment.TopEnd)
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
                    text = book.rating.toString(),
                    fontSize = 12.sp,
                    color = Color.Gray
                )


            }

            Spacer(modifier = Modifier.height(8.dp))

            // 가격
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = book.price,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MainColor
                    )

                    if (book.originalPrice != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = book.originalPrice,
                            fontSize = 12.sp,
                            color = GrayColor,
                            textDecoration = TextDecoration.LineThrough
                        )
                    } else {
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                // 장바구니 아이콘 버튼

                // 동그라미로 감싸기
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MainColor.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(
                        onClick = { /* 장바구니 추가 */ },
                        modifier = Modifier.size(20.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = "장바구니",
                            tint = MainColor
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
            // 책 이미지
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Gray.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                if (book.imageRes != null) {
                    Image(
                        painter = painterResource(id = book.imageRes),
                        contentDescription = book.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = "책 이미지",
                        tint = Color.Gray,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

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
                        text = book.rating.toString(),
                        fontSize = 12.sp,
                        color = Color.Gray
                    )


                }

                Spacer(modifier = Modifier.height(8.dp))

                // 가격
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        horizontalAlignment = Alignment.Start,
                    ) {
                        Text(
                            text = book.price,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MainColor
                        )

                        if (book.originalPrice != null) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = book.originalPrice,
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        } else {
                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }


                }
            }

            // 하트 아이콘
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,

                modifier = Modifier
                    .fillMaxHeight()
                    .padding(start = 8.dp, end = 4.dp)
            ) {

                IconButton(onClick = onLikeToggle) {
                    Icon(
                        imageVector = if (book.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "찜하기",
                        tint = if (book.isLiked) MainColor else GrayColor,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Spacer(modifier = Modifier.fillMaxHeight())

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MainColor.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(
                        onClick = { /* 장바구니 추가 */ },
                        modifier = Modifier.size(20.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = "장바구니",
                            tint = MainColor
                        )
                    }
                }
            }

        }
    }
}

@Composable
fun EmptyLikeState() {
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
            onClick = { /* 홈으로 이동 */ },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF4C6EF5)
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

// 샘플 데이터
fun getSampleLikedBooks(): List<LikedBook> {
    return listOf(
        LikedBook(
            id = 1,
            title = "그린지의 숲",
            author = "김미영",
            price = "18,000원",
            rating = 4.5f,
            reviewCount = 120,
            originalPrice = "20,000원",
        ),
        LikedBook(
            id = 2,
            title = "상업의 가르침",
            author = "박지은",
            price = "16,500원",
            rating = 4.8f,
            reviewCount = 98
        ),
        LikedBook(
            id = 3,
            title = "경제의 미래",
            author = "이성호",
            price = "22,000원",
            rating = 4.2f,
            reviewCount = 156
        ),
        LikedBook(
            id = 4,
            title = "한국의 역사",
            author = "오현정",
            price = "25,000원",
            rating = 4.7f,
            reviewCount = 87
        ),
        LikedBook(
            id = 5,
            title = "우주의 비밀",
            author = "최우진",
            price = "19,800원",
            rating = 4.4f,
            reviewCount = 112
        ),
        LikedBook(
            id = 6,
            title = "제주도의 사계절",
            author = "한송희",
            price = "17,500원",
            rating = 4.6f,
            reviewCount = 75
        )
    )
}

@SuppressLint("ViewModelConstructorInComposable")
@Preview(showBackground = true)
@Composable
fun LikeScreenPreview() {
    LikeScreen(navController = rememberNavController(), navigationViewModel = NavigationViewModel())
}