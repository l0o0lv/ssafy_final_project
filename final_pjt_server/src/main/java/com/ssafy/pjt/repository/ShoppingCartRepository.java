package com.ssafy.pjt.repository;

import com.ssafy.pjt.entity.ShoppingCartEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ShoppingCartRepository extends JpaRepository<ShoppingCartEntity, Long> {
    List<ShoppingCartEntity> findAllByUserId(Long userId);

    Optional<ShoppingCartEntity> findByUserIdAndBookId(Long id, Long id1);

    void deleteAllByUserId(Long userId);
}
