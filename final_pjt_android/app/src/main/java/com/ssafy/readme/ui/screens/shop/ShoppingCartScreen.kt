package com.ssafy.readme.ui.screens.shop

import android.annotation.SuppressLint
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.ssafy.readme.navigation.BottomNavItem

import com.ssafy.readme.navigation.Screen
import com.ssafy.readme.ui.components.LoadingProgress
import com.ssafy.readme.viewmodel.CartItem
import com.ssafy.readme.viewmodel.CartViewModel
import com.ssafy.readme.viewmodel.NavigationViewModel
import java.text.NumberFormat
import java.util.*
import kotlin.math.roundToInt

private const val TAG = "ShoppingCartScreen_싸피"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingCartScreen(
    onBackClick: () -> Unit = {},
    navController: NavHostController,
    navigationViewModel: NavigationViewModel,
    cartViewModel: CartViewModel = viewModel()
) {
    val uiState by cartViewModel.uiState.collectAsState()

    // 성공 메시지 자동 사라짐
    LaunchedEffect(uiState.successMessage) {
        if (uiState.successMessage != null) {
            kotlinx.coroutines.delay(3000) // 3초 후 사라짐
            cartViewModel.clearMessage()
        }
    }

    // 에러 메시지 표시
    LaunchedEffect(uiState.errorMessage) {
        if (uiState.errorMessage != null) {
            // 스낵바나 다이얼로그로 에러 표시 (선택사항)
        }
    }

    // BottomSheet 상태 관리
    val density = LocalDensity.current
    val bottomSheetHeight = 300.dp
    val bottomSheetHeightPx = with(density) { bottomSheetHeight.toPx() }
    val minHeight = 100.dp
    val minHeightPx = with(density) { minHeight.toPx() }

    var offsetY by remember { mutableStateOf(bottomSheetHeightPx - minHeightPx) }
    val maxOffset = bottomSheetHeightPx - minHeightPx

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // 상단 헤더
            TopAppBar(
                title = {
                    Text(
                        text = "장바구니",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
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

                uiState.cartItems.isEmpty() -> {
                    // 장바구니가 비어있을 때
                    EmptyCartState(onExploreClick = {
                        // 홈 탭으로 이동
                        navigationViewModel.selectTab(BottomNavItem.Home.route)
                    })
                }

                else -> {
                    // 장바구니 아이템 목록
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .padding(bottom = minHeight), // BottomSheet 최소 높이만큼 패딩
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(vertical = 16.dp)
                    ) {
                        items(uiState.cartItems) { item ->
                            CartItemCard(
                                item = item,
                                onQuantityChange = { newQuantity ->
                                    cartViewModel.updateQuantity(item.cartId, newQuantity)
                                },
                                onRemove = {
                                    cartViewModel.removeItem(item.cartId)
                                },
                                navController = navController
                            )
                        }
                    }
                }
            }
        }

        // BottomSheet OrderSummary
        if (uiState.cartItems.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(bottomSheetHeight)
                    .offset { IntOffset(0, offsetY.roundToInt()) }
                    .align(Alignment.BottomCenter)
                    .zIndex(1f)
            ) {
                BottomSheetOrderSummary(
                    subtotal = uiState.subtotal,
                    shippingFee = uiState.shippingFee,
                    totalAmount = uiState.totalAmount,
                    isLoading = uiState.isLoading, // 로딩 상태 전달
                    onOrderClick = {
                        cartViewModel.placeOrder()
                        navController.navigate(
                            Screen.OrderSuccessScreen.createRoute(
                                totalAmount = uiState.totalAmount.toString()
                            )
                        ) {
                            // 장바구니 화면을 백스택에서 제거
                            popUpTo(BottomNavItem.ShoppingCart.route) {
                                inclusive = true
                            }
                        }
                        cartViewModel.updateCartState(emptyList())
                        cartViewModel.clearMessage()
                    },
                    onDrag = { dragAmount ->
                        if (!uiState.isLoading) {
                            offsetY = (offsetY + dragAmount).coerceIn(0f, maxOffset)
                        }
                    }
                )
            }
        }
    }


    if (uiState.successMessage != null) {
        LaunchedEffect(uiState.successMessage) {
            // 주문 완료 화면으로 이동
            Log.d(TAG, "ShoppingCartScreen: ${uiState.totalAmount}")

        }
    }


    // 에러 메시지 다이얼로그
    if (uiState.errorMessage != null) {
        AlertDialog(
            onDismissRequest = { cartViewModel.clearErrorMessage() },
            title = { Text("오류") },
            text = { Text(uiState.errorMessage!!) },
            confirmButton = {
                TextButton(onClick = { cartViewModel.clearErrorMessage() }) {
                    Text("확인")
                }
            }
        )
    }
}

@Composable
fun BottomSheetOrderSummary(
    subtotal: Int,
    shippingFee: Int,
    totalAmount: Int,
    isLoading: Boolean = false, // 로딩 상태 추가
    onOrderClick: () -> Unit,
    onDrag: (Float) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        if (!isLoading) {
                            onDrag(dragAmount.y)
                        }
                    }
                }
        ) {
            // 드래그 핸들
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(4.dp)
                        .background(
                            Color.Gray.copy(alpha = 0.3f),
                            RoundedCornerShape(2.dp)
                        )
                )
            }

            // 간단한 총액 표시 (축소된 상태에서 보이는 부분)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "총 결제금액",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = formatPrice(totalAmount),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4C6EF5)
                )
            }

            // 상세 정보 (확장된 상태에서 보이는 부분)
            Column(
                modifier = Modifier.padding(horizontal = 20.dp)
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                // 상품금액
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "상품금액",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = if (subtotal > 0) formatPrice(subtotal) else "0원",
                        fontSize = 14.sp,
                        color = Color.Black
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 배송비
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "배송비",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = if (shippingFee > 0) formatPrice(shippingFee) else "0원",
                        fontSize = 14.sp,
                        color = Color.Black
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                HorizontalDivider(color = Color.Gray.copy(alpha = 0.3f))

                Spacer(modifier = Modifier.height(20.dp))

                // 주문하기 버튼
                Button(
                    onClick = onOrderClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF6B7280)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    enabled = totalAmount > 0 && !isLoading // 주문 가능 조건
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Text(
                            text = "주문하기",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CartItemCard(
    item: CartItem,
    onQuantityChange: (Int) -> Unit,
    onRemove: () -> Unit,
    navController: NavHostController
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                navController.navigate(Screen.BookDetailScreen.createRoute(item.bookId.toString()))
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
                    .data(item.imageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = item.title,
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
                // 제목과 삭제 버튼
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = item.title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Black,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    IconButton(
                        onClick = onRemove,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "삭제",
                            tint = Color.Gray,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // 저자
                Text(
                    text = item.author,
                    fontSize = 14.sp,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(8.dp))

                // 가격
                Text(
                    text = formatPrice(item.price),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4C6EF5)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // 수량 조절 및 총 가격
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 수량 조절
                    QuantitySelector(
                        quantity = item.quantity,
                        onQuantityChange = onQuantityChange
                    )

                    // 총 가격
                    Text(
                        text = formatPrice(item.price * item.quantity),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
            }
        }
    }
}

@Composable
fun QuantitySelector(
    quantity: Int,
    onQuantityChange: (Int) -> Unit
) {
    Box(
        modifier = Modifier
            .background(Color.White, RoundedCornerShape(8.dp))
            .border(1.dp, Color.Gray.copy(alpha = 0.3f), RoundedCornerShape(50.dp))

    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 감소 버튼
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(
                        Color.Gray.copy(alpha = 0.1f),
                        RoundedCornerShape(
                            topStart = 50.dp,
                            topEnd = 0.dp,
                            bottomStart = 50.dp,
                            bottomEnd = 0.dp
                        )
                    )
                    .clickable(
                        enabled = quantity > 1,
                        onClick = { if (quantity > 1) onQuantityChange(quantity - 1) }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Remove,
                    contentDescription = "수량 감소",
                    tint = if (quantity > 1) Color.Black else Color.Gray.copy(alpha = 0.5f),
                    modifier = Modifier.size(14.dp)
                )
            }

            // 수량 표시
            Text(
                text = quantity.toString(),
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(20.dp)
            )

            // 증가 버튼
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(
                        Color.Gray.copy(alpha = 0.1f),
                        RoundedCornerShape(
                            topStart = 0.dp,
                            topEnd = 50.dp,
                            bottomStart = 0.dp,
                            bottomEnd = 50.dp
                        )
                    )
                    .clickable { onQuantityChange(quantity + 1) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "수량 증가",
                    tint = Color.Black,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
fun EmptyCartState(onExploreClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.ShoppingCart,
            contentDescription = null,
            tint = Color.Gray.copy(alpha = 0.5f),
            modifier = Modifier.size(80.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "장바구니가 비어있습니다",
            fontSize = 18.sp,
            color = Color.Gray,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "원하는 책을 담아보세요",
            fontSize = 14.sp,
            color = Color.Gray.copy(alpha = 0.7f)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onExploreClick,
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

// 가격 포맷팅 함수
fun formatPrice(price: Int): String {
    return NumberFormat.getNumberInstance(Locale.KOREA).format(price) + "원"
}

@SuppressLint("ViewModelConstructorInComposable")
@Preview(showBackground = true)
@Composable
fun ShoppingCartScreenPreview() {
    ShoppingCartScreen(
        navController = rememberNavController(),
        navigationViewModel = NavigationViewModel()
    )
}