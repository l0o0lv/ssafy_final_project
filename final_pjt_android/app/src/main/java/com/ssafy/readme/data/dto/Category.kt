package com.ssafy.readme.data.dto

import androidx.compose.ui.graphics.Color

// 카테고리 데이터 클래스 (기존과 동일)
data class Category(
    val id: Int,
    val name: String,
    val iconRes: Int,
    val backgroundColor: Color,
    val bookCount: Int = 0
)