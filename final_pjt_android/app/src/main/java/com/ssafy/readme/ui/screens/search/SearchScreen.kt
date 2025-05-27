package com.ssafy.readme.ui.screens.search

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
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
import com.ssafy.readme.ui.components.LoadingProgress
import com.ssafy.readme.ui.components.NfcTagDialog
import com.ssafy.readme.ui.theme.MainColor
import com.ssafy.readme.viewmodel.NavigationViewModel
import com.ssafy.readme.viewmodel.SearchResult
import com.ssafy.readme.viewmodel.SearchUiState
import com.ssafy.readme.viewmodel.SearchViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    onBackClick: () -> Unit = {},
    navController: NavHostController,
    navigationViewModel: NavigationViewModel,
    searchViewModel: SearchViewModel = viewModel()
) {
    val uiState by searchViewModel.uiState.collectAsState()
    val keyboardController = LocalSoftwareKeyboardController.current

    // NFC 다이얼로그 표시 상태
    var showNfcDialog by remember { mutableStateOf(false) }

    // 성공 메시지 자동 사라짐
    LaunchedEffect(uiState.successMessage) {
        if (uiState.successMessage != null) {
            delay(2000)
            searchViewModel.clearMessage()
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
                    text = "검색",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                )
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.White
            ),
            actions = {
                IconButton(onClick = { showNfcDialog = true }) {
                    Icon(
                        imageVector = Icons.Default.Nfc,
                        contentDescription = "NFC 태그",
                        tint = Color.Black
                    )
                }
            },
        )

        // 검색바
        SearchBar(
            query = uiState.searchQuery,
            onQueryChange = searchViewModel::updateSearchQuery,
            onSearch = {
                keyboardController?.hide()
                searchViewModel.search()
            },
            onClear = searchViewModel::clearSearchQuery,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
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

            !uiState.hasSearched -> {
                // 검색 전 상태 (최근 검색어, 인기 검색어)
                SearchInitialState(
                    uiState = uiState,
                    onRecentSearchClick = { query ->
                        searchViewModel.updateSearchQuery(query)
                        searchViewModel.search(query)
                    },
                    onPopularSearchClick = { query ->
                        searchViewModel.updateSearchQuery(query)
                        searchViewModel.search(query)
                    },
                    onRemoveRecentSearch = searchViewModel::removeRecentSearch,
                    onClearRecentSearches = searchViewModel::clearRecentSearches
                )
            }

            uiState.searchResults.isEmpty() -> {
                // 검색 결과 없음
                NoSearchResults(query = uiState.searchQuery)
            }

            else -> {
                // 검색 결과 표시
                SearchResultList(
                    results = uiState.searchResults,
                    navController = navController
                )
            }
        }
    }

    NfcTagDialog(
        isVisible = showNfcDialog,
        onDismiss = { showNfcDialog = false }
    )

    // 에러 메시지 다이얼로그
    if (uiState.errorMessage != null) {
        AlertDialog(
            onDismissRequest = { searchViewModel.clearMessage() },
            title = { Text("알림") },
            text = { Text(uiState.errorMessage!!) },
            confirmButton = {
                TextButton(onClick = { searchViewModel.clearMessage() }) {
                    Text("확인")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = {
            Text(
                text = "읽고 싶은 책을 검색해보세요",
                color = Color.Gray,
                fontSize = 14.sp
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "검색",
                tint = Color.Gray
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = onClear) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = "지우기",
                        tint = Color.Gray
                    )
                }
            }
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch() }),
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MainColor,
            unfocusedBorderColor = Color.Gray.copy(alpha = 0.3f),
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White
        )
    )
}

@Composable
fun SearchInitialState(
    uiState: SearchUiState,
    onRecentSearchClick: (String) -> Unit,
    onPopularSearchClick: (String) -> Unit,
    onRemoveRecentSearch: (String) -> Unit,
    onClearRecentSearches: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // 최근 검색어
        if (uiState.recentSearches.isNotEmpty()) {
            item {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "최근 검색어",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        TextButton(onClick = onClearRecentSearches) {
                            Text(
                                text = "전체 삭제",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(uiState.recentSearches) { search ->
                            SearchChip(
                                text = search,
                                onClick = { onRecentSearchClick(search) },
                                onRemove = { onRemoveRecentSearch(search) },
                                showRemove = true
                            )
                        }
                    }
                }
            }
        }

        // 인기 검색어
        if (uiState.popularSearches.isNotEmpty()) {
            item {
                Column {
                    Text(
                        text = "인기 검색어",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(uiState.popularSearches) { search ->
                            SearchChip(
                                text = search,
                                onClick = { onPopularSearchClick(search) },
                                showRemove = false
                            )
                        }
                    }
                }
            }
        }

        // 추천 검색어나 다른 컨텐츠
        item {
            SearchEmptyState()
        }
    }
}

@Composable
fun SearchChip(
    text: String,
    onClick: () -> Unit,
    onRemove: (() -> Unit)? = null,
    showRemove: Boolean = false
) {
    FilterChip(
        onClick = onClick,
        label = {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = text,
                    fontSize = 14.sp
                )
                if (showRemove && onRemove != null) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "삭제",
                        modifier = Modifier
                            .size(16.dp)
                            .clickable { onRemove() },
                        tint = Color.Gray
                    )
                }
            }
        },
        selected = false,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = MainColor.copy(alpha = 0.1f),
            labelColor = Color.Black
        ),
        shape = RoundedCornerShape(12.dp),
        border = null
    )
}

@Composable
fun SearchEmptyState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Search,
            contentDescription = null,
            tint = Color.Gray.copy(alpha = 0.5f),
            modifier = Modifier.size(80.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "검색어를 입력해주세요",
            fontSize = 16.sp,
            color = Color.Gray,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "책 제목이나 저자명으로 검색할 수 있어요",
            fontSize = 14.sp,
            color = Color.Gray.copy(alpha = 0.7f)
        )
    }
}

@Composable
fun NoSearchResults(query: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.SearchOff,
            contentDescription = null,
            tint = Color.Gray.copy(alpha = 0.5f),
            modifier = Modifier.size(80.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "'$query'에 대한\n검색 결과가 없습니다",
            fontSize = 16.sp,
            color = Color.Gray,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "다른 검색어로 시도해보세요",
            fontSize = 14.sp,
            color = Color.Gray.copy(alpha = 0.7f)
        )
    }
}

@Composable
fun SearchResultList(
    results: List<SearchResult>,
    navController: NavHostController
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "검색 결과 ${results.size}건",
                fontSize = 14.sp,
                color = Color.Gray,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        items(results) { result ->
            SearchResultItem(
                result = result,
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
fun SearchResultItem(
    result: SearchResult,
    navController: NavHostController
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                navController.navigate(Screen.BookDetailScreen.createRoute(result.id.toString()))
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
                    .data(result.imageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = result.title,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(16.dp))

            // 책 정보
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = result.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = result.author,
                    fontSize = 14.sp,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (result.rating > 0) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = Color(0xFFFFD700),
                            modifier = Modifier.size(16.dp)
                        )

                        Spacer(modifier = Modifier.width(4.dp))

                        Text(
                            text = String.format("%.1f", result.rating),
                            fontSize = 12.sp,
                            color = Color.Gray
                        )

                        if (result.reviewCount > 0) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "(${result.reviewCount})",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "${
                        String.format(
                            "%,d",
                            (result.price.replace(",", "").replace("원", "")
                                .toInt())
                        )
                    }원",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MainColor
                )
            }
        }
    }
}

@SuppressLint("ViewModelConstructorInComposable")
@Preview(showBackground = true)
@Composable
fun SearchScreenPreview() {
    SearchScreen(
        navController = rememberNavController(),
        navigationViewModel = NavigationViewModel()
    )
}