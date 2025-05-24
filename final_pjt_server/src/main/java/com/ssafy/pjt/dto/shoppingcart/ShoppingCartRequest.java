package com.ssafy.pjt.dto.shoppingcart;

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
public class ShoppingCartRequest {
    private Long userId;
    private Long bookId;
    private int quantity;

    public static ShoppingCartEntity toEntity(ShoppingCartRequest dto,
                                              UserEntity user,
                                              BookEntity book) {
        return ShoppingCartEntity.builder()
                .user(user)
                .book(book)
                .quantity(dto.getQuantity())
                .build();
    }
}
