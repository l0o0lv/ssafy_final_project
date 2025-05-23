package com.ssafy.pjt.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.ssafy.pjt.dto.response.BookDetailResponseDto;
import com.ssafy.pjt.dto.response.BookResponseDto;
import com.ssafy.pjt.enums.BookCategory;
import com.ssafy.pjt.enums.BookSort;
import com.ssafy.pjt.service.BookService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Book", description = "")
@RestController
@RequestMapping("/book")
public class BookController {

    private final BookService bookService;

    @Autowired
    public BookController(BookService bookService) {
        this.bookService = bookService;
    }
    //책 CR

    @GetMapping("/search/{query}")
    public ResponseEntity<String> searchAndSave(@PathVariable String query) throws JsonProcessingException {
        bookService.searchAndSave(query);
        return ResponseEntity.ok("도서 저장 완료");
    }
    @GetMapping("/{category}/{sort}")
    public ResponseEntity<List<BookResponseDto>> readAllBooksByCategoryAndSort(
            @PathVariable("category") BookCategory category,
            @PathVariable("sort") BookSort sort) {
        return ResponseEntity.ok(bookService.readAllBooksByCategoryAndSort(category, sort));
    }
    @GetMapping("/{bookId}")
    public ResponseEntity<BookDetailResponseDto> readBookById(@PathVariable("bookId") Long bookId) {
        return ResponseEntity.ok(bookService.readBookById(bookId));
    }

}
