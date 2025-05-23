package com.ssafy.pjt.dto;

import com.ssafy.pjt.entity.BookEntity;
import com.ssafy.pjt.entity.BookLikeEntity;
import com.ssafy.pjt.entity.UserEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookLikeDto {
    private Long id;
    private Long userId;
    private Long bookId;

    public static BookLikeEntity toEntity(BookLikeDto dto,
                                          UserEntity user,
                                          BookEntity book) {
        return BookLikeEntity.builder()
                .id(dto.getId())
                .user(user)
                .book(book)
                .build();
    }

    public static BookLikeDto toDto(BookLikeEntity entity) {
        return BookLikeDto.builder()
                .id(entity.getId())
                .userId(entity.getUser().getId())
                .bookId(entity.getBook().getId())
                .build();
    }
}
