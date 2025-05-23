package com.ssafy.pjt.controller;

import com.ssafy.pjt.service.ShoppingCartService;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ShoppingCartController {

    private final ShoppingCartService shoppingCartService;

    public ShoppingCartController(ShoppingCartService shoppingCartService) {
        this.shoppingCartService = shoppingCartService;
    }
    // 장바구니 CRUD
}