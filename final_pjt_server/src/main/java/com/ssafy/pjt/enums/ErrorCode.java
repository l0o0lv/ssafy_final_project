package com.ssafy.pjt.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {
    // 400
    DUPLICATE_EMAIL("001_DUPLICATED_EMAIL", "이미 등록되어 있는 이메일입니다."),
    EMAIL_NOT_FOUND("002_EMAIL_NOT_FOUND", "존재하지 않는 이메일입니다."),
    INVALID_PASSWORD("003_INVALID_PASSWORD", "비밀번호가 일치하지 않습니다."),
    ALREADY_LIKED_BOOK("004_ALREADY_LIKED_BOOK", "이미 찜한 도서입니다."),
    USER_NOT_FOUND("005_USER_NOT_FOUND", "사용자가 존재하지 않습니다."),
    BOOK_NOT_FOUND("006_BOOK_NOT_FOUND", "도서가 존재하지 않습니다."),
    ORDER_NOT_FOUND("007_ORDER_NOT_FOUND", "주문이 존재하지 않습니다."),
    REVIEW_NOT_FOUND("008_REVIEW_NOT_FOUND", "리뷰가 존재하지 않습니다."),
    SHOPPING_CART_NOT_FOUND("009_SHOPPING_CART_NOT_FOUND", "장바구니에 항목이 존재하지 않습니다."),
    INVALID_REVIEW_RATING("010_INVALID_REVIEW_RATING","리뷰는 1점부터 5점까지 가능합니다."),
    ORDER_CANCEL_NOT_ALLOWED("011_ORDER_CANCEL_NOT_ALLOWED", "배송 완료된 주문은 환불만 가능합니다."),
    NOTIFICATION_DUPLICATED_CATEGORY("012_NOTIFICATION_DUPLICATED_CATEGORY", "이미 구독한 카테고리입니다"),
    INVALID_GOOGLE_TOKEN("013_INVALID_GOOGLE_TOKEN","유효하지 않은 Google ID Token 입니다.");

    private final String code;
    private final String msg;
}
