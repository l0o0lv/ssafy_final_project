package com.ssafy.pjt.service;

import com.ssafy.pjt.dto.UserDto;

public interface AuthService {
    void signUp(UserDto userDto);

    UserDto login(UserDto userDto);
}
