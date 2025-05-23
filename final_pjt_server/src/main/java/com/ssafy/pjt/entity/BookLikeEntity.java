package com.ssafy.pjt.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter @Builder
@Table(name = "book_like")
@NoArgsConstructor @AllArgsConstructor
public class BookLikeEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "book_like_id")
    private Long id;
    // 한 유저는 여러 책을 찜할 수 있음
    @ManyToOne
    @JoinColumn(name = "user_id")
    private UserEntity user;
    // 하나의 책은 여러 유저들에게 찜 당할 수 있음
    @ManyToOne
    @JoinColumn(name = "book_id")
    private BookEntity book;
}
