package com.ssafy.readme.ui.screens.my

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.ssafy.readme.ui.components.LoadingProgress
import com.ssafy.readme.ui.theme.MainColor
import com.ssafy.readme.viewmodel.OrderDetailViewModel
import com.ssafy.readme.viewmodel.OrderDetail
import com.ssafy.readme.viewmodel.OrderItem
import com.ssafy.readme.viewmodel.ShippingInfo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailScreen(
    orderId: String = "1",
    onBackClick: () -> Unit = {},
    orderDetailViewModel: OrderDetailViewModel = viewModel()
) {
    val uiState by orderDetailViewModel.uiState.collectAsState()

    // 화면 진입 시 주문 상세 정보 로드
    LaunchedEffect(orderId) {
        orderDetailViewModel.loadOrderDetail(orderId)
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
                    text = "주문 상세",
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
            uiState.orderDetail != null -> {
                // 스크롤 가능한 콘텐츠
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    item {
                        // 주문 정보
                        OrderInfoSection(orderDetail = uiState.orderDetail!!)
                    }

                    item {
                        // 주문 상품
                        OrderItemsSection(items = uiState.orderDetail!!.items)
                    }

                    item {
                        // 결제 금액
                        PaymentAmountSection(orderDetail = uiState.orderDetail!!)
                    }

                    item {
                        // 배송지 정보
                        ShippingInfoSection(shippingInfo = uiState.orderDetail!!.shippingInfo)
                    }
                }
            }
        }
    }

    // 에러 메시지 다이얼로그
    if (uiState.errorMessage != null) {
        AlertDialog(
            onDismissRequest = { orderDetailViewModel.clearErrorMessage() },
            title = { Text("알림") },
            text = { Text(uiState.errorMessage!!) },
            confirmButton = {
                TextButton(onClick = { orderDetailViewModel.clearErrorMessage() }) {
                    Text("확인")
                }
            },
            dismissButton = {
                TextButton(onClick = { orderDetailViewModel.refreshOrderDetail(orderId) }) {
                    Text("다시 시도")
                }
            }
        )
    }
}

@Composable
fun OrderInfoSection(orderDetail: OrderDetail) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "주문번호",
                fontSize = 14.sp,
                color = Color.Gray
            )
            Text(
                text = orderDetail.orderNumber,
                fontSize = 14.sp,
                color = Color.Black,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "주문일자",
                fontSize = 14.sp,
                color = Color.Gray
            )
            Text(
                text = orderDetail.orderDate,
                fontSize = 14.sp,
                color = Color.Black,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun OrderItemsSection(items: List<OrderItem>) {
    Column {
        Text(
            text = "주문 상품",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(16.dp))

        items.forEach { item ->
            OrderItemCard(item = item)
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun OrderItemCard(item: OrderItem) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 책 이미지 (네트워크 이미지)
        if (item.imageUrl.isNotBlank()) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(item.imageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = item.title,
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(6.dp)),
                contentScale = ContentScale.Crop
            )
        } else {
            // 기본 이미지
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .background(
                        Color.Gray.copy(alpha = 0.3f),
                        RoundedCornerShape(6.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = item.title.take(2),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }
        }

        // 책 정보
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = item.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "${item.author} | ${item.publisher}",
                fontSize = 12.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${item.quantity}권",
                fontSize = 12.sp,
                color = Color.Gray
            )
        }

        // 가격 정보
        Column(
            horizontalAlignment = Alignment.End
        ) {
            // 할인된 가격 표시
            if (item.salePrice != item.unitPrice) {
                Text(
                    text = "${String.format("%,d", item.totalPrice)}원",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                )
                Spacer(modifier = Modifier.height(2.dp))
            }

            Text(
                text = "${String.format("%,d", item.totalSalePrice)}원",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black
            )
        }
    }
}

@Composable
fun PaymentAmountSection(orderDetail: OrderDetail) {
    Column {
        Text(
            text = "결제 금액",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 상품 금액
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "상품 금액",
                fontSize = 14.sp,
                color = Color.Gray
            )
            Text(
                text = "${String.format("%,d", orderDetail.subtotal)}원",
                fontSize = 14.sp,
                color = Color.Black
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 할인 금액
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "할인 금액",
                fontSize = 14.sp,
                color = Color.Gray
            )
            Text(
                text = "-${String.format("%,d", orderDetail.discountAmount)}원",
                fontSize = 14.sp,
                color = Color.Red
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        HorizontalDivider(
            color = Color.Gray.copy(alpha = 0.3f),
            thickness = 1.dp
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 총 결제 금액
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "총 결제 금액",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Text(
                text = "${String.format("%,d", orderDetail.totalAmount)}원",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MainColor
            )
        }
    }
}

@Composable
fun ShippingInfoSection(shippingInfo: ShippingInfo) {
    Column {
        Text(
            text = "배송지 정보",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 받는 사람
        InfoRow(
            label = "받는 사람",
            value = shippingInfo.receiverName
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 연락처
        InfoRow(
            label = "연락처",
            value = shippingInfo.phone
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 주소
        InfoRow(
            label = "주소",
            value = shippingInfo.address
        )
    }
}

@Composable
fun InfoRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            color = Color.Gray,
            modifier = Modifier.width(60.dp)
        )
        Text(
            text = value,
            fontSize = 14.sp,
            color = Color.Black,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun OrderDetailScreenPreview() {
    OrderDetailScreen()
}