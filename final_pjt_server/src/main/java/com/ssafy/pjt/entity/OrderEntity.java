package com.ssafy.pjt.entity;

import jakarta.persistence.*;
import lombok.Getter;

import java.time.LocalDate;

@Entity
@Getter
@Table(name = "order")
public class OrderEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_id")
    private Long id;
    // 한 명의 유저는 여러 개의 주문을 할 수 있음
    @ManyToOne
    @JoinColumn(name = "user_id")
    private UserEntity user;
    private LocalDate orderDate;
    private Boolean isDelivered;
}
