package com.ssafy.pjt.service.impl;

import com.ssafy.pjt.dto.ReviewDto;
import com.ssafy.pjt.dto.response.ReviewResponseDto;
import com.ssafy.pjt.entity.BookEntity;
import com.ssafy.pjt.entity.ReviewEntity;
import com.ssafy.pjt.entity.UserEntity;
import com.ssafy.pjt.enums.ErrorCode;
import com.ssafy.pjt.exception.CustomException;
import com.ssafy.pjt.repository.BookRepository;
import com.ssafy.pjt.repository.ReviewRepository;
import com.ssafy.pjt.repository.UserRepository;
import com.ssafy.pjt.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    @Autowired
    public ReviewServiceImpl(ReviewRepository reviewRepository,
                             BookRepository bookRepository,
                             UserRepository userRepository) {
        this.reviewRepository = reviewRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
    }

    @Override
    public void insertReview(ReviewDto reviewDto) {
        BookEntity book = bookRepository.findById(reviewDto.getBookId())
                .orElseThrow(() -> new CustomException(HttpStatus.BAD_REQUEST, ErrorCode.BOOK_NOT_FOUND));
        UserEntity user = userRepository.findById(reviewDto.getUserId())
                .orElseThrow(() -> new CustomException(HttpStatus.BAD_REQUEST, ErrorCode.USER_NOT_FOUND));
        if(reviewDto.getRating() <1 || reviewDto.getRating() > 5){
            throw new CustomException(HttpStatus.BAD_REQUEST, ErrorCode.INVALID_REVIEW_RATING);
        }
        ReviewEntity entity = ReviewDto.toEntity(reviewDto, user, book);
        reviewRepository.save(entity);
    }

    @Override
    public List<ReviewResponseDto> readReviewsByBookId(Long bookId) {
        List<ReviewEntity> reviews = reviewRepository.findAllByBookId(bookId);
        return reviews.stream()
                .map(ReviewResponseDto::fromEntity)
                .toList();
    }

    @Override
    public void updateReview(Long reviewId, ReviewDto reviewDto) {
        ReviewEntity review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new CustomException(HttpStatus.BAD_REQUEST, ErrorCode.REVIEW_NOT_FOUND));

        review.updateReview(reviewDto.getContent(), reviewDto.getRating());
        reviewRepository.save(review);
    }


    @Override
    public void deleteReview(Long reviewId) {
        ReviewEntity review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new CustomException(HttpStatus.BAD_REQUEST, ErrorCode.REVIEW_NOT_FOUND));
        reviewRepository.delete(review);
    }
}

