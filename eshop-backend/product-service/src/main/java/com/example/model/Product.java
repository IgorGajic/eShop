package com.example.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "products")
public class Product extends BaseEntity {

    @Indexed
    private String name;

    private String description;
    private String brand;
    private BigDecimal price;
    private BigDecimal discountPrice;
    private Integer discountPercentage;

    @Indexed
    private String categoryId;

    private Integer stockQuantity;
    private List<String> imageUrls = new ArrayList<>();

    @Indexed(unique = true)
    private String sku; // Stock Keeping Unit

    private boolean active = true;
    private boolean featured = false;

    private Double rating = 0.0;
    private Integer reviewCount = 0;

    // Product specifications (e.g., RAM: 16GB, Storage: 512GB SSD)
    private Map<String, String> specifications = new HashMap<>();

    // Tags for search (e.g., "gaming", "laptop", "portable")
    private List<String> tags = new ArrayList<>();

    private Integer weight; // in grams
    private ProductDimensions dimensions;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductDimensions {
        private Double length; // in cm
        private Double width;  // in cm
        private Double height; // in cm
    }
}