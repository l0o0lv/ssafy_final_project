package com.ssafy.pjt.dto.response;

import com.ssafy.pjt.entity.BookEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookLikeResponseDto {
    private Long bookId;
    private String title;
    private String author;
    private int price;
    private int salePrice;
    private double averageRating;

    public static BookLikeResponseDto toDto(BookEntity book, double avgRating) {
        return BookLikeResponseDto.builder()
                .bookId(book.getId())
                .title(book.getTitle())
                .author(book.getAuthor())
                .salePrice(book.getSalePrice())
                .averageRating(avgRating)
                .build();
    }
}
