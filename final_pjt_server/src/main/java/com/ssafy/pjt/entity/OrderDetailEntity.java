package com.ssafy.pjt.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter @Builder
@Table(name = "order_detail")
@NoArgsConstructor @AllArgsConstructor
public class OrderDetailEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_detail_id")
    private Long id;
    @ManyToOne
    // 한 주문에 여러 주문 상세가 있을 수 있음.
    @JoinColumn(name = "order_id")
    private OrderEntity order;
    // 한 책은 여러 주문 상세에 존재할 수 있음.
    @ManyToOne
    @JoinColumn(name = "book_id")
    private BookEntity book;
    private int quantity;
}
