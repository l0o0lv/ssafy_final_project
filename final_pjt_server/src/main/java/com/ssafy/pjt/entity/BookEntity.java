package com.ssafy.pjt.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.LocalDate;

@Entity
public class BookEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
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
