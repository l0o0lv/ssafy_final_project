package com.ssafy.pjt.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.ssafy.pjt.dto.response.BookDetailResponseDto;
import com.ssafy.pjt.dto.response.BookResponseDto;
import com.ssafy.pjt.enums.BookCategory;
import com.ssafy.pjt.enums.BookSort;

import java.util.List;

public interface BookService {
    List<BookResponseDto> readAllBooksByCategoryAndSort(BookCategory category, BookSort sort);

    void searchAndSave(String query) throws JsonProcessingException;

    BookDetailResponseDto readBookById(Long bookId, Long userId);

    BookDetailResponseDto recommendBook(Long userId);

    List<BookResponseDto> bestSeller();
}
