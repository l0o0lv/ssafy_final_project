package com.ssafy.pjt.repository;

import com.ssafy.pjt.entity.BookEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookRepository extends JpaRepository<BookEntity, Long> {
}
