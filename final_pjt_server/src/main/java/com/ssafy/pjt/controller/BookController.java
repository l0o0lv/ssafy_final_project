package com.ssafy.pjt.controller;

import com.ssafy.pjt.service.BookService;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }
    //책 CRUD
}
