package com.ssafy.pjt.controller;

import com.ssafy.pjt.dto.user.UserDto;
import com.ssafy.pjt.dto.user.UserUpdateRequest;
import com.ssafy.pjt.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "User", description = "")
@RestController
@RequestMapping("/user")
public class UserController {

    // 인터페이스를 주입해야 느슨한 결합
    // 구현체를 나중에 바꿔도 코드 수정이 거의 없다
    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    // 유저 정보 조회
    @Operation(summary = "회원 조회", description = "userId로 유저 정보 조회. 마이페이지에서 사용")
    @GetMapping("/{userId}")
    public ResponseEntity<UserDto> readUserByUserId(@PathVariable Long userId) {
        //TODO: 스탬프 개수 반환 추가.
        UserDto user = userService.readUserByUserId(userId);
        return ResponseEntity.ok().body(user);
    }

    @Operation(summary = "회원 정보 수정", description = "userId와 UserDto로 비밀번호, 이름, 주소 변경")
    @PutMapping("/{userId}")
    public ResponseEntity<Void> updateUser(@PathVariable("userId") Long userId, @RequestBody UserUpdateRequest request) {
        userService.updateUser(userId, request);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "회원 탈퇴", description = "userId로 회원 탈퇴")
    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> deleteUser(@PathVariable("userId") Long userId) {
        userService.deleteUser(userId);
        return ResponseEntity.ok().build();
    }
}
