package com.ssafy.pjt.service;

import com.ssafy.pjt.enums.BookCategory;

public interface FcmService {
    boolean sendTopic(BookCategory category);
}
