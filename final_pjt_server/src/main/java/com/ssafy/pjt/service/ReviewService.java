package com.ssafy.pjt.service;

import com.ssafy.pjt.dto.review.ReviewRequest;
import com.ssafy.pjt.dto.review.ReviewResponse;
import com.ssafy.pjt.dto.review.ReviewUpdateRequest;

import java.util.List;

public interface ReviewService {
    void deleteReview(Long reviewId);

    void updateReview(Long reviewId, ReviewUpdateRequest request);

    List<ReviewResponse> readReviewsByBookId(Long bookId);

    void insertReview(ReviewRequest reviewRequest);
}
