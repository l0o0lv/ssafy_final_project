package com.ssafy.pjt.controller;

import com.ssafy.pjt.dto.response.BookResponseDto;
import com.ssafy.pjt.enums.BookCategory;
import com.ssafy.pjt.enums.BookSort;
import com.ssafy.pjt.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class BookController {

    private final BookService bookService;

    @Autowired
    public BookController(BookService bookService) {
        this.bookService = bookService;
    }
    //책 CR
    @GetMapping("/books/{category}/{sort}")
    public ResponseEntity<List<BookResponseDto>> readAllBooksByCategoryAndSort(
            @PathVariable BookCategory category,
            @PathVariable BookSort sort
    ) {
        return ResponseEntity.ok(bookService.readAllBooksByCategoryAndSort(category, sort));
    }


}
