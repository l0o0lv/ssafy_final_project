package com.ssafy.pjt.service;

import com.ssafy.pjt.dto.UserDto;

public interface UserService {
    UserDto readUserByUserId(String userId);

    void updateUser(String userId, UserDto user);

    void deleteUser(String userId);
}
