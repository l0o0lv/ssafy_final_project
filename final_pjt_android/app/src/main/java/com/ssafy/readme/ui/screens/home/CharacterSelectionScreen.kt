package com.ssafy.readme.ui.screens.home

import com.ssafy.readme.R
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.ssafy.readme.navigation.Screen

@Composable
fun CharacterSelectionScreen(
    onBackClick: () -> Unit = {},
    navController: NavHostController
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(16.dp)
    ) {
        // Header with back button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.size(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "뒤로가기",
                    tint = Color.Black
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "캐릭터 선택",
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black
            )
        }

        // Title
        Text(
            text = "해리포터 시리즈",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Subtitle
        Text(
            text = "대화하고 싶은 캐릭터를 선택해주세요",
            fontSize = 14.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        // Character List
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Spacer(
                    modifier = Modifier.height(8.dp)  // Add some space at the top
                )
            }

            item {
                CharacterItem(
                    imageRes = R.drawable.harry_potter,
                    name = "해리 포터",
                    description = "선택받은 자, 볼드모트에 맞서는 마지막 희망",
                    onChatClick = {
                        navController.navigate(Screen.CharacterChatScreen.createRoute("해리 포터"))
                    }
                )
            }

            item {
                CharacterItem(
                    imageRes = R.drawable.hermione,
                    name = "헤르미온느 그레인저",
                    description = "강력한 마법사로 성장한 그리핀도르의 영웅",
                    onChatClick = {
                        navController.navigate(Screen.CharacterChatScreen.createRoute("헤르미온느 그레인저"))
                    }
                )
            }

            item {
                CharacterItem(
                    imageRes = R.drawable.ron_weasley,
                    name = "론 위즐리",
                    description = "용감한 그리핀도르의 기사, 호크룩스 파괴자",
                    onChatClick = {
                        navController.navigate(Screen.CharacterChatScreen.createRoute("론 위즐리"))
                    }
                )
            }
        }
    }
}

@Composable
fun CharacterItem(
    imageRes: Int,
    name: String,
    description: String,
    onChatClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White),
        elevation = CardDefaults.cardElevation(4.dp),
        onClick = onChatClick,
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Character Image
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = name,
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(16.dp))

            // Character Info
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = description,
                    fontSize = 14.sp,
                    color = Color.Gray,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Chat Button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onChatClick() }
                ) {
                    Text(
                        text = "대화하기",
                        fontSize = 14.sp,
                        color = Color.Blue,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.width(4.dp))

                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "대화하기",
                        tint = Color.Blue,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

// Preview
@Preview(showBackground = true)
@Composable
fun HarryPotterCharacterScreenPreview() {
    MaterialTheme {
        CharacterSelectionScreen(
            onBackClick = { /* Preview - do nothing */ },
            navController = rememberNavController()
        )
    }
}