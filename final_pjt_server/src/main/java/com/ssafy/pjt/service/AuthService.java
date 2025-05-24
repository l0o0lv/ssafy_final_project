package com.ssafy.pjt.service;

import com.ssafy.pjt.dto.login.LoginRequest;
import com.ssafy.pjt.dto.login.LoginResponse;
import com.ssafy.pjt.dto.register.RegisterRequest;

public interface AuthService {
    void signUp(RegisterRequest registerRequest);

    LoginResponse login(LoginRequest loginRequest);
}
