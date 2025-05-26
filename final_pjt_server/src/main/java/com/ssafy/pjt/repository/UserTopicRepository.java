package com.ssafy.pjt.repository;

import com.ssafy.pjt.entity.UserTopicEntity;
import com.ssafy.pjt.enums.BookCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserTopicRepository extends JpaRepository<UserTopicEntity, Long> {

    boolean existsByUserIdAndCategory(Long userId, BookCategory category);

    UserTopicEntity findByUserIdAndCategory(Long userId, BookCategory category);
}
