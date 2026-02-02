package com.example.controller;

import com.example.dto.request.CategoryRequestDTO;
import com.example.dto.response.ApiResponseDTO;
import com.example.dto.response.CategoryResponseDTO;
import com.example.mapper.CategoryMapper;
import com.example.model.Category;
import com.example.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
@Slf4j
public class CategoryController {

    private final CategoryService categoryService;
    private final CategoryMapper categoryMapper;

    @GetMapping
    public ResponseEntity<ApiResponseDTO<List<CategoryResponseDTO>>> getAllCategories() {
        log.info("Getting all categories");
        List<CategoryResponseDTO> categories = categoryService.getAllCategories().stream()
                .map(categoryMapper::toResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponseDTO.success(categories));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDTO<CategoryResponseDTO>> getCategoryById(@PathVariable String id) {
        log.info("Getting category by id: {}", id);
        Category category = categoryService.getCategoryById(id)
                .orElseThrow(() -> new RuntimeException("Category not found"));
        return ResponseEntity.ok(ApiResponseDTO.success(categoryMapper.toResponseDTO(category)));
    }

    @GetMapping("/parent")
    public ResponseEntity<ApiResponseDTO<List<CategoryResponseDTO>>> getParentCategories() {
        log.info("Getting parent categories");
        List<CategoryResponseDTO> categories = categoryService.getParentCategories().stream()
                .map(categoryMapper::toResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponseDTO.success(categories));
    }

    @GetMapping("/{id}/subcategories")
    public ResponseEntity<ApiResponseDTO<List<CategoryResponseDTO>>> getSubCategories(@PathVariable String id) {
        log.info("Getting subcategories for parent id: {}", id);
        List<CategoryResponseDTO> categories = categoryService.getSubCategories(id).stream()
                .map(categoryMapper::toResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponseDTO.success(categories));
    }

    @PostMapping
    public ResponseEntity<ApiResponseDTO<CategoryResponseDTO>> createCategory(@Valid @RequestBody CategoryRequestDTO request) {
        log.info("Creating new category: {}", request.getName());

        Category category = categoryMapper.toEntity(request);
        Category savedCategory = categoryService.createCategory(category);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDTO.success("Category created successfully", categoryMapper.toResponseDTO(savedCategory)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponseDTO<CategoryResponseDTO>> updateCategory(
            @PathVariable String id,
            @Valid @RequestBody CategoryRequestDTO request) {
        log.info("Updating category with id: {}", id);

        Category category = categoryMapper.toEntity(request);
        Category updatedCategory = categoryService.updateCategory(id, category);

        return ResponseEntity.ok(ApiResponseDTO.success("Category updated successfully", categoryMapper.toResponseDTO(updatedCategory)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponseDTO<Void>> deleteCategory(@PathVariable String id) {
        log.info("Deleting category with id: {}", id);
        categoryService.deleteCategory(id);
        return ResponseEntity.ok(ApiResponseDTO.success("Category deleted successfully", null));
    }
}
