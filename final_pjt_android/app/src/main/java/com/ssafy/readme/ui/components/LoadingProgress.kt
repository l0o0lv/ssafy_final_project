package com.ssafy.readme.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.ssafy.readme.ui.theme.MainColor

@Composable
fun LoadingProgress(){
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(400.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = MainColor)
    }
}

//fun LoadingProgress() {
//    val composition by rememberLottieComposition(LottieCompositionSpec.Asset("book_opening_animation.json"))
//    val progress by animateLottieCompositionAsState(
//        composition,
//        iterations = LottieConstants.IterateForever // 무한 반복
//    )
//
//    Box(
//        modifier = Modifier
//            .fillMaxWidth()
//            .height(400.dp),
//        contentAlignment = Alignment.Center
//    ) {
//        LottieAnimation(
//            composition = composition,
//            progress = { progress }
//        )
//    }
//}