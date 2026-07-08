package com.finpulse.category.service;

import com.finpulse.category.dto.CreateCategoryDto;
import com.finpulse.category.dto.GetAllCategoriesByUserIdDto;
import com.finpulse.category.entity.Category;

import java.util.List;

/**
 * Service interface for category operations.
 */
public interface ICategoryService {
    Category createCategory(Long userId, CreateCategoryDto createCategoryDto);

    List<GetAllCategoriesByUserIdDto> getAllCategoriesByUserId(Long userId);

    GetAllCategoriesByUserIdDto getCategoryById(Long userId, Long categoryId);
}
