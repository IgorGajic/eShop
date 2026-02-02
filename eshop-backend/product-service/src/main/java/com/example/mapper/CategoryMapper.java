package com.example.mapper;

import com.example.dto.request.CategoryRequestDTO;
import com.example.dto.response.CategoryResponseDTO;
import com.example.model.Category;
import org.springframework.stereotype.Component;

/**
 * Mapper for Category entity and DTOs
 */
@Component
public class CategoryMapper {

    public Category toEntity(CategoryRequestDTO dto) {
        if (dto == null) {
            return null;
        }

        Category category = new Category();
        category.setName(dto.getName());
        category.setDescription(dto.getDescription());
        category.setImageUrl(dto.getImageUrl());
        category.setParentCategoryId(dto.getParentCategoryId());
        category.setActive(dto.isActive());

        return category;
    }

    public CategoryResponseDTO toResponseDTO(Category entity) {
        if (entity == null) {
            return null;
        }

        CategoryResponseDTO dto = new CategoryResponseDTO();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setDescription(entity.getDescription());
        dto.setImageUrl(entity.getImageUrl());
        dto.setParentCategoryId(entity.getParentCategoryId());
        dto.setActive(entity.isActive());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());

        return dto;
    }

    public void updateEntityFromDTO(Category entity, CategoryRequestDTO dto) {
        if (entity == null || dto == null) {
            return;
        }

        entity.setName(dto.getName());
        entity.setDescription(dto.getDescription());
        entity.setImageUrl(dto.getImageUrl());
        entity.setParentCategoryId(dto.getParentCategoryId());
        entity.setActive(dto.isActive());
    }
}
