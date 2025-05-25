package com.ssafy.pjt.service;

import com.ssafy.pjt.dto.bookLike.BookLikeRequest;
import com.ssafy.pjt.dto.bookLike.BookLikeListResponse;

import java.util.List;

public interface BookLikeService {
    void deleteBookLike(Long bookId, Long userId);

    List<BookLikeListResponse> readBookLikeByUserId(Long userId);

    void insertBookLike(BookLikeRequest bookLikeRequest);
}
