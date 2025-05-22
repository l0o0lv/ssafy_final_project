package com.ssafy.pjt.repository;

import com.ssafy.pjt.entity.BookLikeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BookLikeRepository extends JpaRepository<BookLikeEntity, Long> {
}
