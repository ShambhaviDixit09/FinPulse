package com.finpulse.category.service;

import com.finpulse.category.dto.CreateCategoryDto;
import com.finpulse.category.dto.GetAllCategoriesByUserIdDto;
import com.finpulse.category.dto.UpdateCategoryDto;
import com.finpulse.category.entity.Category;
import com.finpulse.category.exception.CategoryNotFoundException;
import com.finpulse.category.exception.DuplicateCategoryException;
import com.finpulse.category.exception.InvalidCategoryDataException;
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
            throw new InvalidCategoryDataException("User ID is required");
        }

        if (createCategoryDto == null || createCategoryDto.getCategoryName() == null) {
            throw new InvalidCategoryDataException("Category name is required");
        }

        if (categoryRepository.existsByUserIdAndCategoryName(userId, createCategoryDto.getCategoryName())) {
            throw new DuplicateCategoryException("Category already exists for this user");
        }

        Category category = new Category();
        category.setUserId(userId);
        category.setCategoryName(createCategoryDto.getCategoryName());

        return categoryRepository.save(category);
    }

    @Override
    public List<GetAllCategoriesByUserIdDto> getAllCategoriesByUserId(Long userId) {
        if (userId == null) {
            throw new InvalidCategoryDataException("User ID is required");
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
            throw new InvalidCategoryDataException("User ID is required");
        }

        if (categoryId == null) {
            throw new InvalidCategoryDataException("Category ID is required");
        }

        Optional<Category> category = categoryRepository.findByUserIdAndCategoryId(userId, categoryId);

        if (category.isEmpty()) {
            throw new CategoryNotFoundException("Category not found for this user");
        }

        Category cat = category.get();
        return new GetAllCategoriesByUserIdDto(
                cat.getCategoryId(),
                cat.getCategoryName(),
                cat.getCreatedAt(),
                cat.getUpdatedAt()
        );
    }

    @Override
    public Category updateCategory(Long userId, Long categoryId, UpdateCategoryDto updateCategoryDto) {
        if (userId == null) {
            throw new InvalidCategoryDataException("User ID is required");
        }

        if (categoryId == null) {
            throw new InvalidCategoryDataException("Category ID is required");
        }

        if (updateCategoryDto == null || updateCategoryDto.getCategoryName() == null) {
            throw new InvalidCategoryDataException("Category name is required");
        }

        Optional<Category> category = categoryRepository.findByUserIdAndCategoryId(userId, categoryId);

        if (category.isEmpty()) {
            throw new CategoryNotFoundException("Category not found for this user");
        }

        Category existingCategory = category.get();
        String newCategoryName = updateCategoryDto.getCategoryName();

        if (!existingCategory.getCategoryName().equals(newCategoryName) &&
            categoryRepository.existsByUserIdAndCategoryName(userId, newCategoryName)) {
            throw new DuplicateCategoryException("Category with this name already exists for this user");
        }

        existingCategory.setCategoryName(newCategoryName);
        return categoryRepository.save(existingCategory);
    }

    @Override
    public void deleteCategory(Long userId, Long categoryId) {
        if (userId == null) {
            throw new InvalidCategoryDataException("User ID is required");
        }

        if (categoryId == null) {
            throw new InvalidCategoryDataException("Category ID is required");
        }

        Optional<Category> category = categoryRepository.findByUserIdAndCategoryId(userId, categoryId);

        if (category.isEmpty()) {
            throw new CategoryNotFoundException("Category not found for this user");
        }

        categoryRepository.deleteById(categoryId);
    }

    @Override
    public void deleteAllCategoriesByUserId(Long userId) {
        if (userId == null) {
            throw new InvalidCategoryDataException("User ID is required");
        }

        categoryRepository.deleteByUserId(userId);
    }
}
