package com.ssafy.pjt.dto;

import com.ssafy.pjt.entity.BookEntity;
import com.ssafy.pjt.entity.ShoppingCartEntity;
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
public class ShoppingCartDto {
    private Long id;
    private Long userId;
    private Long bookId;
    private int quantity;

    public static ShoppingCartEntity toEntity(ShoppingCartDto dto,
                                              UserEntity user,
                                              BookEntity book) {
        return ShoppingCartEntity.builder()
                .id(dto.getId())
                .user(user)
                .book(book)
                .quantity(dto.getQuantity())
                .build();
    }

    public static ShoppingCartDto toDto(ShoppingCartEntity entity) {
        return ShoppingCartDto.builder()
                .id(entity.getId())
                .userId(entity.getUser().getId())
                .bookId(entity.getBook().getId())
                .quantity(entity.getQuantity())
                .build();
    }
}
