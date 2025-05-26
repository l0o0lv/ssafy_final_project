package com.ssafy.pjt.dto.order;

import com.ssafy.pjt.entity.OrderEntity;
import com.ssafy.pjt.entity.UserEntity;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderRequest {
    private Long userId;
    private List<OrderDetailDto> details;

    public static OrderEntity toEntity(UserEntity user) {
        return OrderEntity.builder()
                .user(user)
                .orderDate(LocalDateTime.now())
                .isDelivered(false)
                .build();
    }
}
