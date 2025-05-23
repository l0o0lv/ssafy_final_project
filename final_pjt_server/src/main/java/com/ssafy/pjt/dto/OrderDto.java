package com.ssafy.pjt.dto;

import com.ssafy.pjt.entity.OrderEntity;
import com.ssafy.pjt.entity.UserEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderDto {
    private Long id;
    private Long userId;
    private LocalDate orderDate;
    private Boolean isDelivered;

    public static OrderEntity toEntity(UserEntity user) {
        return OrderEntity.builder()
                .user(user)
                .orderDate(LocalDate.now())
                .isDelivered(false)
                .build();
    }

    public static OrderDto toDto(OrderEntity entity) {
        return OrderDto.builder()
                .id(entity.getId())
                .userId(entity.getUser().getId())
                .orderDate(entity.getOrderDate())
                .isDelivered(entity.getIsDelivered())
                .build();
    }
}
