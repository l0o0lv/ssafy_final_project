package com.ssafy.pjt.service;

import com.ssafy.pjt.dto.order.OrderRequest;
import com.ssafy.pjt.dto.order.RecentOrderDetailResponse;
import com.ssafy.pjt.dto.order.RecentOrderResponse;

import java.util.List;

public interface OrderService {
    void updateDeliveryStatus(Long orderId);

    void deleteOrder(Long orderId);

    void insertOrder(OrderRequest orderRequest);

    List<RecentOrderResponse> readRecentOrdersByUserId(Long userId);

    RecentOrderDetailResponse readRecentOrderDetailByOrderId(Long orderId);
}
