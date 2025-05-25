package com.ssafy.pjt.repository;

import com.ssafy.pjt.entity.BookLikeEntity;
import com.ssafy.pjt.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookLikeRepository extends JpaRepository<BookLikeEntity, Long> {
    List<BookLikeEntity> user(UserEntity user);

    List<BookLikeEntity> findAllByUserId(Long userId);

    boolean existsByUserIdAndBookId(Long userId, Long bookId);

    BookLikeEntity findByBookIdAndUserId(Long bookId, Long userId);
}
