package com.ssafy.pjt.dto.bookLike;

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
public class BookLikeRequest {
    private Long userId;
    private Long bookId;

    public static BookLikeEntity toEntity(BookLikeRequest dto,
                                          UserEntity user,
                                          BookEntity book) {
        return BookLikeEntity.builder()
                .user(user)
                .book(book)
                .build();
    }

    public static BookLikeRequest toDto(BookLikeEntity entity) {
        return BookLikeRequest.builder()
                .userId(entity.getUser().getId())
                .bookId(entity.getBook().getId())
                .build();
    }
}
