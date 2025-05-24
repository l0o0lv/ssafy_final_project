package com.ssafy.pjt.dto.register;

import com.ssafy.pjt.entity.UserEntity;
import lombok.*;
import org.springframework.security.crypto.password.PasswordEncoder;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterRequest {
    private String email;
    private String password;
    private String name;
    private String phoneNum;
    private String address;

    public static UserEntity toEntity(RegisterRequest userDto, PasswordEncoder passwordEncoder) {
        return UserEntity.builder()
                .email(userDto.getEmail())
                .password(passwordEncoder.encode(userDto.getPassword()))
                .name(userDto.getName())
                .phoneNum(userDto.getPhoneNum())
                .address(userDto.getAddress())
                .build();
    }
}
