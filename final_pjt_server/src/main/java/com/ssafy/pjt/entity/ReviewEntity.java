package com.ssafy.pjt.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Getter @Builder
@Table(name = "review")
@NoArgsConstructor @AllArgsConstructor
public class ReviewEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "review_id")
    private Long id;
    // 하나의 책에 여러 리뷰가 달릴 수 있다.
    @ManyToOne
    @JoinColumn(name = "book_id")
    private BookEntity book;
    // 한 명의 유저는 여러 리뷰를 작성할 수 있다.
    @ManyToOne
    @JoinColumn(name = "user_id")
    private UserEntity user;

    private String content;
    private int rating;
    private LocalDate createdAt;

    public void updateReview(String content, int rating){
        this.content = content;
        this.rating = rating;
    }
}
