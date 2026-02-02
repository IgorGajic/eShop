package com.example.mapper;

import com.example.dto.request.ProductRequestDTO;
import com.example.dto.response.ProductResponseDTO;
import com.example.model.Product;
import org.springframework.stereotype.Component;

/**
 * Mapper for Product entity and DTOs
 */
@Component
public class ProductMapper {

    public Product toEntity(ProductRequestDTO dto) {
        if (dto == null) {
            return null;
        }

        Product product = new Product();
        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setBrand(dto.getBrand());
        product.setPrice(dto.getPrice());
        product.setDiscountPrice(dto.getDiscountPrice());
        product.setDiscountPercentage(dto.getDiscountPercentage());
        product.setCategoryId(dto.getCategoryId());
        product.setStockQuantity(dto.getStockQuantity());
        product.setImageUrls(dto.getImageUrls());
        product.setSku(dto.getSku());
        product.setActive(dto.isActive());
        product.setFeatured(dto.isFeatured());
        product.setSpecifications(dto.getSpecifications());
        product.setTags(dto.getTags());
        product.setWeight(dto.getWeight());

        if (dto.getDimensions() != null) {
            product.setDimensions(mapDimensions(dto.getDimensions()));
        }

        return product;
    }

    public ProductResponseDTO toResponseDTO(Product entity) {
        if (entity == null) {
            return null;
        }

        ProductResponseDTO dto = new ProductResponseDTO();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setDescription(entity.getDescription());
        dto.setBrand(entity.getBrand());
        dto.setPrice(entity.getPrice());
        dto.setDiscountPrice(entity.getDiscountPrice());
        dto.setDiscountPercentage(entity.getDiscountPercentage());
        dto.setCategoryId(entity.getCategoryId());
        dto.setStockQuantity(entity.getStockQuantity());
        dto.setImageUrls(entity.getImageUrls());
        dto.setSku(entity.getSku());
        dto.setActive(entity.isActive());
        dto.setFeatured(entity.isFeatured());
        dto.setRating(entity.getRating());
        dto.setReviewCount(entity.getReviewCount());
        dto.setSpecifications(entity.getSpecifications());
        dto.setTags(entity.getTags());
        dto.setWeight(entity.getWeight());

        if (entity.getDimensions() != null) {
            dto.setDimensions(mapDimensionsToDTO(entity.getDimensions()));
        }

        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());

        return dto;
    }

    public void updateEntityFromDTO(Product entity, ProductRequestDTO dto) {
        if (entity == null || dto == null) {
            return;
        }

        entity.setName(dto.getName());
        entity.setDescription(dto.getDescription());
        entity.setBrand(dto.getBrand());
        entity.setPrice(dto.getPrice());
        entity.setDiscountPrice(dto.getDiscountPrice());
        entity.setDiscountPercentage(dto.getDiscountPercentage());
        entity.setCategoryId(dto.getCategoryId());
        entity.setStockQuantity(dto.getStockQuantity());
        entity.setImageUrls(dto.getImageUrls());
        entity.setSku(dto.getSku());
        entity.setActive(dto.isActive());
        entity.setFeatured(dto.isFeatured());
        entity.setSpecifications(dto.getSpecifications());
        entity.setTags(dto.getTags());
        entity.setWeight(dto.getWeight());

        if (dto.getDimensions() != null) {
            entity.setDimensions(mapDimensions(dto.getDimensions()));
        }
    }

    // Helper methods
    private Product.ProductDimensions mapDimensions(ProductRequestDTO.ProductDimensionsDTO dto) {
        if (dto == null) {
            return null;
        }
        
        Product.ProductDimensions dimensions = new Product.ProductDimensions();
        dimensions.setLength(dto.getLength());
        dimensions.setWidth(dto.getWidth());
        dimensions.setHeight(dto.getHeight());
        return dimensions;
    }

    private ProductResponseDTO.ProductDimensionsDTO mapDimensionsToDTO(Product.ProductDimensions dimensions) {
        if (dimensions == null) {
            return null;
        }
        
        ProductResponseDTO.ProductDimensionsDTO dto = new ProductResponseDTO.ProductDimensionsDTO();
        dto.setLength(dimensions.getLength());
        dto.setWidth(dimensions.getWidth());
        dto.setHeight(dimensions.getHeight());
        return dto;
    }
}
