package com.ssafy.pjt.controller;

import com.ssafy.pjt.enums.BookCategory;
import com.ssafy.pjt.service.FcmService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

    @Operation(summary = "카테고리 구독", description = "카테고리 구독 시 UserTopic 구독한 카테고리를 엔티티에 저장한다.")
    @PostMapping("/subscribe/{userId}/{category}")
    public ResponseEntity<Void> subscribeTopic(@PathVariable("userId") Long userId, @PathVariable("category") BookCategory category) {
        fcmService.subscribeTopic(userId, category);

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "카테고리 구독 여부 반환", description = "true, false로 구독 여부 반환")
    @GetMapping("/{userId}/{category}")
    public ResponseEntity<Boolean> isSubscribed(@PathVariable("userId") Long userId, @PathVariable("category") BookCategory category) {
        boolean isSubscribed = fcmService.isSubscribe(userId, category);

        return ResponseEntity.ok(isSubscribed);
    }

    @Operation(summary = "구독 취소")
    @DeleteMapping("subscribe/{userId}/{category}")
    public ResponseEntity<Void> unsubscribe(@PathVariable("userId") Long userId, @PathVariable("category") BookCategory category) {
        fcmService.unsubscribe(userId, category);

        return ResponseEntity.ok().build();
    }
}
