package com.finpulse.category.service;

import com.finpulse.category.dto.CreateCategoryDto;
import com.finpulse.category.dto.GetAllCategoriesByUserIdDto;
import com.finpulse.category.entity.Category;
import com.finpulse.category.repository.ICategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service implementation for category operations.
 */
@Service
public class CategoryServiceImpl implements ICategoryService {

    private final ICategoryRepository categoryRepository;

    @Autowired
    public CategoryServiceImpl(ICategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public Category createCategory(Long userId, CreateCategoryDto createCategoryDto) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID is required");
        }

        if (createCategoryDto == null || createCategoryDto.getCategoryName() == null) {
            throw new IllegalArgumentException("Category name is required");
        }

        // Check if category with the same name already exists for this user
        if (categoryRepository.existsByUserIdAndCategoryName(userId, createCategoryDto.getCategoryName())) {
            throw new IllegalArgumentException("Category already exists for this user");
        }

        Category category = new Category();
        category.setUserId(userId);
        category.setCategoryName(createCategoryDto.getCategoryName());

        return categoryRepository.save(category);
    }

    @Override
    public List<GetAllCategoriesByUserIdDto> getAllCategoriesByUserId(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID is required");
        }

        List<Category> categories = categoryRepository.findByUserId(userId);

        return categories.stream()
                .map(category -> new GetAllCategoriesByUserIdDto(
                        category.getCategoryId(),
                        category.getCategoryName(),
                        category.getCreatedAt(),
                        category.getUpdatedAt()
                ))
                .collect(Collectors.toList());
    }

    @Override
    public GetAllCategoriesByUserIdDto getCategoryById(Long userId, Long categoryId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID is required");
        }

        if (categoryId == null) {
            throw new IllegalArgumentException("Category ID is required");
        }

        Optional<Category> category = categoryRepository.findByUserIdAndCategoryId(userId, categoryId);

        if (category.isEmpty()) {
            throw new IllegalArgumentException("Category not found for this user");
        }

        Category cat = category.get();
        return new GetAllCategoriesByUserIdDto(
                cat.getCategoryId(),
                cat.getCategoryName(),
                cat.getCreatedAt(),
                cat.getUpdatedAt()
        );
    }
}
