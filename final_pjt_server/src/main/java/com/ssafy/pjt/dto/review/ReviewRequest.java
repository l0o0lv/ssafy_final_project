package com.ssafy.pjt.dto.review;

import com.ssafy.pjt.entity.BookEntity;
import com.ssafy.pjt.entity.ReviewEntity;
import com.ssafy.pjt.entity.UserEntity;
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
public class ReviewRequest {
    private Long bookId;
    private Long userId;
    private String content;
    private int rating;

    public static ReviewEntity toEntity(ReviewRequest dto,
                                        UserEntity user,
                                        BookEntity book) {
        return ReviewEntity.builder()
                .user(user)
                .book(book)
                .content(dto.getContent())
                .rating(dto.getRating())
                .createdAt(LocalDate.now())
                .build();
    }
}
