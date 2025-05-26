package com.ssafy.pjt.service.impl;

import com.ssafy.pjt.dto.login.LoginRequest;
import com.ssafy.pjt.dto.login.LoginResponse;
import com.ssafy.pjt.dto.register.RegisterRequest;
import com.ssafy.pjt.entity.UserEntity;
import com.ssafy.pjt.enums.ErrorCode;
import com.ssafy.pjt.exception.CustomException;
import com.ssafy.pjt.repository.StampRepository;
import com.ssafy.pjt.repository.UserRepository;
import com.ssafy.pjt.service.AuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final StampRepository stampRepository;

    @Autowired
    public AuthServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           StampRepository stampRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.stampRepository = stampRepository;
    }

    //TODO: JWT 토큰
    @Override
    public void signUp(RegisterRequest registerRequest) {
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new CustomException(HttpStatus.BAD_REQUEST, ErrorCode.DUPLICATE_EMAIL);
        }

        UserEntity userEntity = RegisterRequest.toEntity(registerRequest, passwordEncoder);
        userRepository.save(userEntity);
    }

    @Override
    public LoginResponse login(LoginRequest loginRequest) {
        UserEntity userEntity = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new CustomException(HttpStatus.BAD_REQUEST, ErrorCode.EMAIL_NOT_FOUND));

        if (!passwordEncoder.matches(loginRequest.getPassword(), userEntity.getPassword())) {
            throw new CustomException(HttpStatus.BAD_REQUEST, ErrorCode.INVALID_PASSWORD);
        }
        // 로그인 성공 처리 (예: 토큰 발급은 이후 단계에서 추가)

        int stampQuantity = stampRepository.sumStampQuantityByUserId(userEntity.getId());
        return LoginResponse.toDto(userEntity,stampQuantity);
    }

    @Override
    public LoginResponse googleLogin(String accessToken, HttpSession session) {
        return null;
    }

}
