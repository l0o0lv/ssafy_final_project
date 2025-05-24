package com.ssafy.pjt.dto.shoppingcart;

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
    private Long cartId;
    private Long bookId;
    private String title;
    private String author;
    private String imgUrl;
    private int quantity;
    private int unitPrice;
    private int totalPrice;

    public static ShoppingCartResponseDto toDto(BookEntity bookEntity,
                                                ShoppingCartEntity shoppingCartEntity) {
        int totalPrice = bookEntity.getSalePrice() * shoppingCartEntity.getQuantity();
        return ShoppingCartResponseDto.builder()
                .cartId(shoppingCartEntity.getId())
                .bookId(bookEntity.getId())
                .title(bookEntity.getTitle())
                .author(bookEntity.getAuthor())
                .imgUrl(bookEntity.getImage())
                .quantity(shoppingCartEntity.getQuantity())
                .unitPrice(bookEntity.getSalePrice())
                .totalPrice(totalPrice)
                .build();
    }
}

