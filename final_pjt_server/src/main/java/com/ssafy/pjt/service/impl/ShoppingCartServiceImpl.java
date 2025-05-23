package com.ssafy.pjt.service.impl;

import com.ssafy.pjt.dto.ShoppingCartDto;
import com.ssafy.pjt.dto.response.ShoppingCartResponseDto;
import com.ssafy.pjt.entity.BookEntity;
import com.ssafy.pjt.entity.ShoppingCartEntity;
import com.ssafy.pjt.entity.UserEntity;
import com.ssafy.pjt.repository.BookRepository;
import com.ssafy.pjt.repository.ShoppingCartRepsitory;
import com.ssafy.pjt.repository.UserRepository;
import com.ssafy.pjt.service.ShoppingCartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ShoppingCartServiceImpl implements ShoppingCartService {

    private final ShoppingCartRepsitory shoppingCartRepsitory;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;

    @Autowired
    public ShoppingCartServiceImpl(ShoppingCartRepsitory shoppingCartRepsitory,
                                   UserRepository userRepository,
                                   BookRepository bookRepository) {
        this.shoppingCartRepsitory = shoppingCartRepsitory;
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
    }

    @Override
    public void insertShoppingCart(ShoppingCartDto shoppingCartDto) {
        UserEntity user = userRepository.findById(shoppingCartDto.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("사용자 없음"));
        BookEntity book = bookRepository.findById(shoppingCartDto.getBookId())
                .orElseThrow(() -> new IllegalArgumentException("도서 없음"));

        ShoppingCartEntity entity = ShoppingCartDto.toEntity(shoppingCartDto, user, book);
        shoppingCartRepsitory.save(entity);
    }

    @Override
    public List<ShoppingCartResponseDto> readShoppingCartByUserId(Long userId) {
        List<ShoppingCartEntity> carts = shoppingCartRepsitory.findAllByUserId(userId);

        return carts.stream()
                .map(cart -> ShoppingCartResponseDto.toDto(cart.getBook(), cart))
                .toList();
    }

    @Override
    public void updateShoppingCartById(Long cartId, ShoppingCartDto dto) {
        ShoppingCartEntity cart = shoppingCartRepsitory.findById(cartId)
                .orElseThrow(() -> new IllegalArgumentException("장바구니 항목 없음"));

        cart.updateQuantity(dto.getQuantity());
        shoppingCartRepsitory.save(cart);
    }

    @Override
    public void deleteShoppingCartById(Long shoppingCartId) {
        shoppingCartRepsitory.deleteById(shoppingCartId);
    }
}
