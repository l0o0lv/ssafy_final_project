package com.ssafy.pjt.service.impl;

import com.ssafy.pjt.dto.shoppingcart.QuantityUpdateRequest;
import com.ssafy.pjt.dto.shoppingcart.ShoppingCartRequest;
import com.ssafy.pjt.dto.shoppingcart.ShoppingCartResponseDto;
import com.ssafy.pjt.entity.BookEntity;
import com.ssafy.pjt.entity.ShoppingCartEntity;
import com.ssafy.pjt.entity.UserEntity;
import com.ssafy.pjt.enums.ErrorCode;
import com.ssafy.pjt.exception.CustomException;
import com.ssafy.pjt.repository.BookRepository;
import com.ssafy.pjt.repository.ShoppingCartRepsitory;
import com.ssafy.pjt.repository.UserRepository;
import com.ssafy.pjt.service.ShoppingCartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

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
    public void insertShoppingCart(ShoppingCartRequest shoppingCartRequest) {
        UserEntity user = userRepository.findById(shoppingCartRequest.getUserId())
                .orElseThrow(() -> new CustomException(HttpStatus.BAD_REQUEST, ErrorCode.USER_NOT_FOUND));
        BookEntity book = bookRepository.findById(shoppingCartRequest.getBookId())
                .orElseThrow(() -> new CustomException(HttpStatus.BAD_REQUEST, ErrorCode.BOOK_NOT_FOUND));

        Optional<ShoppingCartEntity> existing = shoppingCartRepsitory.findByUserIdAndBookId(user.getId(), book.getId());

        if (existing.isPresent()) {
            ShoppingCartEntity cart = existing.get();
            cart.handlerDuplicateInsert(shoppingCartRequest.getQuantity());
            shoppingCartRepsitory.save(cart);
        } else {
            ShoppingCartEntity entity = ShoppingCartRequest.toEntity(shoppingCartRequest, user, book);
            shoppingCartRepsitory.save(entity);
        }

    }

    @Override
    public List<ShoppingCartResponseDto> readShoppingCartByUserId(Long userId) {
        List<ShoppingCartEntity> carts = shoppingCartRepsitory.findAllByUserId(userId);

        return carts.stream()
                .map(cart -> ShoppingCartResponseDto.toDto(cart.getBook(), cart))
                .toList();
    }

    @Override
    public void updateShoppingCartById(Long cartId, QuantityUpdateRequest request) {
        ShoppingCartEntity cart = shoppingCartRepsitory.findById(cartId)
                .orElseThrow(() -> new CustomException(HttpStatus.BAD_REQUEST, ErrorCode.SHOPPING_CART_NOT_FOUND));

        cart.updateQuantity(request.getQuantity());
        shoppingCartRepsitory.save(cart);
    }

    @Override
    public void deleteShoppingCartById(Long shoppingCartId) {
        shoppingCartRepsitory.deleteById(shoppingCartId);
    }
}
