package com.ssafy.pjt.dto;

import com.ssafy.pjt.entity.OrderEntity;
import com.ssafy.pjt.entity.StampEntity;
import com.ssafy.pjt.entity.UserEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StampDto {
    private Long id;
    private Long userId;
    private Long orderId;
    private int quantity;

    public static StampEntity toEntity(StampDto stampDto,
                                       UserEntity user,
                                       OrderEntity order) {
        return StampEntity.builder()
                .id(stampDto.getId())
                .user(user)
                .order(order)
                .quantity(stampDto.getQuantity())
                .build();
    }

    public static StampDto toDto(StampEntity stampEntity) {
        return StampDto.builder()
                .id(stampEntity.getId())
                .userId(stampEntity.getUser().getId())
                .orderId(stampEntity.getOrder().getId())
                .quantity(stampEntity.getQuantity())
                .build();
    }
}
