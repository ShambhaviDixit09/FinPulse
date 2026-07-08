package com.finpulse.category.controller;

import com.finpulse.category.dto.CreateCategoryDto;
import com.finpulse.category.dto.GetAllCategoriesByUserIdDto;
import com.finpulse.category.dto.UpdateCategoryDto;
import com.finpulse.category.entity.Category;
import com.finpulse.category.service.ICategoryService;
import com.finpulse.security.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for category endpoints.
 * Exposes category creation, retrieval, update, and deletion APIs.
 */
@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final ICategoryService categoryService;
    private final JwtUtil jwtUtil;

    @Autowired
    public CategoryController(ICategoryService categoryService, JwtUtil jwtUtil) {
        this.categoryService = categoryService;
        this.jwtUtil = jwtUtil;
    }

    private Long extractUserIdFromToken(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            throw new IllegalArgumentException("Authorization token is required");
        }
        String token = authorizationHeader.substring(7);
        return jwtUtil.getUserIdFromToken(token);
    }

    /**
     * Create a new category for the authenticated user.
     *
     * @param createCategoryDto the category data
     * @param authorizationHeader the JWT token from Authorization header
     * @return ResponseEntity with created category on success
     */
    @PostMapping("/createNewCategory")
    public ResponseEntity<?> createCategory(
            @Valid @RequestBody CreateCategoryDto createCategoryDto,
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        Long userId = extractUserIdFromToken(authorizationHeader);
        Category createdCategory = categoryService.createCategory(userId, createCategoryDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdCategory);
    }

    /**
     * Get all categories for the authenticated user.
     *
     * @param authorizationHeader the JWT token from Authorization header
     * @return ResponseEntity with list of category DTOs on success
     */
    @GetMapping("/getAllCategories")
    public ResponseEntity<?> getAllCategories(
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        Long userId = extractUserIdFromToken(authorizationHeader);
        List<GetAllCategoriesByUserIdDto> categories = categoryService.getAllCategoriesByUserId(userId);
        return ResponseEntity.status(HttpStatus.OK).body(categories);
    }

    /**
     * Get a specific category by ID for the authenticated user.
     *
     * @param categoryId the category ID
     * @param authorizationHeader the JWT token from Authorization header
     * @return ResponseEntity with category DTO on success
     */
    @GetMapping("/{categoryId}")
    public ResponseEntity<?> getCategoryById(
            @PathVariable Long categoryId,
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        Long userId = extractUserIdFromToken(authorizationHeader);
        GetAllCategoriesByUserIdDto category = categoryService.getCategoryById(userId, categoryId);
        return ResponseEntity.status(HttpStatus.OK).body(category);
    }

    /**
     * Update an existing category for the authenticated user.
     *
     * @param categoryId the category ID to update
     * @param updateCategoryDto the updated category data
     * @param authorizationHeader the JWT token from Authorization header
     * @return ResponseEntity with updated category on success
     */
    @PutMapping("/{categoryId}")
    public ResponseEntity<?> updateCategory(
            @PathVariable Long categoryId,
            @Valid @RequestBody UpdateCategoryDto updateCategoryDto,
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        Long userId = extractUserIdFromToken(authorizationHeader);
        Category updatedCategory = categoryService.updateCategory(userId, categoryId, updateCategoryDto);
        return ResponseEntity.status(HttpStatus.OK).body(updatedCategory);
    }

    /**
     * Delete a category for the authenticated user.
     *
     * @param categoryId the category ID to delete
     * @param authorizationHeader the JWT token from Authorization header
     * @return ResponseEntity with success message on deletion
     */
    @DeleteMapping("/{categoryId}")
    public ResponseEntity<?> deleteCategory(
            @PathVariable Long categoryId,
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        Long userId = extractUserIdFromToken(authorizationHeader);
        categoryService.deleteCategory(userId, categoryId);
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Category deleted successfully");
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    /**
     * Delete all categories for the authenticated user.
     *
     * @param authorizationHeader the JWT token from Authorization header
     * @return ResponseEntity with success message on deletion
     */
    @DeleteMapping
    public ResponseEntity<?> deleteAllCategories(
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        Long userId = extractUserIdFromToken(authorizationHeader);
        categoryService.deleteAllCategoriesByUserId(userId);
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "All categories deleted successfully");
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
