package com.ssafy.pjt.controller;

import com.ssafy.pjt.dto.BookLikeDto;
import com.ssafy.pjt.dto.response.BookLikeResponseDto;
import com.ssafy.pjt.service.BookLikeService;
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

    @PostMapping("")
    public ResponseEntity<Void> insertBookLike(@RequestBody BookLikeDto bookLikeDto) {
        bookLikeService.insertBookLike(bookLikeDto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/{userId}")
    public ResponseEntity<List<BookLikeResponseDto>> readBookLikeByUserId(@PathVariable("userId") Long userId) {
        List<BookLikeResponseDto> result = bookLikeService.readBookLikeByUserId(userId);
        return ResponseEntity.ok().body(result);
    }

    @DeleteMapping("/{bookLikeId}")
    public ResponseEntity<Void> deleteBookLike(@PathVariable Long bookLikeId) {
        bookLikeService.deleteBookLike(bookLikeId);
        return ResponseEntity.ok().build();
    }
}
