package com.ssafy.readme.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ssafy.readme.ui.theme.MainColor
import com.ssafy.readme.viewmodel.ApiCategory

@Composable
fun FcmSubscriptionDialog(
    category: ApiCategory,
    isSubscribed: Boolean,
    isLoading: Boolean,
    onSubscribe: () -> Unit,
    onUnsubscribe: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = if (isSubscribed) Icons.Default.NotificationsOff else Icons.Default.Notifications,
                contentDescription = null,
                tint = if (isSubscribed) Color.Red else MainColor,
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = if (isSubscribed) "알림 구독 해제" else "알림 구독",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "${category.displayName} 카테고리",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = MainColor
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (isSubscribed) {
                        "현재 이 카테고리의 새로운 도서 알림을 받고 있습니다.\n" +
                                "알림 구독을 해제하시겠습니까?"
                    } else {
                        "이 카테고리에 새로운 도서가 등록되면\n" +
                                "알림을 받으시겠습니까?"
                    },
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp,
                    color = Color.Gray
                )

                if (isLoading) {
                    Spacer(modifier = Modifier.height(16.dp))
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp,
                        color = MainColor
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = if (isSubscribed) onUnsubscribe else onSubscribe,
                enabled = !isLoading
            ) {
                Text(
                    text = if (isSubscribed) "구독 해제" else "구독하기",
                    color = if (isSubscribed) Color.Red else MainColor,
                    fontWeight = FontWeight.Medium
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isLoading
            ) {
                Text(
                    text = "취소",
                    color = Color.Gray
                )
            }
        }
    )
}

// 구독 확인 다이얼로그 (추가 확인이 필요한 경우)
@Composable
fun FcmSubscriptionConfirmDialog(
    category: ApiCategory,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.Notifications,
                contentDescription = null,
                tint = MainColor,
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = "알림 권한 필요",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                Text(
                    text = "${category.displayName} 카테고리 알림을 받으려면\n알림 권한이 필요합니다.",
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "설정에서 알림 권한을 허용해주세요.",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = "설정으로 이동",
                    color = MainColor,
                    fontWeight = FontWeight.Medium
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "나중에",
                    color = Color.Gray
                )
            }
        }
    )
}