package com.ssafy.pjt.controller;

import com.ssafy.pjt.dto.UserDto;
import com.ssafy.pjt.service.impl.UserServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "User", description = "")
@RestController
@RequestMapping("/user")
public class UserController {

    private final UserServiceImpl userService;

    @Autowired
    public UserController(UserServiceImpl userService) {
        this.userService = userService;
    }
    // 유저 정보 조회
    @Operation(summary = "유저 조회", description = "userId로 유저 정보 조회")
    @GetMapping("{userId}")
    public ResponseEntity<UserDto> readUserByUserId(@PathVariable String userId) {
        UserDto user = userService.readUserByUserId(userId);
        return ResponseEntity.ok().body(user);
    }
}
