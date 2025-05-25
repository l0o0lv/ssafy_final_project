package com.ssafy.pjt.controller;

import com.ssafy.pjt.dto.bookLike.BookLikeRequest;
import com.ssafy.pjt.dto.bookLike.BookLikeListResponse;
import com.ssafy.pjt.service.BookLikeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "BookLike", description = "")
@RestController
@RequestMapping("/booklike")
public class BookLikeController {

    private final BookLikeService bookLikeService;

    @Autowired

    public BookLikeController(BookLikeService bookLikeService) {
        this.bookLikeService = bookLikeService;
    }

    // 도서 찜 CRD
    @Operation(summary = "찜 등록", description = "userId, bookId 담아 넘겨야 함")
    @PostMapping("")
    public ResponseEntity<Void> insertBookLike(@RequestBody BookLikeRequest bookLikeRequest) {
        bookLikeService.insertBookLike(bookLikeRequest);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "userId로 찜 목록 조회", description = "")
    @GetMapping("/{userId}")
    public ResponseEntity<List<BookLikeListResponse>> readBookLikeByUserId(@PathVariable("userId") Long userId) {
        List<BookLikeListResponse> result = bookLikeService.readBookLikeByUserId(userId);
        return ResponseEntity.ok().body(result);
    }

    @Operation(summary = "bookLikeId로 찜 삭제", description = "")
    @DeleteMapping("/{bookId},{userId}")
    public ResponseEntity<Void> deleteBookLike(@PathVariable("bookId") Long bookId,
                                               @PathVariable("userId") Long userId) {
        bookLikeService.deleteBookLike(bookId, userId);
        return ResponseEntity.ok().build();
    }
}
