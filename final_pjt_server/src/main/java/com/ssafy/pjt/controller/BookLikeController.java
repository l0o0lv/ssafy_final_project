package com.ssafy.pjt.controller;

import com.ssafy.pjt.service.BookLikeService;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BookLikeController {

    private final BookLikeService bookLikeService;

    public BookLikeController(BookLikeService bookLikeService) {
        this.bookLikeService = bookLikeService;
    }
    // 도서 찜 CRD
}
