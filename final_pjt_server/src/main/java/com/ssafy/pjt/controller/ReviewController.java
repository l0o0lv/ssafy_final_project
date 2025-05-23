package com.ssafy.pjt.controller;

import com.ssafy.pjt.dto.ReviewDto;
import com.ssafy.pjt.dto.response.ReviewResponseDto;
import com.ssafy.pjt.service.ReviewService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Review", description = "")
@RestController
@RequestMapping("/review")
public class ReviewController {

    private final ReviewService reviewService;

    @Autowired
    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    // [CREATE] 리뷰 작성
    @PostMapping
    public ResponseEntity<Void> insertReview(@RequestBody ReviewDto reviewDto) {
        reviewService.insertReview(reviewDto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    // [READ] 특정 도서의 리뷰 목록
    @GetMapping("/{bookId}")
    public ResponseEntity<List<ReviewResponseDto>> readReviewsByBookId(@PathVariable Long bookId) {
        return ResponseEntity.ok(reviewService.readReviewsByBookId(bookId));
    }

    // [UPDATE] 리뷰 수정
    @PutMapping("/{reviewId}")
    public ResponseEntity<Void> updateReview(@PathVariable Long reviewId, @RequestBody ReviewDto reviewDto) {
        reviewService.updateReview(reviewId, reviewDto);
        return ResponseEntity.ok().build();
    }

    // [DELETE] 리뷰 삭제
    @DeleteMapping("/{reviewId}")
    public ResponseEntity<Void> deleteReview(@PathVariable Long reviewId) {
        reviewService.deleteReview(reviewId);
        return ResponseEntity.ok().build();
    }
}
