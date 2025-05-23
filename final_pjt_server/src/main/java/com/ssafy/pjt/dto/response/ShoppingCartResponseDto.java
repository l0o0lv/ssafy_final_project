package com.ssafy.pjt.dto.response;

import com.ssafy.pjt.entity.BookEntity;
import com.ssafy.pjt.entity.ShoppingCartEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShoppingCartResponseDto {
    private Long bookId;
    private String title;
    private String author;
    private int quantity;
    private int unitPrice;
    private int totalPrice;

    public static ShoppingCartResponseDto toDto(BookEntity bookEntity,
                                                ShoppingCartEntity shoppingCartEntity) {
        int totalPrice = bookEntity.getSalePrice() * shoppingCartEntity.getQuantity();
        return ShoppingCartResponseDto.builder()
                .bookId(bookEntity.getId())
                .title(bookEntity.getTitle())
                .author(bookEntity.getAuthor())
                .quantity(shoppingCartEntity.getQuantity())
                .unitPrice(bookEntity.getSalePrice())
                .totalPrice(totalPrice)
                .build();
    }
}

