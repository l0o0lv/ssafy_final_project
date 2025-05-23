package com.ssafy.pjt.repository;

import com.ssafy.pjt.entity.ReviewEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<ReviewEntity, Long> {
    @Query("SELECT COALESCE(AVG(r.rating), 0.0) FROM ReviewEntity r WHERE r.book.id = :bookId")
    double findAverageRatingByBookId(@Param("bookId") Long bookId);

    List<ReviewEntity> findAllByBookId(Long bookId);
}
