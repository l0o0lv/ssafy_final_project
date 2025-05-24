package com.ssafy.pjt.controller;

import com.ssafy.pjt.dto.gpt.GptChatAsk;
import com.ssafy.pjt.dto.gpt.GptChatStartRequest;
import com.ssafy.pjt.dto.gpt.GptChatStartResponse;
import com.ssafy.pjt.service.GptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "GPT", description = "")
@RestController
@RequestMapping("/chat")
public class GptController {

    private final GptService gptService;

    @Autowired
    public GptController(GptService gptService) {
        this.gptService = gptService;
    }

    @Operation(summary = "대화 시작", description = "책, 캐릭터 담아서 요청 시 sessionId 반환.")
    @PostMapping("/start")
    public GptChatStartResponse startChat(@RequestBody GptChatStartRequest request) {
        return gptService.startChat(request);
    }

    @Operation(summary = "대화", description = "sessionId와 같이 보내야 대화를 이어갈 수 있음")
    @PostMapping("/ask")
    public GptChatStartResponse continueChat(@RequestBody GptChatAsk request) {
        return gptService.continueChat(request);
    }
}