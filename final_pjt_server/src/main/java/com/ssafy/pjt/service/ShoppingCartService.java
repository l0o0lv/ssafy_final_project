package com.ssafy.pjt.service;

import com.ssafy.pjt.dto.shoppingcart.QuantityUpdateRequest;
import com.ssafy.pjt.dto.shoppingcart.ShoppingCartRequest;
import com.ssafy.pjt.dto.shoppingcart.ShoppingCartResponseDto;

import java.util.List;

public interface ShoppingCartService {
    void insertShoppingCart(ShoppingCartRequest cartDto);

    List<ShoppingCartResponseDto> readShoppingCartByUserId(Long userId);

    void updateShoppingCartById(Long cartId, QuantityUpdateRequest request);

    void deleteShoppingCartById(Long cartId);
}
