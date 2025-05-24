package com.ssafy.pjt.service;

import com.ssafy.pjt.dto.gpt.GptChatAsk;
import com.ssafy.pjt.dto.gpt.GptChatStartRequest;
import com.ssafy.pjt.dto.gpt.GptChatStartResponse;

public interface GptService {
    GptChatStartResponse startChat(GptChatStartRequest request);
    GptChatStartResponse continueChat(GptChatAsk request);
}