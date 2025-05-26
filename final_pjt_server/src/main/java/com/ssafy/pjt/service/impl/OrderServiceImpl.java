package com.ssafy.pjt.service.impl;

import com.ssafy.pjt.dto.order.OrderDetailDto;
import com.ssafy.pjt.dto.user.StampDto;
import com.ssafy.pjt.dto.order.OrderRequest;
import com.ssafy.pjt.dto.order.RecentOrderDetailResponse;
import com.ssafy.pjt.dto.order.RecentOrderResponse;
import com.ssafy.pjt.entity.*;
import com.ssafy.pjt.enums.ErrorCode;
import com.ssafy.pjt.exception.CustomException;
import com.ssafy.pjt.repository.*;
import com.ssafy.pjt.service.OrderService;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderDetailRepository orderDetailRepository;
    private final UserRepository userRepository;
    private final StampRepository stampRepository;
    private final BookRepository bookRepository;
    private final ShoppingCartRepository shoppingCartRepository;

    @Autowired
    public OrderServiceImpl(OrderRepository orderRepository,
                            OrderDetailRepository orderDetailRepository,
                            UserRepository userRepository,
                            StampRepository stampRepository,
                            BookRepository bookRepository, ShoppingCartRepository shoppingCartRepository) {
        this.orderRepository = orderRepository;
        this.orderDetailRepository = orderDetailRepository;
        this.userRepository = userRepository;
        this.stampRepository = stampRepository;
        this.bookRepository = bookRepository;
        this.shoppingCartRepository = shoppingCartRepository;
    }

    @Override
    @Transactional
    public void insertOrder(OrderRequest dto) {
        UserEntity user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new CustomException(HttpStatus.BAD_REQUEST, ErrorCode.USER_NOT_FOUND));

        OrderEntity order = OrderRequest.toEntity(user);
        order = orderRepository.save(order);
        log.info("Insert OrderId: {}", order.getId());
        int totalQuantity = 0;

        for (OrderDetailDto detail : dto.getDetails()) {
            BookEntity book = bookRepository.findById(detail.getBookId())
                    .orElseThrow(() -> new CustomException(HttpStatus.BAD_REQUEST, ErrorCode.BOOK_NOT_FOUND));

            totalQuantity += detail.getQuantity();

            OrderDetailEntity orderDetail = OrderDetailDto.toEntity(detail, order, book);

            orderDetailRepository.save(orderDetail);
        }

        StampEntity stampEntity = StampDto.toEntity(user, order, totalQuantity);
        stampRepository.save(stampEntity);

        shoppingCartRepository.deleteAllByUserId(dto.getUserId());
    }

    @Override
    public List<RecentOrderResponse> readRecentOrdersByUserId(Long userId) {
//        List<OrderEntity> orders = orderRepository.findTop5ByUserIdOrderByIdDesc(userId);

        Pageable pageable = PageRequest.of(0, 5); // 첫 페이지, 크기 5
        List<OrderEntity> orders = orderRepository.findRecentOrdersWithDetails(userId, pageable);

        return orders.stream()
                .map(order -> {
                    List<OrderDetailEntity> details = orderDetailRepository.findAllByOrderId(order.getId());
                    return RecentOrderResponse.toDto(order, details);
                })
                .toList();
    }

    @Override
    public RecentOrderDetailResponse readRecentOrderDetailByOrderId(Long orderId) {
        // 1. 주문 엔티티 조회
        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> new CustomException(HttpStatus.NOT_FOUND, ErrorCode.ORDER_NOT_FOUND));

        // 2. 주문 상세 엔티티 목록 조회 (책 정보 포함)
        List<OrderDetailEntity> details = orderDetailRepository.findAllByOrderIdWithBook(orderId);

        // 3. DTO 변환
        return RecentOrderDetailResponse.toDto(order, details);
    }

    @Override
    @Transactional
    public void updateDeliveryStatus(Long orderId) {
        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> new CustomException(HttpStatus.BAD_REQUEST, ErrorCode.ORDER_NOT_FOUND));

        order.setIsDeliveredTrue();
        orderRepository.save(order);
    }

    @Override
    public void deleteOrder(Long orderId) {
        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> new CustomException(HttpStatus.BAD_REQUEST, ErrorCode.ORDER_NOT_FOUND));

        if(order.getIsDelivered()){
            throw new CustomException(HttpStatus.BAD_REQUEST, ErrorCode.ORDER_CANCEL_NOT_ALLOWED);
        }

        orderRepository.deleteById(orderId);
    }




}
