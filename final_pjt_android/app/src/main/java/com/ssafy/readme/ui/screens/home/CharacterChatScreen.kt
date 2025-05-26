package com.ssafy.readme.ui.screens.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ssafy.readme.R
import com.ssafy.readme.ui.theme.MainColor
import com.ssafy.readme.viewmodel.ChatMessage
import com.ssafy.readme.viewmodel.ChatViewModel
import kotlinx.coroutines.launch

data class ChatCharacter(
    val name: String,
    val description: String,
    val avatarRes: Int? = null,
    val backgroundColor: Color = Color.Gray
)

@Composable
fun CharacterChatScreen(
    characterName: String = "해리 포터",
    onBackClick: () -> Unit = {},
    chatViewModel: ChatViewModel
) {


    val uiState by chatViewModel.uiState.collectAsState()
    val character = getChatCharacter(characterName)

    var messageText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    // 채팅 초기화 (한 번만 실행)
    LaunchedEffect(characterName) {
        chatViewModel.initializeChat(characterName, "해리포터 시리즈")
    }

    // 새 메시지가 추가될 때 자동 스크롤
    LaunchedEffect(uiState.messages.size) {
        if (uiState.messages.isNotEmpty()) {
            coroutineScope.launch {
                listState.animateScrollToItem(uiState.messages.size - 1)
            }
        }
    }

    // 에러 처리
    uiState.error?.let { errorMessage ->
        LaunchedEffect(errorMessage) {
            // 에러 스낵바 표시 로직 추가 가능
            // 예: snackbarHostState.showSnackbar(errorMessage)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // 상단 툴바
        ChatTopBar(
            character = character,
            onBackClick = onBackClick
        )

        // 캐릭터 소개 섹션
        CharacterIntroSection(character = character)

        // 채팅 메시지 리스트
        LazyColumn(
            modifier = Modifier.weight(1f),
            state = listState,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(uiState.messages) { message ->
                ChatMessageItem(
                    message = message,
                    character = character
                )
            }

            // 로딩 인디케이터
            if (uiState.isLoading) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        // 캐릭터 아바타
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(character.backgroundColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            character.avatarRes?.let {
                                Image(
                                    painter = painterResource(id = it),
                                    contentDescription = character.name,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // 로딩 버블
                        Card(
                            modifier = Modifier.widthIn(max = 280.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.Gray.copy(alpha = 0.1f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = MainColor
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "답변을 준비 중...",
                                    fontSize = 14.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }
            }
        }

        // 메시지 입력 영역
        ChatInputArea(
            messageText = messageText,
            onMessageTextChange = { messageText = it },
            onSendMessage = {
                if (messageText.isNotBlank()) {
                    chatViewModel.sendMessage(messageText)
                    messageText = ""
                }
            },
            enabled = !uiState.isLoading
        )
    }
}

@Composable
fun CharacterIntroSection(character: ChatCharacter) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 캐릭터 아바타
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(character.backgroundColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (character.avatarRes != null) {
                    Image(
                        painter = painterResource(id = character.avatarRes),
                        contentDescription = character.name,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Text(
                        text = character.name.take(2),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            // 캐릭터 정보
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = character.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = character.description,
                    fontSize = 12.sp,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "AI가 생성한 ${character.name}과의 대화입니다.",
                    fontSize = 12.sp,
                    color = Color.Gray.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Composable
fun ChatTopBar(
    character: ChatCharacter,
    onBackClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(bottomStart = 0.dp, bottomEnd = 0.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "뒤로가기",
                    tint = Color.Black
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // 캐릭터 아바타
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(character.backgroundColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (character.avatarRes != null) {
                    Image(
                        painter = painterResource(id = character.avatarRes),
                        contentDescription = character.name,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Text(
                        text = character.name.take(2),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = character.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = character.description,
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
fun ChatMessageItem(
    message: ChatMessage,
    character: ChatCharacter
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isFromUser) {
            Arrangement.End
        } else {
            Arrangement.Start
        }
    ) {
        if (!message.isFromUser) {
            // 캐릭터 아바타
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(character.backgroundColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                character.avatarRes?.let {
                    Image(
                        painter = painterResource(id = it),
                        contentDescription = character.name,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))
        }

        // 메시지 버블
        Card(
            modifier = Modifier.widthIn(max = 280.dp),
            shape = RoundedCornerShape(
                topStart = if (message.isFromUser) 16.dp else 4.dp,
                topEnd = if (message.isFromUser) 4.dp else 16.dp,
                bottomStart = 16.dp,
                bottomEnd = 16.dp
            ),
            colors = CardDefaults.cardColors(
                containerColor = if (message.isFromUser) {
                    MainColor
                } else {
                    Color.Gray.copy(alpha = 0.1f)
                }
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Text(
                text = message.message,
                modifier = Modifier.padding(12.dp),
                fontSize = 14.sp,
                lineHeight = 18.sp,
                color = if (message.isFromUser) Color.White else Color.Black
            )
        }

        if (message.isFromUser) {
            Spacer(modifier = Modifier.width(8.dp))

            // 사용자 아바타
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(Color.Gray.copy(alpha = 0.3f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "나",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
fun ChatInputArea(
    messageText: String,
    onMessageTextChange: (String) -> Unit,
    onSendMessage: () -> Unit,
    enabled: Boolean = true
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            OutlinedTextField(
                value = messageText,
                onValueChange = onMessageTextChange,
                modifier = Modifier.weight(1f),
                placeholder = {
                    Text(
                        text = "메시지를 입력하세요...",
                        color = Color.Gray.copy(alpha = 0.7f)
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = Color.Gray.copy(alpha = 0.3f),
                    focusedBorderColor = MainColor
                ),
                shape = RoundedCornerShape(24.dp),
                maxLines = 4,
                enabled = enabled
            )

            Spacer(modifier = Modifier.width(8.dp))

            // 전송 버튼
            IconButton(
                onClick = onSendMessage,
                enabled = enabled && messageText.isNotBlank(),
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = if (enabled && messageText.isNotBlank())
                            MainColor
                        else
                            Color.Gray.copy(alpha = 0.3f),
                        shape = CircleShape
                    )
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "메시지 전송",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

// 유틸리티 함수들
private fun getChatCharacter(name: String): ChatCharacter {
    return when (name) {
        "해리 포터" -> ChatCharacter(
            name = "해리 포터",
            description = "선택받은 자, 볼드모트에 맞서는 마지막 희망",
            backgroundColor = Color(0xFF8B5CF6),
            avatarRes = R.drawable.harry_potter_profile
        )
        "헤르미온느 그레인저" -> ChatCharacter(
            name = "헤르미온느 그레인저",
            description = "강력한 마법사로 성장한 그리핀도르의 영웅",
            backgroundColor = Color(0xFFEC4899),
            avatarRes = R.drawable.hermione
        )
        "론 위즐리" -> ChatCharacter(
            name = "론 위즐리",
            description = "용감한 그리핀도르의 기사, 호크룩스 파괴자",
            backgroundColor = Color(0xFFF97316),
            avatarRes = R.drawable.ron_weasley
        )
        else -> ChatCharacter(
            name = name,
            description = "책 속 캐릭터",
            backgroundColor = Color(0xFF06B6D4)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun CharacterChatScreenPreview() {
    CharacterChatScreen(
        characterName = "해리 포터",
        chatViewModel = viewModel(ChatViewModel::class.java)
    )
}