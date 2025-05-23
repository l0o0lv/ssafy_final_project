package com.ssafy.pjt.dto;

import com.ssafy.pjt.entity.BookEntity;
import com.ssafy.pjt.enums.BookCategory;
import lombok.*;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;

// BookDocument.java
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookDocument {
    private String title;
    private String authors;
    private String contents;
    private String publisher;
    private String datetime;
    private String isbn;
    private int price;
    private int sale_price;
    private String status;
    private String thumbnail;

    public static BookEntity toEntity(BookDocument dto, String category){
        ZonedDateTime zonedDateTime = ZonedDateTime.parse(dto.getDatetime(), DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        // LocalDate로 변환
        LocalDate localDate = zonedDateTime.toLocalDate();
        return BookEntity.builder()
                .title(dto.getTitle())
                .author(dto.getAuthors())
                .publisher(dto.getPublisher())
                .publishedDate(localDate)
                .price(dto.getPrice())
                .salePrice(dto.getSale_price())
                .description(dto.getContents())
                .category(BookCategory.valueOf(category))
                .image(dto.getThumbnail())
                .build();

    }
}
