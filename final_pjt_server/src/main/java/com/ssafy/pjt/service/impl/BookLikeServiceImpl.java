package com.ssafy.pjt.service.impl;

import com.ssafy.pjt.dto.bookLike.BookLikeRequest;
import com.ssafy.pjt.dto.bookLike.BookLikeListResponse;
import com.ssafy.pjt.entity.BookEntity;
import com.ssafy.pjt.entity.BookLikeEntity;
import com.ssafy.pjt.entity.UserEntity;
import com.ssafy.pjt.enums.ErrorCode;
import com.ssafy.pjt.exception.CustomException;
import com.ssafy.pjt.repository.BookLikeRepository;
import com.ssafy.pjt.repository.BookRepository;
import com.ssafy.pjt.repository.ReviewRepository;
import com.ssafy.pjt.repository.UserRepository;
import com.ssafy.pjt.service.BookLikeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookLikeServiceImpl implements BookLikeService {

    private final BookLikeRepository bookLikeRepository;
    private final UserRepository userRepository;
    private final ReviewRepository reviewRepository;
    private final BookRepository bookRepository;

    @Autowired
    public BookLikeServiceImpl(BookLikeRepository bookLikeRepository,
                               ReviewRepository reviewRepository,
                               UserRepository userRepository,
                               BookRepository bookRepository) {
        this.bookLikeRepository = bookLikeRepository;
        this.reviewRepository = reviewRepository;
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
    }

    @Override
    public void insertBookLike(BookLikeRequest bookLikeRequest) {
        Long userId = bookLikeRequest.getUserId();
        Long bookId = bookLikeRequest.getBookId();

        if (bookLikeRepository.existsByUserIdAndBookId(userId, bookId)) {
            throw new CustomException(HttpStatus.BAD_REQUEST, ErrorCode.ALREADY_LIKED_BOOK);
        }

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new CustomException(HttpStatus.BAD_REQUEST, ErrorCode.USER_NOT_FOUND));

        BookEntity book = bookRepository.findById(bookId)
                .orElseThrow(() -> new CustomException(HttpStatus.BAD_REQUEST, ErrorCode.BOOK_NOT_FOUND));

        BookLikeEntity bookLikeEntity = BookLikeRequest.toEntity(bookLikeRequest, user, book);
        bookLikeRepository.save(bookLikeEntity);
    }

    @Override
    public List<BookLikeListResponse> readBookLikeByUserId(Long userId) {
        List<BookLikeEntity> likes = bookLikeRepository.findAllByUserId(userId);

        return likes.stream()
                .map(like -> {
                    BookEntity book = like.getBook();
                    double avgRating = reviewRepository.findAverageRatingByBookId(book.getId());
                    return BookLikeListResponse.toDto(like, book, avgRating);
                })
                .toList();
    }

    @Override
    public void deleteBookLike(Long bookId, Long userId) {
        BookLikeEntity bookLikeEntity = bookLikeRepository.findByBookIdAndUserId(bookId, userId);
        bookLikeRepository.delete(bookLikeEntity);
    }

}
