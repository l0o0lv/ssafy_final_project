package com.ssafy.pjt.repository;

import com.ssafy.pjt.entity.OrderDetailEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderDetailRepository extends JpaRepository<OrderDetailEntity, Long> {
    List<OrderDetailEntity> findAllByOrderId(Long id);

    @Query("SELECT od FROM OrderDetailEntity od JOIN FETCH od.book WHERE od.order.id = :orderId")
    List<OrderDetailEntity> findAllByOrderIdWithBook(@Param("orderId") Long orderId);
}
