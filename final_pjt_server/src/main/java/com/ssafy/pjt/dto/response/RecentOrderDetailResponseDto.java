package com.ssafy.pjt.dto.response;

import com.ssafy.pjt.entity.BookEntity;
import com.ssafy.pjt.entity.OrderDetailEntity;
import com.ssafy.pjt.entity.OrderEntity;
import com.ssafy.pjt.entity.UserEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecentOrderDetailResponseDto {
    private String orderId;
    private String orderDate;

    private String title;
    private String author;
    private String publisher;

    private int quantity;
    private int unitPrice;
    private int totalPrice;
    private int totalSalePrice;
    private int discountAmount;

    private String buyerName;
    private String buyerPhoneNum;
    private String buyerAddress;

    public static RecentOrderDetailResponseDto toDto(OrderDetailEntity orderDetailEntity) {
        BookEntity book = orderDetailEntity.getBook();
        OrderEntity order = orderDetailEntity.getOrder();
        UserEntity buyer = order.getUser();

        int quantity = orderDetailEntity.getQuantity();
        int unitPrice = book.getPrice();        // 정가
        int salePrice = book.getSalePrice();    // 할인가

        return RecentOrderDetailResponseDto.builder()
                .orderDate(order.getOrderDate().toString())
                .title(book.getTitle())
                .author(book.getAuthor())
                .publisher(book.getPublisher())
                .quantity(quantity)
                .unitPrice(unitPrice)
                .totalPrice(unitPrice * quantity)
                .totalSalePrice(salePrice * quantity)
                .discountAmount((unitPrice * quantity) - (salePrice * quantity))
                .buyerName(buyer.getName())
                .buyerPhoneNum(buyer.getPhoneNum()) // 필드에 존재한다고 가정
                .buyerAddress(buyer.getAddress())
                .build();
    }
}
