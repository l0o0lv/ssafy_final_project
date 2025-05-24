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
public class BookResponseDto {
    private Long bookId;
    private String title;
    private String author;
    private double averageRating;
    private int salePrice;
    private String imgUrl;

    public static BookResponseDto toDto(BookEntity book, double avgRating) {
        return BookResponseDto.builder()
                .bookId(book.getId())
                .title(book.getTitle())
                .author(book.getAuthor())
                .salePrice(book.getSalePrice())
                .averageRating(avgRating)
                .imgUrl(book.getImage())
                .build();
    }
}
