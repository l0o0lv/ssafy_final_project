package com.ssafy.pjt.service.impl;

import com.ssafy.pjt.repository.ShoppingCartRepsitory;
import com.ssafy.pjt.service.ShoppingCartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ShoppingCartServiceImpl implements ShoppingCartService {

    private final ShoppingCartRepsitory shoppingCartRepsitory;

    @Autowired
    public ShoppingCartServiceImpl(ShoppingCartRepsitory shoppingCartRepsitory) {
        this.shoppingCartRepsitory = shoppingCartRepsitory;
    }
}
