package com.ssafy.pjt.dto.gpt;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GptChatAsk {
    private String sessionId;  // 클라이언트가 관리할 고유 ID
    private String message;    // 질문 내용
}
