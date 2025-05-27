package com.ssafy.readme.ui.screens.shop


import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.ssafy.readme.navigation.BottomNavItem
import com.ssafy.readme.navigation.Screen
import com.ssafy.readme.ui.theme.MainColor
import com.ssafy.readme.viewmodel.NavigationViewModel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun OrderSuccessScreen(
    navController: NavHostController,
    navigationViewModel: NavigationViewModel,
    totalAmount: Int = 0,
    orderDate: String = getCurrentDate(),
    onHomeClick: () -> Unit = {},
    onOrderHistoryClick: () -> Unit = {}
) {
    // 성공 애니메이션을 위한 상태
    var showContent by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(300) // 화면 전환 후 약간의 딜레이
        showContent = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(80.dp))

        // 성공 아이콘 (애니메이션 효과)
        if (showContent) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(MainColor.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "주문 성공",
                    tint = MainColor,
                    modifier = Modifier.size(80.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // 성공 메시지
            Text(
                text = "주문이 완료되었습니다!",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "주문해주셔서 감사합니다.\n빠른 시일 내에 배송해드리겠습니다.",
                fontSize = 16.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                lineHeight = 24.sp
            )

            Spacer(modifier = Modifier.height(40.dp))

            // 주문 정보 카드
            OrderInfoCard(
                orderDate = orderDate,
                totalAmount = totalAmount
            )

            Spacer(modifier = Modifier.weight(1f))

            // 버튼들
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
//                // 주문 내역 보기 버튼
//                Button(
//                    onClick = {
//                        onOrderHistoryClick()
//                        navigationViewModel.selectTab(BottomNavItem.My.route)
//                    },
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .height(50.dp),
//                    colors = ButtonDefaults.buttonColors(
//                        containerColor = MainColor
//                    ),
//                    shape = RoundedCornerShape(12.dp)
//                ) {
//                    Icon(
//                        imageVector = Icons.Default.Receipt,
//                        contentDescription = null,
//                        modifier = Modifier.size(20.dp)
//                    )
//                    Spacer(modifier = Modifier.width(8.dp))
//                    Text(
//                        text = "주문 내역 보기",
//                        fontSize = 16.sp,
//                        fontWeight = FontWeight.Medium,
//                        color = Color.White
//                    )
//                }

                // 홈으로 가기 버튼
                Button(
                    onClick = {
                        // 홈 탭으로 이동
                        navigationViewModel.selectTab(BottomNavItem.Home.route)
                        onHomeClick()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        contentColor = MainColor,
                        containerColor = Color.White,
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "홈으로 가기",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun OrderInfoCard(
    orderDate: String,
    totalAmount: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF8F9FA)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "주문 정보",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            // 주문일시
            OrderInfoRow(
                label = "주문일시",
                value = orderDate
            )

            // 결제금액
            OrderInfoRow(
                label = "결제금액",
                value = formatPrice(totalAmount),
                valueColor = MainColor,
                isPrice = true
            )

            HorizontalDivider(
                color = Color.Gray.copy(alpha = 0.2f),
                thickness = 1.dp
            )

            // 배송 정보
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "예상 배송일",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
                Text(
                    text = getExpectedDeliveryDate(),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black
                )
            }
        }
    }
}

@Composable
fun OrderInfoRow(
    label: String,
    value: String,
    valueColor: Color = Color.Black,
    isPrice: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            color = Color.Gray
        )
        Text(
            text = value,
            fontSize = if (isPrice) 16.sp else 14.sp,
            fontWeight = if (isPrice) FontWeight.Bold else FontWeight.Medium,
            color = valueColor
        )
    }
}

// 유틸리티 함수들
fun getCurrentDate(): String {
    val dateFormat = SimpleDateFormat("yyyy.MM.dd HH:mm", Locale.getDefault())
    return dateFormat.format(Date())
}

fun getExpectedDeliveryDate(): String {
    val calendar = Calendar.getInstance()
    calendar.add(Calendar.DAY_OF_MONTH, 2) // 2일 후
    val dateFormat = SimpleDateFormat("MM월 dd일(E)", Locale.getDefault())
    return dateFormat.format(calendar.time)
}

@SuppressLint("ViewModelConstructorInComposable")
@Preview(showBackground = true)
@Composable
fun OrderSuccessScreenPreview() {
    OrderSuccessScreen(
        navController = rememberNavController(),
        navigationViewModel = NavigationViewModel(),
        totalAmount = 45000
    )
}