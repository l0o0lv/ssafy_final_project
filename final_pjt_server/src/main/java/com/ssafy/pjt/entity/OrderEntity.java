package com.ssafy.pjt.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Getter @Builder
@Table(name = "orders")
@NoArgsConstructor @AllArgsConstructor
public class OrderEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_id")
    private Long id;
    // 한 명의 유저는 여러 개의 주문을 할 수 있음
    @ManyToOne
    @JoinColumn(name = "user_id")
    private UserEntity user;
    private LocalDateTime orderDate;
    private Boolean isDelivered;

    public void setIsDeliveredTrue(){
        this.isDelivered = true;
    }
}
