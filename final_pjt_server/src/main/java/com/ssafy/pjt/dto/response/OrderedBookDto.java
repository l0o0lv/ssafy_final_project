package com.ssafy.pjt.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderedBookDto {
    private String title;
    private String author;
    private String publisher;
    private String imgUrl;

    private int quantity;
    private int unitPrice;
    private int salePrice;

    private int totalPrice;       // 정가 * 수량
    private int totalSalePrice;   // 할인가 * 수량
}
