package com.ssafy.pjt.entity;

import jakarta.persistence.*;
import lombok.Getter;

import java.time.LocalDate;

@Entity
@Getter
@Table(name = "book")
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
    private String description; //상세정보
    private String index; //목차
}
