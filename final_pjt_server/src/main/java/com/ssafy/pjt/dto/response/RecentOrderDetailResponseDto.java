package com.ssafy.pjt.dto.response;

import com.ssafy.pjt.entity.BookEntity;
import com.ssafy.pjt.entity.OrderDetailEntity;
import com.ssafy.pjt.entity.OrderEntity;
import com.ssafy.pjt.entity.UserEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecentOrderDetailResponseDto {
    private Long orderId;
    private String orderDate;

    private List<OrderedBookDto> books;

    private int totalPrice;       // 총 상품 금액 (정가 합)
    private int discountAmount;   // 할인 총액
    private int totalSalePrice;   // 실제 결제 금액

    private String buyerName;
    private String buyerPhoneNum;
    private String buyerAddress;

    public static RecentOrderDetailResponseDto toDto(OrderEntity order, List<OrderDetailEntity> details) {
        UserEntity buyer = order.getUser();

        List<OrderedBookDto> books = details.stream().map(detail -> {
            BookEntity book = detail.getBook();
            int quantity = detail.getQuantity();
            return OrderedBookDto.builder()
                    .title(book.getTitle())
                    .author(book.getAuthor())
                    .publisher(book.getPublisher())
                    .imgUrl(book.getImage())
                    .quantity(quantity)
                    .unitPrice(book.getPrice())
                    .salePrice(book.getSalePrice())
                    .totalPrice(book.getPrice() * quantity)
                    .totalSalePrice(book.getSalePrice() * quantity)
                    .build();
        }).toList();

        int totalPrice = books.stream().mapToInt(OrderedBookDto::getTotalPrice).sum();
        int totalSalePrice = books.stream().mapToInt(OrderedBookDto::getTotalSalePrice).sum();
        int discountAmount = totalPrice - totalSalePrice;

        return RecentOrderDetailResponseDto.builder()
                .orderId(order.getId())
                .orderDate(order.getOrderDate().toString())
                .books(books)
                .totalPrice(totalPrice)
                .discountAmount(discountAmount)
                .totalSalePrice(totalSalePrice)
                .buyerName(buyer.getName())
                .buyerPhoneNum(buyer.getPhoneNum())
                .buyerAddress(buyer.getAddress())
                .build();
    }
}
