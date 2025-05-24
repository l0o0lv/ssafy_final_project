package com.ssafy.pjt.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter @Builder
@Table(name = "shopping_cart")
@NoArgsConstructor @AllArgsConstructor
public class ShoppingCartEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "shopping_cart_id")
    private Long id;
    // 한 유저는 여러 책을 장바구니에 담을 수 있다.
    @ManyToOne
    @JoinColumn(name = "user_id")
    private UserEntity user;
    // 하나의 책은 여러 유저의 장바구니에 들어갈 수 있다.
    @ManyToOne
    @JoinColumn(name = "book_id")
    private BookEntity book;

    private int quantity;

    public void updateQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void handlerDuplicateInsert(int quantity){
        this.quantity += quantity;
    }
}
