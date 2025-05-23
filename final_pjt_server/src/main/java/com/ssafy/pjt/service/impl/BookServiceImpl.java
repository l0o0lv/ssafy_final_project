package com.ssafy.pjt.service.impl;

import com.ssafy.pjt.dto.response.BookResponseDto;
import com.ssafy.pjt.entity.BookEntity;
import com.ssafy.pjt.enums.BookCategory;
import com.ssafy.pjt.enums.BookSort;
import com.ssafy.pjt.repository.BookRepository;
import com.ssafy.pjt.repository.ReviewRepository;
import com.ssafy.pjt.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final ReviewRepository reviewRepository;

    @Autowired
    public BookServiceImpl(BookRepository bookRepository,
                           ReviewRepository reviewRepository) {
        this.bookRepository = bookRepository;
        this.reviewRepository = reviewRepository;
    }

    

    @Override
    public List<BookResponseDto> readAllBooksByCategoryAndSort(BookCategory category, BookSort sort) {
        List<BookEntity> books;

        switch (sort) {
            case LATEST -> books = bookRepository.findByCategoryOrderByPublishedDateDesc(category);
            case PRICE_LOW -> books = bookRepository.findByCategoryOrderBySalePriceAsc(category);
            case PRICE_HIGH -> books = bookRepository.findByCategoryOrderBySalePriceDesc(category);
            case POPULAR -> {
                books = bookRepository.findByCategory(category);
                return books.stream()
                        .map(book -> {
                            double avg = reviewRepository.findAverageRatingByBookId(book.getId());
                            return BookResponseDto.toDto(book, avg);
                        })
                        .sorted((a, b) -> Double.compare(b.getAverageRating(), a.getAverageRating()))
                        .toList();
            }
            default -> throw new IllegalArgumentException("정렬 조건이 유효하지 않습니다.");
        }

        return books.stream()
                .map(book -> {
                    double avg = reviewRepository.findAverageRatingByBookId(book.getId());
                    return BookResponseDto.toDto(book, avg);
                })
                .toList();
    }

}
