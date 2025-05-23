package com.ssafy.pjt.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter @Builder
@Table(name = "stamp")
@NoArgsConstructor @AllArgsConstructor
public class StampEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "stamp_id")
    private Long id;
    // 한 유저는 여러 스탬프 내역을 가진다
    @ManyToOne
    @JoinColumn(name = "user_id")
    private UserEntity user;
    // 한 주문에 대해 하나의 스탬프 내역만 있다.
    @OneToOne
    @JoinColumn(name = "order_id") // 외래키를 가진 쪽이 연관관계의 주인이다.
    private OrderEntity order;
    private int quantity;

}
