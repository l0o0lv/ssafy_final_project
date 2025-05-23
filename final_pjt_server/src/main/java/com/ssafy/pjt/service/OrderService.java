package com.ssafy.pjt.service;

import com.ssafy.pjt.dto.request.OrderRequestDto;
import com.ssafy.pjt.dto.response.RecentOrderDetailResponseDto;
import com.ssafy.pjt.dto.response.RecentOrderResponseDto;

import java.util.List;

public interface OrderService {
    void updateDeliveryStatus(Long orderId);

    void deleteOrder(Long orderId);

    void insertOrder(OrderRequestDto orderRequestDto);

    List<RecentOrderResponseDto> readRecentOrdersByUserId(Long userId);

    RecentOrderDetailResponseDto readRecentOrderDetailByOrderId(Long orderId);
}
