package com.ssafy.readme.ui.screens.home

import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.Star
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.ssafy.readme.navigation.Screen
import com.ssafy.readme.ui.theme.MainColor

data class BookCategory(
    val name: String,
    val isSelected: Boolean = false
)

data class BookItem(
    val id: Int,
    val title: String,
    val author: String,
    val publisher: String,
    val rating: Float,
    val price: String,
    val imageRes: Int? = null,
    val backgroundColor: Color = Color.Gray
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookListScreen(
    onBackClick: () -> Unit = {},
    navController: NavHostController,
) {
    var selectedCategory by remember { mutableStateOf("최신순") }

    val categories = listOf(
        BookCategory("최신순", selectedCategory == "최신순"),
        BookCategory("인기순", selectedCategory == "인기순"),
        BookCategory("가격 낮은순", selectedCategory == "가격 낮은순"),
        BookCategory("가격 높은순", selectedCategory == "가격 높은순")
    )

    val books = getSampleBooks()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // 상단 툴바
        CenterAlignedTopAppBar(
            title = {
                Text(
                    text = "소설",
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
            )
        )

        // 카테고리 탭
        LazyRow(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { category ->
                CategoryTab(
                    category = category,
                    onClick = { selectedCategory = category.name }
                )
            }
        }

        // 책 목록
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(books.chunked(2)) { bookPair ->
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

@Composable
fun CategoryTab(
    category: BookCategory,
    onClick: () -> Unit
) {
    val backgroundColor = if (category.isSelected) MainColor else Color.Transparent
    val textColor = if (category.isSelected) Color.White else Color.Gray
    val borderColor = if (category.isSelected) MainColor else Color.Gray.copy(alpha = 0.3f)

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
            .clickable { navController.navigate(Screen.BookDetailScreen.createRoute(book.id.toString())) },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            // 책 이미지
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(
                        color = book.backgroundColor,
                        shape = RoundedCornerShape(8.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (book.imageRes != null) {
                    Image(
                        painter = painterResource(id = book.imageRes),
                        contentDescription = book.title,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    // 책 제목을 이미지 대신 표시
                    Text(
                        text = book.title.take(10),
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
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

            Spacer(modifier = Modifier.height(4.dp))

            // 출판사
            Text(
                text = book.publisher,
                fontSize = 12.sp,
                color = Color.Gray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 별점
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(5) { index ->
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = if (index < book.rating) Color(0xFFFFD700) else Color.Gray.copy(alpha = 0.3f),
                        modifier = Modifier.size(12.dp)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = book.rating.toString(),
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 가격
            Text(
                text = book.price,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MainColor
            )
        }
    }
}

// 샘플 데이터
private fun getSampleBooks(): List<BookItem> {
    return listOf(
        BookItem(
            id = 1,
            title = "그림자의 잔영: 기분",
            author = "김민수",
            publisher = "말리리",
            rating = 4.5f,
            price = "18,000원",
            backgroundColor = Color(0xFF8B5CF6)
        ),
        BookItem(
            id = 2,
            title = "아이가 실거지 우리",
            author = "이혜연",
            publisher = "",
            rating = 4.0f,
            price = "16,500원",
            backgroundColor = Color(0xFFEC4899)
        ),
        BookItem(
            id = 3,
            title = "민관갈리 정앙기",
            author = "최훈영 외: 마스터헌 오리스링",
            publisher = "",
            rating = 4.0f,
            price = "19,800원",
            backgroundColor = Color(0xFFDC2626)
        ),
        BookItem(
            id = 4,
            title = "호철설 외외: 역시 소설",
            author = "박영국",
            publisher = "",
            rating = 4.2f,
            price = "22,000원",
            backgroundColor = Color(0xFFEAB308)
        ),
        BookItem(
            id = 5,
            title = "길빈터 연씨",
            author = "2089: 새로운 시대",
            publisher = "최우주",
            rating = 4.5f,
            price = "17,500원",
            backgroundColor = Color(0xFF3B82F6)
        ),
        BookItem(
            id = 6,
            title = "전정",
            author = "머매약 출: 합커가 소설",
            publisher = "이지원",
            rating = 4.7f,
            price = "20,500원",
            backgroundColor = Color(0xFF1E40AF)
        ),
        BookItem(
            id = 7,
            title = "마음의 바로: 심리 소설",
            author = "김현미",
            publisher = "감성문",
            rating = 4.1f,
            price = "18,900원",
            backgroundColor = Color(0xFF059669)
        ),
        BookItem(
            id = 8,
            title = "물거의 힘치: 운동소설",
            author = "홍승헌",
            publisher = "운갈편",
            rating = 4.6f,
            price = "16,000원",
            backgroundColor = Color(0xFFEAB308)
        )
    )
}

@Preview(showBackground = true)
@Composable
fun BookListScreenPreview() {
    BookListScreen(navController = rememberNavController())
}