package com.ssafy.pjt.controller;

import com.ssafy.pjt.dto.gpt.GptChatRequest;
import com.ssafy.pjt.dto.gpt.GptChatResponse;
import com.ssafy.pjt.service.GptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/chat")
public class GptController {

    private final GptService gptService;

    @Autowired
    public GptController(GptService gptService) {
        this.gptService = gptService;
    }


    @PostMapping("/start")
    public GptChatResponse startChat(@RequestBody GptChatRequest request) {
        return gptService.startChat(request);
    }

    @PostMapping("/ask")
    public GptChatResponse continueChat(@RequestBody GptChatRequest request) {
        return gptService.continueChat(request);
    }
}