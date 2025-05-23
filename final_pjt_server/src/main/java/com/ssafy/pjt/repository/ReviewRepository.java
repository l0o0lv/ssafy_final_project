package com.ssafy.pjt.repository;

import com.ssafy.pjt.entity.ReviewEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<ReviewEntity, Long> {
    double findAverageRatingByBookId(Long id);

    List<ReviewEntity> findAllByBookId(Long bookId);
}
