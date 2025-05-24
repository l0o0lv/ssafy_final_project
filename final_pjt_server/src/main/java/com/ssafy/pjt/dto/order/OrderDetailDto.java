package com.ssafy.pjt.dto.order;

import com.ssafy.pjt.entity.BookEntity;
import com.ssafy.pjt.entity.OrderDetailEntity;
import com.ssafy.pjt.entity.OrderEntity;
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
public class OrderDetailDto {
    private Long id;
    private Long orderId;
    private Long bookId;
    private int quantity;

    public static OrderDetailEntity toEntity(OrderDetailDto dto,
                                             OrderEntity order,
                                             BookEntity book) {
        return OrderDetailEntity.builder()
                .id(dto.getId())
                .order(order)
                .book(book)
                .quantity(dto.getQuantity())
                .build();
    }

    public static OrderDetailDto toDto(OrderDetailEntity entity) {
        return OrderDetailDto.builder()
                .id(entity.getId())
                .orderId(entity.getOrder().getId())
                .bookId(entity.getBook().getId())
                .quantity(entity.getQuantity())
                .build();
    }
}
