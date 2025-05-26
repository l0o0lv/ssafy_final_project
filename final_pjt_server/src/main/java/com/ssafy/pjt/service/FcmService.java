package com.ssafy.pjt.service;

import com.ssafy.pjt.enums.BookCategory;

public interface FcmService {
    boolean sendTopic(BookCategory category);

    void subscribeTopic(Long userId, BookCategory category);

    boolean isSubscribe(Long userId, BookCategory category);

    void unsubscribe(Long userId, BookCategory category);
}
