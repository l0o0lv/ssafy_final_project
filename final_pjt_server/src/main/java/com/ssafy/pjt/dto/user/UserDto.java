package com.ssafy.pjt.dto.user;

import com.ssafy.pjt.entity.UserEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.security.crypto.password.PasswordEncoder;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDto {
    private Long id;
    private String email;
    private String password;
    private String name;
    private String phoneNum;
    private String address;
    private int stampQuantity;

    public static UserEntity toEntity(UserDto userDto, PasswordEncoder passwordEncoder) {
        return UserEntity.builder()
                .id(userDto.getId())
                .email(userDto.getEmail())
                .password(passwordEncoder.encode(userDto.getPassword()))
                .name(userDto.getName())
                .phoneNum(userDto.getPhoneNum())
                .address(userDto.getAddress())
                .build();
    }

    public static UserDto toDto(UserEntity userEntity, int stampQuantity) {
        return UserDto.builder()
                .id(userEntity.getId())
                .email(userEntity.getEmail())
                .name(userEntity.getName())
                .phoneNum(userEntity.getPhoneNum())
                .address(userEntity.getAddress())
                .stampQuantity(stampQuantity)
                .build();
    }
}
