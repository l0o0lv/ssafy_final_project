package com.ssafy.pjt.service;

import com.ssafy.pjt.dto.UserDto;

public interface UserService {
    UserDto readUserByUserId(Long userId);

    void updateUser(Long userId, UserDto user);

    void deleteUser(Long userId);
}
