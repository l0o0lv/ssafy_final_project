package com.ssafy.pjt.service.impl;

import com.ssafy.pjt.dto.BookLikeDto;
import com.ssafy.pjt.dto.response.BookLikeResponseDto;
import com.ssafy.pjt.entity.BookEntity;
import com.ssafy.pjt.entity.BookLikeEntity;
import com.ssafy.pjt.entity.UserEntity;
import com.ssafy.pjt.repository.BookLikeRepository;
import com.ssafy.pjt.repository.BookRepository;
import com.ssafy.pjt.repository.ReviewRepository;
import com.ssafy.pjt.repository.UserRepository;
import com.ssafy.pjt.service.BookLikeService;
import org.springframework.beans.factory.annotation.Autowired;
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
    public void insertBookLike(BookLikeDto bookLikeDto) {
        Long userId = bookLikeDto.getUserId();
        Long bookId = bookLikeDto.getBookId();

        if (bookLikeRepository.existsByUserIdAndBookId(userId, bookId)) {
            throw new IllegalArgumentException("이미 찜한 도서입니다.");
        }
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("사용자 없음"));
        BookEntity book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("도서 없음"));

        BookLikeEntity bookLikeEntity = BookLikeDto.toEntity(bookLikeDto, user, book);

        bookLikeRepository.save(bookLikeEntity);
    }

    @Override
    public List<BookLikeResponseDto> readBookLikeByUserId(Long userId) {
        List<BookLikeEntity> likes = bookLikeRepository.findAllByUserId(userId);

        return likes.stream()
                .map(like -> {
                    BookEntity book = like.getBook();
                    double avgRating = reviewRepository.findAverageRatingByBookId(book.getId());
                    return BookLikeResponseDto.toDto(like, book, avgRating);
                })
                .toList();
    }

    @Override
    public void deleteBookLike(Long bookLikeId) {
        bookLikeRepository.deleteById(bookLikeId);
    }

}
