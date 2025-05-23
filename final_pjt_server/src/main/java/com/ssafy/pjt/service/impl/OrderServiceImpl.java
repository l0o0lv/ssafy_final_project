package com.ssafy.pjt.service.impl;

import com.ssafy.pjt.dto.OrderDetailDto;
import com.ssafy.pjt.dto.OrderDto;
import com.ssafy.pjt.dto.StampDto;
import com.ssafy.pjt.dto.request.OrderRequestDto;
import com.ssafy.pjt.dto.response.RecentOrderDetailResponseDto;
import com.ssafy.pjt.dto.response.RecentOrderResponseDto;
import com.ssafy.pjt.entity.*;
import com.ssafy.pjt.repository.*;
import com.ssafy.pjt.service.OrderService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderDetailRepository orderDetailRepository;
    private final UserRepository userRepository;
    private final StampRepository stampRepository;
    private final BookRepository bookRepository;

    @Autowired
    public OrderServiceImpl(OrderRepository orderRepository,
                            OrderDetailRepository orderDetailRepository,
                            UserRepository userRepository,
                            StampRepository stampRepository,
                            BookRepository bookRepository) {
        this.orderRepository = orderRepository;
        this.orderDetailRepository = orderDetailRepository;
        this.userRepository = userRepository;
        this.stampRepository = stampRepository;
        this.bookRepository = bookRepository;
    }

    @Override
    @Transactional
    public void insertOrder(OrderRequestDto dto) {
        UserEntity user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("유저 없음"));

        OrderEntity order = OrderDto.toEntity(user);
        order = orderRepository.save(order);

        int totalQuantity = 0;

        for (OrderDetailDto detail : dto.getDetails()) {
            BookEntity book = bookRepository.findById(detail.getBookId())
                    .orElseThrow(() -> new IllegalArgumentException("도서 없음"));

            totalQuantity += detail.getQuantity();

            OrderDetailEntity orderDetail = OrderDetailDto.toEntity(detail, order, book);

            orderDetailRepository.save(orderDetail);
        }

        StampEntity stampEntity = StampDto.toEntity(user, order, totalQuantity);
        stampRepository.save(stampEntity);
    }

    @Override
    public List<RecentOrderResponseDto> readRecentOrdersByUserId(Long userId) {
        List<OrderEntity> orders = orderRepository.findTop5ByUserIdOrderByOrderDateDesc(userId);

        return orders.stream()
                .map(order -> {
                    List<OrderDetailEntity> details = orderDetailRepository.findAllByOrderId(order.getId());
                    return RecentOrderResponseDto.toDto(order, details);
                })
                .toList();
    }

    @Override
    public RecentOrderDetailResponseDto readRecentOrderDetailByOrderId(Long orderId) {
        return null;
    }

    @Override
    @Transactional
    public void updateDeliveryStatus(Long orderId) {
        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("주문 없음"));

        order.setIsDeliveredTrue();
        orderRepository.save(order);
    }

    @Override
    public void deleteOrder(Long orderId) {
        orderRepository.deleteById(orderId);
    }




}
