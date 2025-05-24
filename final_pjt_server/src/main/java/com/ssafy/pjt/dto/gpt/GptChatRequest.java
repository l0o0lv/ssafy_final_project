package com.ssafy.pjt.dto.gpt;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GptChatRequest {
    private String sessionId;  // 클라이언트가 관리할 고유 ID
    private String bookTitle; // 책 이름
    private String character;  // 처음 시작할 때만 사용 (예: "해리포터의 헤르미온느")
    private String message;    // 질문 내용
}