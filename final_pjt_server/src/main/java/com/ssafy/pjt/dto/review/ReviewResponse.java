package com.ssafy.pjt.dto.review;

import com.ssafy.pjt.entity.ReviewEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewResponse {
    private Long reviewId;
    private Long userId;
    private String writer;      // 작성자 이름 (UserEntity.name)
    private int rating;         // 별점
    private String content;     // 내용
    private LocalDate createdAt; // 작성일자

    public static ReviewResponse fromEntity(ReviewEntity entity) {
        return ReviewResponse.builder()
                .reviewId(entity.getId())
                .userId(entity.getUser().getId())
                .writer(entity.getUser().getName())
                .rating(entity.getRating())
                .content(entity.getContent())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
