package com.ssafy.pjt.repository;

import com.ssafy.pjt.entity.StampEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface StampRepository extends JpaRepository<StampEntity, Long> {

    @Query("SELECT COALESCE(SUM(s.quantity), 0) FROM StampEntity s WHERE s.user.id = :userId")
    int sumStampQuantityByUserId(@Param("userId") Long userId);
}
