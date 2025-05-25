package com.ssafy.pjt.controller;

import com.ssafy.pjt.enums.BookCategory;
import com.ssafy.pjt.service.FcmService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Notification")
@RestController
@RequestMapping("/fcm")
public class FcmController {

    private final FcmService fcmService;

    @Autowired
    public FcmController(FcmService fcmService) {
        this.fcmService = fcmService;
    }

    @Operation(summary = "토픽 기반 알람 전송")
    @PostMapping("/topic/{category}")
    public ResponseEntity<String> sendTopic(@PathVariable("category")BookCategory category) {
        boolean result = fcmService.sendTopic(category);

        if(result){
            return ResponseEntity.ok("알람 전송 완료");
        }

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("알람 전송 실패");
    }
}
