package com.ssafy.pjt.repository;

import com.ssafy.pjt.entity.StampEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StampRepository extends JpaRepository<StampEntity, Long> {
    int countByUserId(Long userId);
}
