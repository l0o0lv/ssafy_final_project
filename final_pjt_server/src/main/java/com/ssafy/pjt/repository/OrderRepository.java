package com.ssafy.pjt.repository;

import com.ssafy.pjt.entity.OrderEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<OrderEntity, Long> {
    List<OrderEntity> findTop5ByUserIdOrderByIdDesc(Long userId);

    @Query("SELECT o FROM OrderEntity o " +
            "WHERE o.user.id = :userId " +
            "ORDER BY o.id DESC")
    List<OrderEntity> findRecentOrdersWithDetails(@Param("userId") Long userId, Pageable pageable);

}
