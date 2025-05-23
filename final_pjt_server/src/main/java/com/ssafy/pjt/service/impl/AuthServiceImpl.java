package com.ssafy.pjt.service.impl;

import com.ssafy.pjt.dto.UserDto;
import com.ssafy.pjt.entity.UserEntity;
import com.ssafy.pjt.repository.UserRepository;
import com.ssafy.pjt.service.AuthService;
import com.ssafy.pjt.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public AuthServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    //TODO: JWT 토큰
    @Override
    public void signUp(UserDto userDto) {
        UserEntity userEntity = UserDto.toEntity(userDto, passwordEncoder);
        userRepository.save(userEntity);
    }

    @Override
    public void login(UserDto userDto) {
        UserEntity userEntity = userRepository.findByEmail(userDto.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 이메일입니다."));

        if (!passwordEncoder.matches(userDto.getPassword(), userEntity.getPassword())) {
            throw new IllegalArgumentException("비밀번호가 일치하지 않습니다.");
        }
        // 로그인 성공 처리 (예: 토큰 발급은 이후 단계에서 추가)
    }

}
