package com.ssafy.pjt.dto.order;

import com.ssafy.pjt.entity.OrderDetailEntity;
import com.ssafy.pjt.entity.OrderEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecentOrderResponse {
    private Long orderId;
    private String orderDate;
    private String title;       // 첫 번째 책 제목
    private String summary;     // '단품' 또는 '외 N권'
    private String imgUrl;
    private boolean isDelivered;
    private int totalSalePrice;

    public static RecentOrderResponse toDto(OrderEntity order, List<OrderDetailEntity> details) {
        String title = details.get(0).getBook().getTitle();

        String formattedDate = order.getOrderDate()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        int totalQuantity = details.stream()
                .mapToInt(OrderDetailEntity::getQuantity)
                .sum();

        String summary = (totalQuantity == 1) ? "단품" : "외 " + (totalQuantity - 1) + "권";

        int totalPrice = details.stream()
                .mapToInt(d -> d.getBook().getSalePrice() * d.getQuantity())
                .sum();

        return RecentOrderResponse.builder()
                .orderId(order.getId())
                .orderDate(formattedDate)
                .title(title)
                .summary(summary)
                .imgUrl(details.get(0).getBook().getImage())
                .isDelivered(order.getIsDelivered())
                .totalSalePrice(totalPrice)
                .build();
    }
}

