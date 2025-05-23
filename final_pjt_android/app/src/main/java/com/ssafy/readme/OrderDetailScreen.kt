package com.ssafy.readme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ssafy.readme.ui.theme.MainColor

data class OrderDetail(
    val orderNumber: String,
    val orderDate: String,
    val items: List<OrderItem>,
    val subtotal: Int,
    val discountAmount: Int,
    val totalAmount: Int,
    val shippingInfo: ShippingInfo
)

data class OrderItem(
    val id: Int,
    val title: String,
    val author: String,
    val publisher: String,
    val quantity: Int,
    val price: Int,
    val backgroundColor: Color = Color.Gray
)

data class ShippingInfo(
    val receiverName: String,
    val phone: String,
    val address: String,
    val detailAddress: String,
    val zipCode: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailScreen(
    orderId: String = "20250518123456678",
    onBackClick: () -> Unit = {}
) {
    val orderDetail = getSampleOrderDetail(orderId)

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

        // 스크롤 가능한 콘텐츠
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                // 주문 정보
                OrderInfoSection(orderDetail = orderDetail)
            }

            item {
                // 주문 상품
                OrderItemsSection(items = orderDetail.items)
            }

            item {
                // 결제 금액
                PaymentAmountSection(orderDetail = orderDetail)
            }

            item {
                // 배송지 정보
                ShippingInfoSection(shippingInfo = orderDetail.shippingInfo)
            }
        }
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
        // 책 이미지
        Box(
            modifier = Modifier
                .size(60.dp)
                .background(
                    item.backgroundColor,
                    RoundedCornerShape(6.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = item.title.take(3),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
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

        // 가격
        Text(
            text = "${String.format("%,d", item.price)}원",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black
        )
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
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
//            crossAxisAlignment = Alignment.Top
        ) {
            Text(
                text = "주소",
                fontSize = 14.sp,
                color = Color.Gray,
                modifier = Modifier.width(60.dp)
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "(${shippingInfo.zipCode}) ${shippingInfo.address}",
                    fontSize = 14.sp,
                    color = Color.Black,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = shippingInfo.detailAddress,
                    fontSize = 14.sp,
                    color = Color.Black,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 18.sp
                )
            }
        }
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

// 샘플 데이터
private fun getSampleOrderDetail(orderId: String): OrderDetail {
    return OrderDetail(
        orderNumber = orderId,
        orderDate = "2025.05.18",
        items = listOf(
            OrderItem(
                id = 1,
                title = "바쁘고 힘든 사람이라니",
                author = "마기꾸이밤",
                publisher = "위북출판",
                quantity = 1,
                price = 18000,
                backgroundColor = Color(0xFF8B5CF6)
            ),
            OrderItem(
                id = 2,
                title = "우리들을 행복한 시간",
                author = "춤쟁이",
                publisher = "혜문책방",
                quantity = 1,
                price = 15000,
                backgroundColor = Color(0xFF06B6D4)
            ),
            OrderItem(
                id = 3,
                title = "시간의 책예",
                author = "김명진",
                publisher = "한명문화출판",
                quantity = 1,
                price = 12000,
                backgroundColor = Color(0xFF10B981)
            )
        ),
        subtotal = 45000,
        discountAmount = 2000,
        totalAmount = 46000,
        shippingInfo = ShippingInfo(
            receiverName = "김아연",
            phone = "010-1234-5678",
            address = "서울시 강남구 테헤란로 123",
            detailAddress = "강남타워빌 101동 1502호",
            zipCode = "06134"
        )
    )
}

@Preview(showBackground = true)
@Composable
fun OrderDetailScreenPreview() {
    OrderDetailScreen()
}