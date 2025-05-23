package com.ssafy.pjt.controller;

import com.ssafy.pjt.service.ReviewService;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }
    // 리뷰 CRUD
}
