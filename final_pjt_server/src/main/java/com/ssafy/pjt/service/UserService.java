package com.ssafy.pjt.service;

import com.ssafy.pjt.dto.user.UserDto;
import com.ssafy.pjt.dto.user.UserUpdateRequest;

public interface UserService {
    UserDto readUserByUserId(Long userId);

    void updateUser(Long userId, UserUpdateRequest request);

    void deleteUser(Long userId);
}
