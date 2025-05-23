package com.ssafy.pjt.dto;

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
public class ReviewDto {
    private Long id;
    private Long bookId;
    private Long userId;
    private String content;
    private int rating;
    private LocalDate createdAt;

    public static ReviewEntity toEntity(ReviewDto dto,
                                        UserEntity user,
                                        BookEntity book) {
        return ReviewEntity.builder()
                .id(dto.getId())
                .user(user)
                .book(book)
                .content(dto.getContent())
                .rating(dto.getRating())
                .createdAt(dto.getCreatedAt())
                .build();
    }

    public static ReviewDto toDto(ReviewEntity entity) {
        return ReviewDto.builder()
                .id(entity.getId())
                .bookId(entity.getBook().getId())
                .userId(entity.getUser().getId())
                .content(entity.getContent())
                .rating(entity.getRating())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
