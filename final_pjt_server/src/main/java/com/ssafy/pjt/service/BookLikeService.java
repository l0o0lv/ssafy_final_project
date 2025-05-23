package com.ssafy.pjt.service;

import com.ssafy.pjt.dto.BookLikeDto;
import com.ssafy.pjt.dto.response.BookLikeResponseDto;

import java.util.List;

public interface BookLikeService {
    void deleteBookLike(Long bookLikeId);

    List<BookLikeResponseDto> readBookLikeByUserId(Long userId);

    void insertBookLike(BookLikeDto bookLikeDto);
}
