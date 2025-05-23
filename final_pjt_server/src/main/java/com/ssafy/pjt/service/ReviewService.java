package com.ssafy.pjt.service;

import com.ssafy.pjt.dto.ReviewDto;
import com.ssafy.pjt.dto.response.ReviewResponseDto;

import java.util.List;

public interface ReviewService {
    void deleteReview(Long reviewId);

    void updateReview(Long reviewId, ReviewDto reviewDto);

    List<ReviewResponseDto> readReviewsByBookId(Long bookId);

    void insertReview(ReviewDto reviewDto);
}
