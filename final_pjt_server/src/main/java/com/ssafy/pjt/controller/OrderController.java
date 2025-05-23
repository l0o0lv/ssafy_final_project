package com.ssafy.pjt.controller;

import com.ssafy.pjt.dto.OrderDto;
import com.ssafy.pjt.dto.request.OrderRequestDto;
import com.ssafy.pjt.dto.response.RecentOrderDetailResponseDto;
import com.ssafy.pjt.dto.response.RecentOrderResponseDto;
import com.ssafy.pjt.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Order", description = "")
@RestController
@RequestMapping("/order")
public class OrderController {

    private final OrderService orderService;

    @Autowired
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // [CREATE] 주문 생성 (주문 + 상세 + 스탬프)
    @Operation(summary = "주문 생성", description = "주문할 때 userId랑 장바구니에 있는 것들 details에 리스트(bookId, quantity만)로 담아 보내면 됨.")
    @PostMapping
    public ResponseEntity<Void> insertOrder(@RequestBody OrderRequestDto orderRequestDto) {
        orderService.insertOrder(orderRequestDto);
        return ResponseEntity.ok().build();
    }

    // [READ] 유저 ID로 최근 주문 목록 조회
    @Operation(summary = "userId로 최근 주문 목록 조회", description = "")
    @GetMapping("/{userId}")
    public ResponseEntity<List<RecentOrderResponseDto>> readRecentOrdersByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(orderService.readRecentOrdersByUserId(userId));
    }

    // 주문 상세조회(단건조회)
    @Operation(summary = "orderId로 주문 상세 단건 조회", description = "")
    @GetMapping("/detail/{orderId}")
    public ResponseEntity<RecentOrderDetailResponseDto> readRecentOrderDetailByOrderId(@PathVariable Long orderId) {
        return ResponseEntity.ok(orderService.readRecentOrderDetailByOrderId(orderId));
    }

    // [UPDATE] 배송 상태 변경 - SERVER에서 사용
    @Operation(summary = "배송 상태 변경 - 서버에서 사용", description = "F로 저장되는 배송 여부를 T로 변경 가능")
    @PutMapping("/{orderId}/deliver")
    public ResponseEntity<Void> updateDeliveryStatus(@PathVariable Long orderId) {
        orderService.updateDeliveryStatus(orderId);
        return ResponseEntity.ok().build();
    }

    // [DELETE] 주문 취소 (옵션)
    @Operation(summary = "주문 취소", description = "orderId로 주문 전체 취소")
    @DeleteMapping("/{orderId}")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long orderId) {
        orderService.deleteOrder(orderId);
        return ResponseEntity.ok().build();
    }
}
