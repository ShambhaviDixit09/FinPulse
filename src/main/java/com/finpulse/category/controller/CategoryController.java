package com.finpulse.category.controller;

import com.finpulse.category.dto.CreateCategoryDto;
import com.finpulse.category.dto.GetAllCategoriesByUserIdDto;
import com.finpulse.category.entity.Category;
import com.finpulse.category.service.ICategoryService;
import com.finpulse.security.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for category endpoints.
 * Exposes category creation and retrieval APIs.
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
        try {
            if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Authorization token is required");
            }

            String token = authorizationHeader.substring(7);
            Long userId = jwtUtil.getUserIdFromToken(token);

            Category createdCategory = categoryService.createCategory(userId, createCategoryDto);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdCategory);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred while creating the category");
        }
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
        try {
            if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Authorization token is required");
            }

            String token = authorizationHeader.substring(7);
            Long userId = jwtUtil.getUserIdFromToken(token);

            List<GetAllCategoriesByUserIdDto> categories = categoryService.getAllCategoriesByUserId(userId);
            return ResponseEntity.status(HttpStatus.OK).body(categories);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred while retrieving categories");
        }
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
        try {
            if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Authorization token is required");
            }

            String token = authorizationHeader.substring(7);
            Long userId = jwtUtil.getUserIdFromToken(token);

            GetAllCategoriesByUserIdDto category = categoryService.getCategoryById(userId, categoryId);
            return ResponseEntity.status(HttpStatus.OK).body(category);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred while retrieving the category");
        }
    }
}
