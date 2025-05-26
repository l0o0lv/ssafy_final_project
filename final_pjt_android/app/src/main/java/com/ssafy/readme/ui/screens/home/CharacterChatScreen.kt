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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ssafy.readme.R
import com.ssafy.readme.ui.theme.MainColor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class ChatMessage(
    val id: Int,
    val message: String,
    val isFromUser: Boolean,
    val timestamp: String = ""
)

data class ChatCharacter(
    val name: String,
    val description: String,
    val avatarRes: Int? = null,
    val backgroundColor: Color = Color.Gray
)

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
                    .background(
                        character.backgroundColor,
                        CircleShape
                    ),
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

            // 캐릭터 정보와 소개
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

                // 캐릭터 소개 메시지
                Box(modifier = Modifier.background(Color.Gray.copy(alpha = 0.05f))) {
                    Text(
                        text = getCharacterIntroMessage(character.name),
                        fontSize = 14.sp,
                        lineHeight = 18.sp,
                        color = Color.Black.copy(alpha = 0.8f)
                    )
                }

            }
        }
    }
}

@Composable
fun CharacterChatScreen(
    characterName: String = "해리 포터",
    onBackClick: () -> Unit = {}
) {
    val character = getChatCharacter(characterName)
    var messageText by remember { mutableStateOf("") }
    var messages by remember { mutableStateOf(getSampleMessages()) }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    // 새 메시지가 추가될 때 자동 스크롤
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            coroutineScope.launch {
                listState.animateScrollToItem(messages.size - 1)
            }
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
            items(messages) { message ->
                ChatMessageItem(
                    message = message,
                    character = character
                )
            }
        }

        // 메시지 입력 영역
        ChatInputArea(
            messageText = messageText,
            onMessageTextChange = { messageText = it },
            onSendMessage = {
                if (messageText.isNotBlank()) {
                    // 사용자 메시지 추가
                    val userMessage = ChatMessage(
                        id = messages.size + 1,
                        message = messageText,
                        isFromUser = true
                    )
                    messages = messages + userMessage

                    val userInput = messageText
                    messageText = ""

                    // 캐릭터 응답 시뮬레이션 (실제로는 API 호출)
                    coroutineScope.launch {
                        delay(1000) // 응답 지연 시뮬레이션
                        val characterResponse = generateCharacterResponse(userInput, character.name)
                        val responseMessage = ChatMessage(
                            id = messages.size + 1,
                            message = characterResponse,
                            isFromUser = false
                        )
                        messages = messages + responseMessage
                    }
                }
            }
        )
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
                    .background(
                        character.backgroundColor,
                        CircleShape
                    ),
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
                    .background(
                        character.backgroundColor,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if(character.avatarRes != null) {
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
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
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
                    .background(
                        Color.Gray.copy(alpha = 0.3f),
                        CircleShape
                    ),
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
    onSendMessage: () -> Unit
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
                maxLines = 4
            )

            Spacer(modifier = Modifier.width(8.dp))

            // 전송 버튼
            IconButton(
                onClick = onSendMessage,
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = if (messageText.isNotBlank()) MainColor else Color.Gray.copy(alpha = 0.3f),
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

// 샘플 데이터 및 유틸리티 함수
private fun getCharacterIntroMessage(characterName: String): String {
    return when (characterName) {
        "해리 포터" -> "\"안녕하세요! 저는 호그와트 마법학교의 해리 포터입니다. 오늘 하루 동안 여러분과 대화를 나누게 되어 기쁩니다. 마법 세계에 대한 궁금한 점들이 있으시다면 언제든 물어보세요!\""
        "헤르미온느 그레인저" -> "\"안녕하세요! 저는 헤르미온느 그레인저예요. 책과 마법에 대한 모든 것을 알고 있답니다. 궁금한 게 있으시면 무엇이든 물어보세요!\""
        "론 위즐리" -> "\"안녕! 저는 론 위즐리야. 좀 긴장되지만... 재미있게 대화해보자고!\""
        else -> "\"안녕하세요! 만나서 반갑습니다. 오늘 하루 즐거운 대화를 나누어요!\""
    }
}

private fun getChatCharacter(name: String): ChatCharacter {
    return when (name) {
        "해리 포터" -> ChatCharacter(
            name = "해리 포터",
            description = "선택받은 자, 볼드모트에 맞서는 마지막 희망",
            backgroundColor = Color(0xFF8B5CF6),
            avatarRes = R.drawable.harry_potter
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

private fun getSampleMessages(): List<ChatMessage> {
    return listOf(
        ChatMessage(
            id = 1,
            message = "안녕하세요! 오늘 하루 동안 저와 대화를 나누보세요.",
            isFromUser = false
        ),
        )
}

private fun generateCharacterResponse(userInput: String, characterName: String): String {
    return when (characterName) {
        "해리 포터" -> when {
            userInput.contains("안녕") || userInput.contains("hello") ->
                "안녕하세요! 만나서 반가워요. 호그와트에서의 모험담을 들려드릴까요?"

            userInput.contains("마법") ->
                "마법에 대해 궁금하신가요? 저는 아직 배우는 중이지만, 경험한 것들을 나눠드릴게요!"

            userInput.contains("학교") ->
                "호그와트는 정말 멋진 학교예요. 움직이는 계단과 말하는 그림들이 있답니다!"

            userInput.contains("볼드모트") ->
                "그 이름을 말하는 것조차 무서워하지 마세요. 우리는 함께 어둠에 맞설 수 있어요."

            else ->
                "흥미로운 이야기네요! 저도 그런 경험들을 많이 했어요."
        }

        "헤르미온느 그레인저" -> when {
            userInput.contains("안녕") || userInput.contains("hello") ->
                "안녕하세요! 오늘은 어떤 지식을 나눠볼까요?"

            userInput.contains("마법") ->
                "마법이론에 대해 말씀드리자면... 정말 많은 것들이 있어요! 어떤 부분이 궁금하신가요?"

            userInput.contains("책") ->
                "책은 제가 가장 좋아하는 것 중 하나예요! 『호그와트, 어 히스토리』는 정말 흥미로운 책이에요."

            userInput.contains("공부") ->
                "공부는 정말 중요해요! 미리 예습하고 복습하는 것이 핵심이랍니다."

            else ->
                "그것에 대해서는 도서관에서 더 자세한 자료를 찾아봐야겠어요!"
        }

        "론 위즐리" -> when {
            userInput.contains("안녕") || userInput.contains("hello") ->
                "어... 안녕! 좀 어색하지만 잘 부탁해!"

            userInput.contains("마법") ->
                "마법은... 음, 헤르미온느만큼은 아니지만 나름 할 줄 안다고!"

            userInput.contains("체스") ->
                "마법사 체스라면 자신 있어! 한 게임 해볼래?"

            userInput.contains("가족") ->
                "우리 가족은 좀 특별해... 다들 빨간 머리거든!"

            else ->
                "그래? 그것도 재미있겠네!"
        }

        else -> "흥미로운 이야기네요! 더 자세히 들려주세요."
    }
}

@Preview(showBackground = true)
@Composable
fun CharacterChatScreenPreview() {
    CharacterChatScreen()
}