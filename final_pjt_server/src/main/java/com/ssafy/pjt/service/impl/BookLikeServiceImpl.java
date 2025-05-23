package com.ssafy.pjt.service.impl;

import com.ssafy.pjt.repository.BookLikeRepository;
import com.ssafy.pjt.service.BookLikeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class BookLikeServiceImpl implements BookLikeService {

    private final BookLikeRepository bookLikeRepository;

    @Autowired
    public BookLikeServiceImpl(BookLikeRepository bookLikeRepository) {
        this.bookLikeRepository = bookLikeRepository;

    }
}
