package com.ssafy.pjt.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum BookCategory {
    NOVEL("소설"),
    HUMANITIES("인문학"),
    HEALTH("건강"),
    ECONOMY_MANAGEMENT("경제/경영"),
    SELF_IMPROVEMENT("자기계발"),
    HISTORY_CULTURE("역사/문화"),
    SCIENCE("과학"),
    TRAVEL("여행"),
    COMPUTER_IT("컴퓨터/IT");

    private final String korean;

    public String getKoreanName() {
        return korean;
    }
}