package com.ssafy.pjt.dto.book;

import com.ssafy.pjt.entity.BookEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookDetailResponse {
    private Long id;
    private String title; // 도서명
    private String author; // 저자
    private String publisher; // 출판사
    private LocalDate publishedDate; // 출판일
    private int price; // 정가
    private int salePrice; // 판매가
    private String description; // 상세정보
    private double avgRating; // 평균 별점
    private boolean isLike;
    private String imgUrl;

    public static BookEntity toEntity(BookDetailResponse dto) {
        return BookEntity.builder()
                .id(dto.getId())
                .title(dto.getTitle())
                .author(dto.getAuthor())
                .publisher(dto.getPublisher())
                .publishedDate(dto.getPublishedDate())
                .price(dto.getPrice())
                .salePrice(dto.getSalePrice())
                .description(dto.getDescription())
                .build();
    }

    public static BookDetailResponse toDto(BookEntity entity, double avgRating, boolean isLike) {
        return BookDetailResponse.builder()
                .id(entity.getId())
                .title(entity.getTitle())
                .author(entity.getAuthor())
                .publisher(entity.getPublisher())
                .publishedDate(entity.getPublishedDate())
                .price(entity.getPrice())
                .salePrice(entity.getSalePrice())
                .description(entity.getDescription())
                .avgRating(avgRating)
                .isLike(isLike)
                .imgUrl(entity.getImage())
                .build();
    }
}
