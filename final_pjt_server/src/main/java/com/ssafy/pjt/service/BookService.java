package com.ssafy.pjt.service;

import com.ssafy.pjt.dto.response.BookResponseDto;
import com.ssafy.pjt.enums.BookCategory;
import com.ssafy.pjt.enums.BookSort;

import java.util.List;

public interface BookService {
    List<BookResponseDto> readAllBooksByCategoryAndSort(BookCategory category, BookSort sort);
}
