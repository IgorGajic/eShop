package com.example.service;

import com.example.model.Category;
import com.example.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CategoryService {

    private final CategoryRepository categoryRepository;

    @Cacheable("categories")
    public List<Category> getAllCategories() {
        log.info("Fetching all categories");
        return categoryRepository.findByDeletedFalseAndActiveTrue();
    }

    @Cacheable(value = "categories", key = "#id")
    public Optional<Category> getCategoryById(String id) {
        log.info("Fetching category with id: {}", id);
        return categoryRepository.findById(id);
    }

    public List<Category> getParentCategories() {
        log.info("Fetching parent categories");
        return categoryRepository.findByParentCategoryIdIsNullAndDeletedFalse();
    }

    public List<Category> getSubCategories(String parentId) {
        log.info("Fetching subcategories for parent id: {}", parentId);
        return categoryRepository.findByParentCategoryIdAndDeletedFalse(parentId);
    }

    @CacheEvict(value = "categories", allEntries = true)
    public Category createCategory(Category category) {
        log.info("Creating new category: {}", category.getName());
        return categoryRepository.save(category);
    }

    @CacheEvict(value = "categories", allEntries = true)
    public Category updateCategory(String id, Category category) {
        log.info("Updating category with id: {}", id);
        category.setId(id);
        return categoryRepository.save(category);
    }

    @CacheEvict(value = "categories", allEntries = true)
    public void deleteCategory(String id) {
        log.info("Soft deleting category with id: {}", id);
        categoryRepository.findById(id).ifPresent(category -> {
            category.setDeleted(true);
            categoryRepository.save(category);
        });
    }

    public Optional<Category> getCategoryByName(String name) {
        log.info("Fetching category with name: {}", name);
        return categoryRepository.findByName(name);
    }
}