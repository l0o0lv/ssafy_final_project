package com.ssafy.pjt.dto.login;

import com.ssafy.pjt.entity.UserEntity;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginResponse {
    private Long id;
    private String name;
    private int stampQuantity;

    public static LoginResponse toDto(UserEntity userEntity, int stampQuantity) {
        return LoginResponse.builder()
                .id(userEntity.getId())
                .name(userEntity.getName())
                .stampQuantity(stampQuantity)
                .build();
    }
}
