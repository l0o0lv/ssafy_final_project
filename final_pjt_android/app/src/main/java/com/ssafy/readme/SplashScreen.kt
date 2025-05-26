@file:OptIn(ExperimentalAnimationApi::class)

package com.ssafy.readme

import android.Manifest
import android.os.Build
import android.util.Log
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ssafy.readme.ui.theme.Gradient
import com.ssafy.readme.util.rememberPermissionChecker
import com.ssafy.readme.viewmodel.AuthViewModel
import kotlinx.coroutines.delay

private const val TAG = "SplashScreen"

@Composable
fun SplashScreen(
    onSplashFinished: (Boolean) -> Unit,
    authViewModel: AuthViewModel? = null
) {
    var startAnimation by remember { mutableStateOf(false) }
    var permissionsHandled by remember { mutableStateOf(false) }
    var animationFinished by remember { mutableStateOf(false) }

    // 요청할 권한들
    val permissions = remember {
        mutableListOf<String>().apply {
            add(Manifest.permission.NFC)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }.toTypedArray()
    }

    // 권한 처리
    val permissionChecker = rememberPermissionChecker(
        onPermissionGranted = {
            Log.d(TAG, "모든 권한이 허용되었습니다")
            permissionsHandled = true
        },
        onPermissionDenied = {
            Log.w(TAG, "일부 권한이 거부되었습니다")
            permissionsHandled = true
        }
    )

    // 애니메이션 값들
    val alphaAnim = animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(
            durationMillis = 1000,
            easing = FastOutSlowInEasing
        ),
        label = "alpha_animation"
    )

    val scaleAnim = animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0.3f,
        animationSpec = tween(
            durationMillis = 1000,
            easing = FastOutSlowInEasing
        ),
        label = "scale_animation"
    )

    // 권한 요청 시작
    LaunchedEffect(Unit) {
        Log.d(TAG, "권한 확인 시작")

        if (permissionChecker.hasPermissions(permissions)) {
            Log.d(TAG, "이미 모든 권한이 허용되어 있습니다")
            permissionsHandled = true
        } else {
            Log.d(TAG, "권한 요청: ${permissions.joinToString()}")
            permissionChecker.requestPermissions(permissions)
        }
    }

    // 스플래시 화면 지속 시간 및 애니메이션 시작
    LaunchedEffect(key1 = true) {
        startAnimation = true
        delay(2500) // 2.5초 애니메이션
        animationFinished = true
    }

    // 권한 처리와 애니메이션이 모두 완료되면 다음 화면으로 이동
    LaunchedEffect(permissionsHandled, animationFinished) {
        if (permissionsHandled && animationFinished) {
            Log.d(TAG, "스플래시 완료 - 다음 화면으로 이동")
            // 로그인 상태 확인
            val isLoggedIn = authViewModel?.isLoggedIn() ?: false
            onSplashFinished(isLoggedIn)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.linearGradient(
                    colors = Gradient,
                    start = Offset(0f, 0f),
                    end = Offset(1000f, 1000f)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            // 이미지 동그랗게 감싸기
            Box(
                modifier = Modifier
                    .size(150.dp)
                    .background(
                        color = Color.White,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                // 로고 이미지
                Image(
                    painter = painterResource(id = R.drawable.logo_vertical),
                    contentDescription = "ReadMe Logo",
                    modifier = Modifier
                        .size(120.dp)
                        .scale(scaleAnim.value)
                        .alpha(alphaAnim.value)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "책 좀 읽는 사람들의 선택",
                fontSize = 16.sp,
                color = Color.White.copy(alpha = 0.8f),
                modifier = Modifier
                    .alpha(alphaAnim.value)
            )

            // 권한 요청 중일 때 추가 텍스트 표시
            if (!permissionsHandled) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "앱 사용을 위한 권한을 설정하고 있습니다...",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.6f),
                    modifier = Modifier
                        .alpha(alphaAnim.value)
                )
            }
        }

        // 하단 로딩 인디케이터
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 64.dp)
        ) {
            LoadingDots(
                modifier = Modifier.alpha(alphaAnim.value)
            )
        }
    }
}

@Composable
fun LoadingDots(
    modifier: Modifier = Modifier,
    dotCount: Int = 3,
    dotSize: Float = 8f,
    dotColor: Color = Color.White,
    animationDuration: Int = 1000
) {
    val infiniteTransition = rememberInfiniteTransition(label = "infinite_transition")

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        repeat(dotCount) { index ->
            val alpha by infiniteTransition.animateFloat(
                initialValue = 0.3f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = animationDuration,
                        delayMillis = index * 200 // 각 점마다 지연시간을 다르게 설정
                    ),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "dot_alpha_$index"
            )

            Box(
                modifier = Modifier
                    .size(dotSize.dp)
                    .background(
                        color = dotColor.copy(alpha = alpha),
                        shape = CircleShape
                    )
            )
        }
    }
}

// 프리뷰용 컴포저블
@Preview(showBackground = true)
@Composable
fun SplashScreenPreview() {
    MaterialTheme {
        SplashScreen(
            onSplashFinished = { /* 프리뷰에서는 아무것도 하지 않음 */ }
        )
    }
}