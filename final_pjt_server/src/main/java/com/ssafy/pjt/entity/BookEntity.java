package com.ssafy.pjt.entity;

import com.ssafy.pjt.enums.BookCategory;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Getter @Builder
@Table(name = "book")
@NoArgsConstructor @AllArgsConstructor
public class BookEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "book_id")
    private Long id;

    private String title; //도서명
    private String author; //저자
    private String publisher; //출판사
    private LocalDate publishedDate; //출판일
    private int price; //정가
    private int salePrice; //판매가
    @Column(columnDefinition = "LONGTEXT")
    private String description; //상세정보
    private String image;

    @Enumerated(EnumType.STRING)
    private BookCategory category;
}
