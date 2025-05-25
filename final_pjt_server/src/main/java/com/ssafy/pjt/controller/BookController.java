package com.ssafy.pjt.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.ssafy.pjt.dto.book.BookDetailResponse;
import com.ssafy.pjt.dto.book.BookResponse;
import com.ssafy.pjt.enums.BookCategory;
import com.ssafy.pjt.enums.BookSort;
import com.ssafy.pjt.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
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
    @Operation(summary = "책 저장(서버 용도)", description = "쿼리에 책 이름이나 isbn 담아 보내면 카카오 API 받아와서 DB에 저장.")
    @GetMapping("/kakao/{query}")
    public ResponseEntity<String> searchAndSave(@PathVariable String query) throws JsonProcessingException {
        bookService.searchAndSave(query);
        return ResponseEntity.ok("도서 저장 완료");
    }

    @GetMapping("/{category}/{sort}")
    @Operation(summary = "category, sort로 정렬된 목록 조회", description = "category, sort는 enum으로 선언해서 정해진 형식으로 담아야 함")
    public ResponseEntity<List<BookResponse>> readAllBooksByCategoryAndSort(
            @PathVariable("category") BookCategory category,
            @PathVariable("sort") BookSort sort) {
        return ResponseEntity.ok(bookService.readAllBooksByCategoryAndSort(category, sort));
    }

    @Operation(summary = "책 단건 조회", description = "bookId, userId로 책 단건 조회(찜 여부)")
    @GetMapping("detail/{bookId}/{userId}")
    public ResponseEntity<BookDetailResponse> readBookById(@PathVariable("bookId") Long bookId,
                                                           @PathVariable("userId") Long userId) {
        return ResponseEntity.ok(bookService.readBookById(bookId, userId));
    }

    @Operation(summary = "책, 작가 검색")
    @GetMapping("/search/{keyword}")
    public ResponseEntity<List<BookResponse>> searchBookByKeyword(@PathVariable("keyword") String keyword) {
        return ResponseEntity.ok(bookService.searchBookByKeyword(keyword));
    }

    @Operation(summary = "오늘의 추천", description = "랜덤으로 책 추천. userId 받아서 찜 여부 조회")
    @GetMapping("/recommend/{userId}")
    public ResponseEntity<BookDetailResponse> recommendBook(@PathVariable Long userId) {
        return ResponseEntity.ok(bookService.recommendBook(userId));
    }

    @Operation(summary = "베스트셀러", description = "평점 순으로 10개 반환")
    @GetMapping("/bestseller")
    public ResponseEntity<List<BookResponse>> bestSeller(){
        return ResponseEntity.ok(bookService.bestSeller());
    }
}
