package com.ssafy.pjt.service;

import com.ssafy.pjt.dto.gpt.GptChatRequest;
import com.ssafy.pjt.dto.gpt.GptChatResponse;

public interface GptService {
    GptChatResponse startChat(GptChatRequest request);
    GptChatResponse continueChat(GptChatRequest request);
}