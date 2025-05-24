package com.ssafy.pjt.controller;

import com.ssafy.pjt.dto.review.ReviewRequest;
import com.ssafy.pjt.dto.review.ReviewResponse;
import com.ssafy.pjt.dto.review.ReviewUpdateRequest;
import com.ssafy.pjt.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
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
    @Operation(summary = "리뷰 작성", description = "bookId, userId, content, rating 담아서 보내면 됨")
    @PostMapping
    public ResponseEntity<Void> insertReview(@RequestBody ReviewRequest reviewRequest) {
        reviewService.insertReview(reviewRequest);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    // [READ] 특정 도서의 리뷰 목록
    @Operation(summary = "특정 도서의 리뷰 전체 조회", description = "bookId로 전체 리뷰 조회")
    @GetMapping("/{bookId}")
    public ResponseEntity<List<ReviewResponse>> readReviewsByBookId(@PathVariable Long bookId) {
        return ResponseEntity.ok(reviewService.readReviewsByBookId(bookId));
    }

    // [UPDATE] 리뷰 수정
    @Operation(summary = "리뷰 수정", description = "reviewId로 리뷰 수정. content, rating 수정 가능")
    @PutMapping("/{reviewId}")
    public ResponseEntity<Void> updateReview(@PathVariable Long reviewId, @RequestBody ReviewUpdateRequest request) {
        reviewService.updateReview(reviewId, request);
        return ResponseEntity.ok().build();
    }

    // [DELETE] 리뷰 삭제
    @Operation(summary = "리뷰 삭제", description = "reviewId로 리뷰 삭제")
    @DeleteMapping("/{reviewId}")
    public ResponseEntity<Void> deleteReview(@PathVariable Long reviewId) {
        reviewService.deleteReview(reviewId);
        return ResponseEntity.ok().build();
    }
}
