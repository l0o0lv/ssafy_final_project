package com.ssafy.pjt.dto.response;

import com.ssafy.pjt.entity.BookEntity;
import com.ssafy.pjt.entity.BookLikeEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookLikeResponseDto {
    private Long bookLikeId;
    private Long bookId;
    private String title;
    private String author;
    private int price;
    private int salePrice;
    private double averageRating;
    private String imgUrl;

    public static BookLikeResponseDto toDto(BookLikeEntity like,
                                            BookEntity book,
                                            double avgRating) {
        return BookLikeResponseDto.builder()
                .bookLikeId(like.getId())
                .bookId(book.getId())
                .title(book.getTitle())
                .author(book.getAuthor())
                .price(book.getPrice())
                .salePrice(book.getSalePrice())
                .averageRating(avgRating)
                .imgUrl(book.getImage())
                .build();
    }
}
