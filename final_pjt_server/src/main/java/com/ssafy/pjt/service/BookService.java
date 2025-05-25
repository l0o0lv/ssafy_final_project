package com.ssafy.pjt.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.ssafy.pjt.dto.book.BookDetailResponse;
import com.ssafy.pjt.dto.book.BookResponse;
import com.ssafy.pjt.enums.BookCategory;
import com.ssafy.pjt.enums.BookSort;

import java.util.List;

public interface BookService {
    List<BookResponse> readAllBooksByCategoryAndSort(BookCategory category, BookSort sort);

    void searchAndSave(String query) throws JsonProcessingException;

    BookDetailResponse readBookById(Long bookId, Long userId);

    BookDetailResponse recommendBook(Long userId);

    List<BookResponse> bestSeller();

    List<BookResponse> searchBookByKeyword(String keyword);
}
