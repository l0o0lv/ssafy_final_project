package com.ssafy.pjt.repository;

import com.ssafy.pjt.entity.ShoppingCartEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShoppingCartRepsitory extends JpaRepository<ShoppingCartEntity, Long> {
}
