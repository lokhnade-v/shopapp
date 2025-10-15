package com.yash.shopapp.service;

import com.yash.shopapp.dto.CategoryDTO;

import java.util.List;

/**
 * Service interface for category management operations.
 * Handles CRUD operations for product categories.
 */
public interface CategoryService {

    CategoryDTO createCategory(CategoryDTO categoryDTO);

    CategoryDTO getCategoryById(Long categoryId);

    List<CategoryDTO> getAllCategories();

    CategoryDTO updateCategory(Long categoryId, CategoryDTO categoryDTO);

    void deleteCategory(Long categoryId);
}