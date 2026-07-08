package com.finpulse.category.repository;

import com.finpulse.category.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Category entity.
 */
@Repository
public interface ICategoryRepository extends JpaRepository<Category, Long> {
    boolean existsByUserIdAndCategoryName(Long userId, String categoryName);

    List<Category> findByUserId(Long userId);

    Optional<Category> findByUserIdAndCategoryId(Long userId, Long categoryId);

    void deleteByUserId(Long userId);
}
