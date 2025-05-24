package com.ssafy.pjt.controller;

import com.ssafy.pjt.dto.shoppingcart.QuantityUpdateRequest;
import com.ssafy.pjt.dto.shoppingcart.ShoppingCartRequest;
import com.ssafy.pjt.dto.shoppingcart.ShoppingCartResponseDto;
import com.ssafy.pjt.service.ShoppingCartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "ShoppingCart", description = "")
@RestController
@RequestMapping("/cart")
public class ShoppingCartController {

    private final ShoppingCartService shoppingCartService;

    @Autowired
    public ShoppingCartController(ShoppingCartService shoppingCartService) {
        this.shoppingCartService = shoppingCartService;
    }

    // [CREATE] 장바구니 추가
    @Operation(summary = "장바구니 담기", description = "userId, bookId, quantity 담아서 보내면 됨")
    @PostMapping
    public ResponseEntity<Void> insertShoppingCart(@RequestBody ShoppingCartRequest cartDto) {
        shoppingCartService.insertShoppingCart(cartDto);
        return ResponseEntity.ok().build();
    }

    // [READ] 사용자 ID로 장바구니 목록 조회
    @Operation(summary = "사용자 userId로 장바구니 목록 조회", description = "")
    @GetMapping("/{userId}")
    public ResponseEntity<List<ShoppingCartResponseDto>> readShoppingCartByUserId(@PathVariable("userId") Long userId) {
        List<ShoppingCartResponseDto> result = shoppingCartService.readShoppingCartByUserId(userId);
        return ResponseEntity.ok(result);
    }

    // [UPDATE] 장바구니 수량 수정
    @Operation(summary = "장바구니 수량 수정", description = "+,- 누를 때 quantity만 dto에 담아서 보내면 됨")
    @PutMapping("/{cartId}")
    public ResponseEntity<Void> updateShoppingCartById(@PathVariable("cartId") Long cartId,
                                                       @RequestBody QuantityUpdateRequest request) {
        shoppingCartService.updateShoppingCartById(cartId, request);
        return ResponseEntity.ok().build();
    }

    // [DELETE] 장바구니 항목 삭제
    @Operation(summary = "장바구니 항목 삭제", description = "cartId로 항목 삭제")
    @DeleteMapping("/{cartId}")
    public ResponseEntity<Void> deleteShoppingCartById(@PathVariable("cartId") Long cartId) {
        shoppingCartService.deleteShoppingCartById(cartId);
        return ResponseEntity.ok().build();
    }
}
