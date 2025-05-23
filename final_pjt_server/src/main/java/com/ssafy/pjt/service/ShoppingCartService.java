package com.ssafy.pjt.service;

import com.ssafy.pjt.dto.ShoppingCartDto;
import com.ssafy.pjt.dto.response.ShoppingCartResponseDto;

import java.util.List;

public interface ShoppingCartService {
    void insertShoppingCart(ShoppingCartDto cartDto);

    List<ShoppingCartResponseDto> readShoppingCartByUserId(Long userId);

    void updateShoppingCartById(Long cartId, ShoppingCartDto cartDto);

    void deleteShoppingCartById(Long cartId);
}
