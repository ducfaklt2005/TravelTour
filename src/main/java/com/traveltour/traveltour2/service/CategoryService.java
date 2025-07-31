package com.traveltour.traveltour2.service;

import com.traveltour.traveltour2.dto.category.request.CreateCategoryRequest;
import com.traveltour.traveltour2.dto.category.request.UpdateCategoryRequest;
import com.traveltour.traveltour2.dto.category.response.CategoryResponse;
import com.traveltour.traveltour2.entity.Category;
import com.traveltour.traveltour2.exception.DuplicateResourceException;
import com.traveltour.traveltour2.exception.ResourceNotFoundException;
import com.traveltour.traveltour2.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Service
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    public CategoryResponse getCategoryById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
        return CategoryResponse.fromEntity(category);
    }

    public List<CategoryResponse> getAllCategories() {
        List<Category> categories = categoryRepository.findAll();
        List<CategoryResponse> responses = new ArrayList<>();
        for (Category category : categories) {
            responses.add(CategoryResponse.fromEntity(category));
        }
        return responses;
    }

    public List<CategoryResponse> getActiveCategories() {
        List<Category> categories = categoryRepository.findByIsActive(true);
        List<CategoryResponse> responses = new ArrayList<>();
        for (Category category : categories) {
            responses.add(CategoryResponse.fromEntity(category));
        }
        return responses;
    }

    @Transactional
    public CategoryResponse createCategory(CreateCategoryRequest request) {
        if (categoryRepository.existsByCategoryName(request.getCategoryName())) {
            throw new DuplicateResourceException("Category", "categoryName", request.getCategoryName());
        }

        Category category = Category.builder()
                .categoryName(request.getCategoryName())
                .description(request.getDescription())
                .icon(request.getIcon())
                .isActive(request.getIsActive())
                .build();

        Category savedCategory = categoryRepository.save(category);
        return CategoryResponse.fromEntity(savedCategory);
    }

    @Transactional
    public CategoryResponse updateCategory(Long id, UpdateCategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));

        if (StringUtils.hasText(request.getCategoryName())) {
            if (!category.getCategoryName().equals(request.getCategoryName()) &&
                categoryRepository.existsByCategoryName(request.getCategoryName())) {
                throw new DuplicateResourceException("Category", "categoryName", request.getCategoryName());
            }
            category.setCategoryName(request.getCategoryName());
        }

        if (StringUtils.hasText(request.getDescription())) {
            category.setDescription(request.getDescription());
        }

        if (StringUtils.hasText(request.getIcon())) {
            category.setIcon(request.getIcon());
        }

        if (request.getIsActive() != null) {
            category.setIsActive(request.getIsActive());
        }

        Category updatedCategory = categoryRepository.save(category);
        return CategoryResponse.fromEntity(updatedCategory);
    }

    @Transactional
    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
        categoryRepository.delete(category);
    }
}
