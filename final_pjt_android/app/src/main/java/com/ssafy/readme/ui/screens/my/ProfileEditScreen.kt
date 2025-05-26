package com.ssafy.readme.ui.screens.my

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.ssafy.readme.ui.theme.MainColor
import com.ssafy.readme.viewmodel.ProfileEditViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileEditScreen(
    onBackClick: () -> Unit = {},
    onEditSuccess: () -> Unit = {},
    profileEditViewModel: ProfileEditViewModel = viewModel()
) {
    val uiState by profileEditViewModel.uiState.collectAsState()

    // 성공 메시지 자동 사라짐 및 네비게이션
    LaunchedEffect(uiState.successMessage) {
        if (uiState.successMessage != null) {
            delay(1500) // 1.5초 후
            profileEditViewModel.clearMessage()
        }
    }

    // 별도의 LaunchedEffect로 네비게이션 처리
    LaunchedEffect(uiState.successMessage) {
        if (uiState.successMessage != null) {
            delay(1500) // 메시지를 보여준 후
            onEditSuccess() // 메인 스레드에서 네비게이션 실행
        }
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
                    text = "프로필 수정",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // 성공 메시지 표시
            if (uiState.successMessage != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E8)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = uiState.successMessage!!,
                        fontSize = 14.sp,
                        color = Color(0xFF2E7D32),
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            // 안내 텍스트
            Text(
                text = "수정할 정보를 입력해주세요.",
                fontSize = 16.sp,
                color = Color.Gray,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // 이름 입력
            Column {
                Text(
                    text = "이름",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                OutlinedTextField(
                    value = uiState.name,
                    onValueChange = profileEditViewModel::updateName,
                    enabled = !uiState.isLoading,
                    placeholder = {
                        Text(
                            text = "이름을 입력하세요",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MainColor,
                        unfocusedBorderColor = Color.Gray.copy(alpha = 0.5f),
                        disabledBorderColor = Color.Gray.copy(alpha = 0.3f)
                    ),
                    singleLine = true
                )
            }

            // 비밀번호 입력
//            Column {
//                Text(
//                    text = "새 비밀번호",
//                    fontSize = 14.sp,
//                    fontWeight = FontWeight.Medium,
//                    color = Color.Black,
//                    modifier = Modifier.padding(bottom = 8.dp)
//                )
//
//                OutlinedTextField(
//                    value = uiState.password,
//                    onValueChange = profileEditViewModel::updatePassword,
//                    enabled = !uiState.isLoading,
//                    placeholder = {
//                        Text(
//                            text = "새 비밀번호를 입력하세요",
//                            fontSize = 14.sp,
//                            color = Color.Gray
//                        )
//                    },
//                    modifier = Modifier.fillMaxWidth(),
//                    shape = RoundedCornerShape(8.dp),
//                    colors = OutlinedTextFieldDefaults.colors(
//                        focusedBorderColor = MainColor,
//                        unfocusedBorderColor = Color.Gray.copy(alpha = 0.5f),
//                        disabledBorderColor = Color.Gray.copy(alpha = 0.3f)
//                    ),
//                    visualTransformation = if (uiState.isPasswordVisible) {
//                        VisualTransformation.None
//                    } else {
//                        PasswordVisualTransformation()
//                    },
//                    trailingIcon = {
//                        IconButton(
//                            onClick = profileEditViewModel::togglePasswordVisibility,
//                            enabled = !uiState.isLoading
//                        ) {
//                            Icon(
//                                imageVector = if (uiState.isPasswordVisible) {
//                                    Icons.Default.VisibilityOff
//                                } else {
//                                    Icons.Default.Visibility
//                                },
//                                contentDescription = if (uiState.isPasswordVisible) {
//                                    "비밀번호 숨기기"
//                                } else {
//                                    "비밀번호 보기"
//                                },
//                                tint = Color.Gray
//                            )
//                        }
//                    },
//                    singleLine = true
//                )
//
//                Text(
//                    text = "비밀번호를 변경하지 않으려면 비워두세요",
//                    fontSize = 12.sp,
//                    color = Color.Gray,
//                    modifier = Modifier.padding(top = 4.dp)
//                )
//            }

            // 주소 입력
            Column {
                Text(
                    text = "주소",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                OutlinedTextField(
                    value = uiState.address,
                    onValueChange = profileEditViewModel::updateAddress,
                    enabled = !uiState.isLoading,
                    placeholder = {
                        Text(
                            text = "주소를 입력하세요",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MainColor,
                        unfocusedBorderColor = Color.Gray.copy(alpha = 0.5f),
                        disabledBorderColor = Color.Gray.copy(alpha = 0.3f)
                    ),
                    singleLine = true
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // 수정 완료 버튼
            Button(
                onClick = profileEditViewModel::updateProfile,
                enabled = !uiState.isLoading && uiState.name.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MainColor,
                    disabledContainerColor = Color.Gray.copy(alpha = 0.3f)
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text(
                        text = "수정 완료",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White
                    )
                }
            }
        }
    }

    // 에러 메시지 다이얼로그
    if (uiState.errorMessage != null) {
        AlertDialog(
            onDismissRequest = { profileEditViewModel.clearMessage() },
            title = {
                Text(
                    text = "오류",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = uiState.errorMessage!!,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { profileEditViewModel.clearMessage() }) {
                    Text(
                        text = "확인",
                        color = MainColor
                    )
                }
            },
            shape = RoundedCornerShape(12.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileEditScreenPreview() {
    ProfileEditScreen()
}