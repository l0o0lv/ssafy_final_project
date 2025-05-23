package com.ssafy.pjt.repository;

import com.ssafy.pjt.entity.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<OrderEntity, Long> {
    List<OrderEntity> findTop5ByUserIdOrderByOrderDateDesc(Long userId);
}
