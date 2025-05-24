package com.ssafy.pjt.dto.bookLike;

import com.ssafy.pjt.entity.BookEntity;
import com.ssafy.pjt.entity.BookLikeEntity;
import com.ssafy.pjt.entity.UserEntity;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookLikeResponse {
    private Long id;
    private Long userId;
    private Long bookId;

    public static BookLikeResponse toDto(BookLikeEntity bookLikeEntity) {
        return BookLikeResponse.builder()
                .id(bookLikeEntity.getId())
                .userId(bookLikeEntity.getUser().getId())
                .bookId(bookLikeEntity.getBook().getId())
                .build();
    }
}