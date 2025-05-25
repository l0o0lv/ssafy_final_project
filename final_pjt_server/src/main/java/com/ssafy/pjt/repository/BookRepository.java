package com.ssafy.pjt.repository;

import com.ssafy.pjt.entity.BookEntity;
import com.ssafy.pjt.enums.BookCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookRepository extends JpaRepository<BookEntity, Long> {
    List<BookEntity> findByCategoryOrderByPublishedDateDesc(BookCategory category);

    List<BookEntity> findByCategoryOrderBySalePriceAsc(BookCategory category);

    List<BookEntity> findByCategoryOrderBySalePriceDesc(BookCategory category);

    List<BookEntity> findByCategory(BookCategory category);

    @Query("SELECT COUNT(b) FROM BookEntity b")
    long countBooks();

    @Query("SELECT b FROM BookEntity b")
    Page<BookEntity> findWithPage(Pageable pageable);

    // 카테고리 기반 책 랜덤 추천. 구현 X
    @Query("SELECT b FROM BookEntity b WHERE b.category = :category")
    Page<BookEntity> findByCategoryWithPage(@Param("category") BookCategory category, Pageable pageable);

    @Query("SELECT b FROM BookEntity b " +
            "WHERE REPLACE(LOWER(b.title), ' ', '') LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<BookEntity> findByTitleIgnoringSpace(@Param("keyword") String keyword);

    @Query("SELECT b FROM BookEntity b " +
            "WHERE REPLACE(LOWER(b.author), ' ', '') LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<BookEntity> findByAuthorIgnoringSpace(@Param("keyword") String keyword);
}
