package com.ssafy.pjt.service.impl;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.jackson2.JacksonFactory;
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
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    @Value("${google.oauth.key}")
    private String googleOauthKey;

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
    public LoginResponse googleLogin(String idToken) {
        try {

            GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(
                    new NetHttpTransport(), JacksonFactory.getDefaultInstance())
                    .setAudience(Collections.singletonList(googleOauthKey))  // 안드로이드용 client_id
                    .build();

            GoogleIdToken googleIdToken = verifier.verify(idToken);
            log.info("googleIdToken: {}", googleIdToken);
            if (googleIdToken == null) {
                throw new CustomException(HttpStatus.UNAUTHORIZED, ErrorCode.INVALID_GOOGLE_TOKEN);
            }

            GoogleIdToken.Payload payload = googleIdToken.getPayload();
            String email = payload.getEmail();
            String name = (String) payload.get("name");

            log.info("email: {}, name: {}", email, name);
            // 1. DB에 사용자 있으면 가져오고, 없으면 새로 저장
            UserEntity userEntity = userRepository.findByEmail(email)
                    .orElseGet(() -> {
                        UserEntity newUser = UserEntity.builder()
                                .email(email)
                                .name(name)
                                .build();

                        return userRepository.save(newUser); // 새로 저장한 값을 반환
                    });

            // 2. 세션에 저장 (서버 세션 기반 로그인)
//            session.setAttribute("userId", userEntity.getId());
//            session.setAttribute("userEmail", userEntity.getEmail());

            // 3. 스탬프 수 계산
            int stampQuantity = stampRepository.sumStampQuantityByUserId(userEntity.getId());

            // 4. 로그인 응답 반환
            return LoginResponse.toDto(userEntity, stampQuantity);

        } catch (Exception e) {
            throw new CustomException(HttpStatus.UNAUTHORIZED, ErrorCode.INVALID_GOOGLE_TOKEN, e.getMessage());
        }
    }

}
