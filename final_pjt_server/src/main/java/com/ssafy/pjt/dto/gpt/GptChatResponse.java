package com.ssafy.pjt.dto.gpt;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class GptChatResponse {
    private String sessionId;
    private String reply;
}