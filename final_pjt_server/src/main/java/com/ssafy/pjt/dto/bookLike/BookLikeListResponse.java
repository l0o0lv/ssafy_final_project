package com.ssafy.pjt.dto.bookLike;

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
public class BookLikeListResponse {
    private Long bookLikeId;
    private Long bookId;
    private String title;
    private String author;
    private int price;
    private int salePrice;
    private double averageRating;
    private String imgUrl;

    public static BookLikeListResponse toDto(BookLikeEntity like,
                                             BookEntity book,
                                             double avgRating) {
        return BookLikeListResponse.builder()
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
