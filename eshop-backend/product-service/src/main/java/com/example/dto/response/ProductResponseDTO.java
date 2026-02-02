package com.example.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponseDTO {

    private String id;
    private String name;
    private String description;
    private String brand;
    private BigDecimal price;
    private BigDecimal discountPrice;
    private Integer discountPercentage;
    private String categoryId;
    private String categoryName;
    private Integer stockQuantity;
    private List<String> imageUrls = new ArrayList<>();
    private String sku;
    private boolean active;
    private boolean featured;
    private Double rating;
    private Integer reviewCount;
    private Map<String, String> specifications = new HashMap<>();
    private List<String> tags = new ArrayList<>();
    private Integer weight;
    private ProductDimensionsDTO dimensions;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductDimensionsDTO {
        private Double length;
        private Double width;
        private Double height;
    }
}